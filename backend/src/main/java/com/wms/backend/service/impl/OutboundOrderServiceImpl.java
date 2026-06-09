package com.wms.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.backend.entity.Inventory;
import com.wms.backend.entity.OutboundOrder;
import com.wms.backend.entity.OutboundOrderDetail;
import com.wms.backend.mapper.OutboundOrderMapper;
import com.wms.backend.service.InventoryService;
import com.wms.backend.service.OutboundOrderDetailService;
import com.wms.backend.service.OutboundOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class OutboundOrderServiceImpl extends ServiceImpl<OutboundOrderMapper, OutboundOrder>
        implements OutboundOrderService {

    @Autowired
    private OutboundOrderDetailService detailService;

    @Autowired
    private InventoryService inventoryService;

    @Override
    @Transactional
    public OutboundOrder createOutboundOrder(OutboundOrder order, List<OutboundOrderDetail> details) {
        // 生成出库单号
        String orderNo = "OUT" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        order.setOrderNo(orderNo);
        order.setStatus(0);
        this.save(order);

        // 保存明细
        if (details != null && !details.isEmpty()) {
            for (OutboundOrderDetail detail : details) {
                detail.setOutboundOrderId(order.getId());
                detail.setOrderNo(orderNo);
                detail.setStatus(0);
                detail.setActualQty(0);
            }
            detailService.saveBatch(details);
        }
        return order;
    }

    @Override
    @Transactional
    public void confirmOutbound(Long detailId, Integer actualQty) {
        OutboundOrderDetail detail = detailService.getById(detailId);
        if (detail == null) {
            throw new RuntimeException("出库单明细不存在");
        }

        // 检查库存是否充足
        Inventory inventory = inventoryService.getOne(
                new LambdaQueryWrapper<Inventory>()
                        .eq(Inventory::getMaterialCode, detail.getMaterialCode())
        );
        if (inventory == null || inventory.getQuantity() < actualQty) {
            throw new RuntimeException("库存不足，无法出库");
        }

        detail.setActualQty(actualQty);
        detail.setStatus(1);
        detailService.updateById(detail);

        // 扣减库存
        inventory.setQuantity(inventory.getQuantity() - actualQty);
        inventoryService.updateById(inventory);

        // 更新出库单状态
        OutboundOrder order = this.getById(detail.getOutboundOrderId());
        List<OutboundOrderDetail> allDetails = detailService.list(
                new LambdaQueryWrapper<OutboundOrderDetail>()
                        .eq(OutboundOrderDetail::getOutboundOrderId, order.getId())
        );
        long completedCount = allDetails.stream().filter(d -> d.getStatus() == 1).count();
        if (completedCount == allDetails.size()) {
            order.setStatus(2); // 已完成
        } else if (completedCount > 0) {
            order.setStatus(1); // 部分完成
        }
        this.updateById(order);
    }
}

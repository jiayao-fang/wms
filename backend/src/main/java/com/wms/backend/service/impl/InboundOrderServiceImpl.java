package com.wms.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.backend.entity.InboundOrder;
import com.wms.backend.entity.InboundOrderDetail;
import com.wms.backend.entity.Inventory;
import com.wms.backend.mapper.InboundOrderMapper;
import com.wms.backend.service.InboundOrderDetailService;
import com.wms.backend.service.InboundOrderService;
import com.wms.backend.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class InboundOrderServiceImpl extends ServiceImpl<InboundOrderMapper, InboundOrder>
        implements InboundOrderService {

    @Autowired
    private InboundOrderDetailService detailService;

    @Autowired
    private InventoryService inventoryService;

    @Override
    @Transactional
    public InboundOrder createInboundOrder(InboundOrder order, List<InboundOrderDetail> details) {
        // 生成入库单号
        String orderNo = "IN" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        order.setOrderNo(orderNo);
        order.setStatus(0);
        this.save(order);

        // 保存明细
        if (details != null && !details.isEmpty()) {
            for (InboundOrderDetail detail : details) {
                detail.setInboundOrderId(order.getId());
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
    public void updateInboundOrder(InboundOrder order, List<InboundOrderDetail> details) {
        InboundOrder existing = this.getById(order.getId());
        if (existing == null) {
            throw new RuntimeException("入库单不存在");
        }
        if (existing.getStatus() == 2) {
            throw new RuntimeException("已完成的入库单不允许修改");
        }

        // 更新主单
        order.setOrderNo(existing.getOrderNo()); // 单号不可改
        order.setStatus(existing.getStatus()); // 状态不可改
        this.updateById(order);

        // 删除旧明细再重新插入
        detailService.remove(new LambdaQueryWrapper<InboundOrderDetail>()
                .eq(InboundOrderDetail::getInboundOrderId, order.getId()));

        if (details != null && !details.isEmpty()) {
            for (InboundOrderDetail detail : details) {
                detail.setInboundOrderId(order.getId());
                detail.setOrderNo(existing.getOrderNo());
                if (detail.getId() != null) detail.setId(null); // 新记录
                if (detail.getStatus() == null) detail.setStatus(0);
                if (detail.getActualQty() == null) detail.setActualQty(0);
            }
            detailService.saveBatch(details);
        }
    }

    @Override
    @Transactional
    public void confirmInbound(Long detailId, Integer actualQty) {
        InboundOrderDetail detail = detailService.getById(detailId);
        if (detail == null) {
            throw new RuntimeException("入库单明细不存在");
        }

        detail.setActualQty(actualQty);
        detail.setStatus(1);
        detailService.updateById(detail);

        // 更新库存
        Inventory inventory = inventoryService.getOne(
                new LambdaQueryWrapper<Inventory>()
                        .eq(Inventory::getMaterialCode, detail.getMaterialCode())
        );
        if (inventory != null) {
            inventory.setQuantity(inventory.getQuantity() + actualQty);
            inventoryService.updateById(inventory);
        }

        // 更新入库单状态
        InboundOrder order = this.getById(detail.getInboundOrderId());
        List<InboundOrderDetail> allDetails = detailService.list(
                new LambdaQueryWrapper<InboundOrderDetail>()
                        .eq(InboundOrderDetail::getInboundOrderId, order.getId())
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

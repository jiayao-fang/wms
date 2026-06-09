package com.wms.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.backend.entity.*;
import com.wms.backend.mapper.KanbanMapper;
import com.wms.backend.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

@Service
public class KanbanServiceImpl extends ServiceImpl<KanbanMapper, Kanban>
        implements KanbanService {

    @Autowired
    private InboundOrderService inboundOrderService;

    @Autowired
    private InboundOrderDetailService inboundOrderDetailService;

    @Autowired
    private InventoryService inventoryService;

    @Override
    public String generateKanbanNo() {
        return "KB" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
    }

    @Override
    @Transactional
    public void scanInbound(String barcodeNo, String operator) {
        // 根据条码查找看板
        Kanban kanban = this.getOne(
                new LambdaQueryWrapper<Kanban>().eq(Kanban::getBarcode, barcodeNo));
        if (kanban == null) {
            throw new RuntimeException("未找到对应的看板信息，条码: " + barcodeNo);
        }
        if (kanban.getStatus() == 3) {
            throw new RuntimeException("该看板已入库，无法重复入库");
        }

        // 创建入库单
        InboundOrder order = new InboundOrder();
        order.setSupplierId(kanban.getSupplierId());
        order.setSupplierName(kanban.getSupplierName());
        order.setOperator(operator != null ? operator : "扫码入库");
        order.setRemark("看板扫码入库 - 看板编号: " + kanban.getKanbanNo());

        InboundOrderDetail detail = new InboundOrderDetail();
        detail.setMaterialCode(kanban.getMaterialCode());
        detail.setMaterialName(kanban.getMaterialName());
        detail.setPackagingCapacity(kanban.getPackagingCapacity() != null ? kanban.getPackagingCapacity() : 1);
        detail.setPlannedQty(kanban.getQuantity() != null ? kanban.getQuantity() : 1);

        InboundOrder created = inboundOrderService.createInboundOrder(order, Collections.singletonList(detail));

        // 自动确认入库：查找刚创建的明细
        List<InboundOrderDetail> createdDetails = inboundOrderDetailService.list(
                new LambdaQueryWrapper<InboundOrderDetail>()
                        .eq(InboundOrderDetail::getInboundOrderId, created.getId()));

        for (InboundOrderDetail d : createdDetails) {
            inboundOrderService.confirmInbound(d.getId(), d.getPlannedQty());
        }

        // 更新看板状态为已入库，记录入库日期和时间
        kanban.setStatus(3);
        kanban.setInboundDate(java.time.LocalDate.now());
        kanban.setInboundTime(java.time.LocalTime.now());
        this.updateById(kanban);
    }
}

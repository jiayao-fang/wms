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
import java.util.ArrayList;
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

    @Autowired
    private SupplierService supplierService;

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

        // 如果看板已关联入库单，则直接确认该入库单对应的明细
        if (kanban.getInboundOrderId() != null && kanban.getInboundOrderDetailId() != null) {
            InboundOrderDetail detail = inboundOrderDetailService.getById(kanban.getInboundOrderDetailId());
            if (detail != null && detail.getStatus() == 0) {
                // 确认该明细入库（数量为看板记录的本包裹数量）
                inboundOrderService.confirmInbound(detail.getId(), kanban.getQuantity());
            }
        } else {
            // 未关联入库单的看板，走旧的自动创建入库单流程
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

            // 自动确认入库
            List<InboundOrderDetail> createdDetails = inboundOrderDetailService.list(
                    new LambdaQueryWrapper<InboundOrderDetail>()
                            .eq(InboundOrderDetail::getInboundOrderId, created.getId()));
            for (InboundOrderDetail d : createdDetails) {
                inboundOrderService.confirmInbound(d.getId(), d.getPlannedQty());
            }
        }

        // 更新看板状态为已入库，记录入库日期和时间
        kanban.setStatus(3);
        kanban.setInboundDate(java.time.LocalDate.now());
        kanban.setInboundTime(java.time.LocalTime.now());
        this.updateById(kanban);
    }

    @Override
    @Transactional
    public void generateKanbanForInboundOrder(InboundOrder order, List<InboundOrderDetail> details) {
        if (details == null || details.isEmpty()) return;

        // 查询供应商代码
        String supplierCode = "";
        if (order.getSupplierId() != null) {
            Supplier supplier = supplierService.getById(order.getSupplierId());
            if (supplier != null && supplier.getSupplierCode() != null) {
                supplierCode = supplier.getSupplierCode();
            }
        }

        List<Kanban> kanbanList = new ArrayList<>();
        int baseSeq = 0; // 用于确保条码唯一的递增序号

        for (InboundOrderDetail detail : details) {
            int plannedQty = detail.getPlannedQty() != null ? detail.getPlannedQty() : 0;
            int packagingCapacity = detail.getPackagingCapacity() != null ? detail.getPackagingCapacity() : 1;
            if (plannedQty <= 0 || packagingCapacity <= 0) continue;

            // 计算包裹数：向上取整
            int kanbanCount = (int) Math.ceil((double) plannedQty / packagingCapacity);
            // 计算余数（最后一个包裹的数量）
            int remainder = plannedQty % packagingCapacity;

            for (int i = 0; i < kanbanCount; i++) {
                Kanban k = new Kanban();
                k.setKanbanNo(generateKanbanNo());
                // 生成唯一条码
                k.setBarcode("BC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")) + baseSeq);
                baseSeq++;

                k.setInboundOrderId(order.getId());
                k.setInboundOrderDetailId(detail.getId());
                k.setPackageNo(i + 1);
                k.setTotalPackages(kanbanCount);

                k.setMaterialCode(detail.getMaterialCode());
                k.setMaterialName(detail.getMaterialName());
                k.setSupplierId(order.getSupplierId());
                k.setSupplierName(order.getSupplierName());
                k.setSupplierCode(supplierCode);

                // 每个包裹的数量：前 kanbanCount-1 个包裹为 packagingCapacity，最后一个为余数（或满容量）
                if (i < kanbanCount - 1) {
                    k.setQuantity(packagingCapacity);
                } else {
                    k.setQuantity(remainder == 0 ? packagingCapacity : remainder);
                }

                k.setPackagingCapacity(packagingCapacity);
                k.setKanbanType("入库看板");
                k.setStatus(0);
                k.setPrintStatus(0);
                k.setRemark("入库单[" + order.getOrderNo() + "] 第" + (i + 1) + "/" + kanbanCount + "个包裹");

                kanbanList.add(k);

                // 避免条码重复（同一毫秒内生成多个）
                try { Thread.sleep(1); } catch (InterruptedException ignored) {}
            }
        }

        if (!kanbanList.isEmpty()) {
            this.saveBatch(kanbanList);
        }
    }

    @Override
    @Transactional
    public void removeByInboundOrderId(Long inboundOrderId) {
        this.remove(new LambdaQueryWrapper<Kanban>()
                .eq(Kanban::getInboundOrderId, inboundOrderId));
    }

    @Override
    public List<Kanban> listByInboundOrderId(Long inboundOrderId) {
        return this.list(new LambdaQueryWrapper<Kanban>()
                .eq(Kanban::getInboundOrderId, inboundOrderId)
                .orderByAsc(Kanban::getPackageNo));
    }

    @Override
    @Transactional
    public void confirmInboundByKanbanId(Long kanbanId, String operator) {
        Kanban kanban = this.getById(kanbanId);
        if (kanban == null) {
            throw new RuntimeException("看板不存在");
        }
        if (kanban.getStatus() == 3) {
            throw new RuntimeException("该看板已入库，无法重复入库");
        }
        if (kanban.getInboundOrderDetailId() == null) {
            throw new RuntimeException("该看板未关联入库单明细，无法确认入库");
        }

        // 确认关联明细入库（累加本包裹数量）
        InboundOrderDetail detail = inboundOrderDetailService.getById(kanban.getInboundOrderDetailId());
        if (detail == null) {
            throw new RuntimeException("关联的入库单明细不存在");
        }

        inboundOrderService.confirmInbound(detail.getId(), kanban.getQuantity());

        // 更新看板状态为已入库
        kanban.setStatus(3);
        kanban.setInboundDate(java.time.LocalDate.now());
        kanban.setInboundTime(java.time.LocalTime.now());
        this.updateById(kanban);
    }

    @Override
    @Transactional
    public void markPrintedBatch(List<Long> kanbanIds) {
        if (kanbanIds == null || kanbanIds.isEmpty()) return;
        LocalDateTime now = LocalDateTime.now();
        for (Long id : kanbanIds) {
            Kanban kanban = this.getById(id);
            if (kanban != null && kanban.getPrintStatus() != 1) {
                kanban.setPrintStatus(1);
                kanban.setPrintTime(now);
                this.updateById(kanban);
            }
        }
    }
}

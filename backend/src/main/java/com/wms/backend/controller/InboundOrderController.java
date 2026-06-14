package com.wms.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.backend.common.Result;
import com.wms.backend.entity.InboundOrder;
import com.wms.backend.entity.InboundOrderDetail;
import com.wms.backend.entity.Inventory;
import com.wms.backend.entity.Kanban;
import com.wms.backend.entity.OutboundOrder;
import com.wms.backend.entity.OutboundOrderDetail;
import com.wms.backend.service.InboundOrderDetailService;
import com.wms.backend.service.InboundOrderService;
import com.wms.backend.service.InventoryService;
import com.wms.backend.service.KanbanService;
import com.wms.backend.service.OutboundOrderService;
import com.wms.backend.service.OutboundOrderDetailService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/inbound")
public class InboundOrderController {

    @Autowired
    private InboundOrderService inboundOrderService;

    @Autowired
    private InboundOrderDetailService detailService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private OutboundOrderService outboundOrderService;

    @Autowired
    private OutboundOrderDetailService outboundDetailService;

    @Autowired
    private KanbanService kanbanService;

    @GetMapping("/list")
    public Result<Page<InboundOrder>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status) {
        Page<InboundOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(orderNo)) {
            wrapper.like(InboundOrder::getOrderNo, orderNo);
        }
        if (status != null) {
            wrapper.eq(InboundOrder::getStatus, status);
        }
        wrapper.orderByDesc(InboundOrder::getCreateTime);
        return Result.success(inboundOrderService.page(page, wrapper));
    }

    @GetMapping("/{id}")
    public Result<InboundOrder> getById(@PathVariable Long id) {
        return Result.success(inboundOrderService.getById(id));
    }

    @GetMapping("/{id}/details")
    public Result<List<InboundOrderDetail>> getDetails(@PathVariable Long id) {
        return Result.success(detailService.list(
                new LambdaQueryWrapper<InboundOrderDetail>()
                        .eq(InboundOrderDetail::getInboundOrderId, id)
        ));
    }

    /**
     * 获取入库单关联的看板（包裹）列表
     */
    @GetMapping("/{id}/kanbans")
    public Result<List<Kanban>> getKanbans(@PathVariable Long id) {
        return Result.success(kanbanService.listByInboundOrderId(id));
    }

    @PostMapping
    public Result<?> create(@RequestBody InboundOrderDTO dto) {
        inboundOrderService.createInboundOrder(dto.getOrder(), dto.getDetails());
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody InboundOrderDTO dto) {
        inboundOrderService.updateInboundOrder(dto.getOrder(), dto.getDetails());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        detailService.remove(new LambdaQueryWrapper<InboundOrderDetail>()
                .eq(InboundOrderDetail::getInboundOrderId, id));
        inboundOrderService.removeById(id);
        return Result.success();
    }

    /**
     * 确认入库
     */
    @PostMapping("/confirm")
    public Result<?> confirm(@RequestBody ConfirmDTO dto) {
        inboundOrderService.confirmInbound(dto.getDetailId(), dto.getActualQty());
        return Result.success();
    }

    /**
     * 获取入库单完整信息（主单+明细）用于打印
     */
    @GetMapping("/{id}/print")
    public Result<?> getPrintData(@PathVariable Long id) {
        InboundOrder order = inboundOrderService.getById(id);
        if (order == null) return Result.error("入库单不存在");
        List<InboundOrderDetail> details = detailService.list(
                new LambdaQueryWrapper<InboundOrderDetail>()
                        .eq(InboundOrderDetail::getInboundOrderId, id));
        Map<String, Object> data = new HashMap<>();
        data.put("order", order);
        data.put("details", details);
        int totalPlanned = details.stream().mapToInt(d -> d.getPlannedQty() != null ? d.getPlannedQty() : 0).sum();
        int totalActual = details.stream().mapToInt(d -> d.getActualQty() != null ? d.getActualQty() : 0).sum();
        data.put("totalPlanned", totalPlanned);
        data.put("totalActual", totalActual);
        return Result.success(data);
    }

    /**
     * 库存追溯 - 查询物料的所有入库/出库记录
     */
    @GetMapping("/trace/{materialCode}")
    public Result<?> trace(@PathVariable String materialCode) {
        // 当前库存
        Inventory inventory = inventoryService.getOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getMaterialCode, materialCode));

        // 入库记录
        List<InboundOrderDetail> inboundDetails = detailService.list(
                new LambdaQueryWrapper<InboundOrderDetail>()
                        .eq(InboundOrderDetail::getMaterialCode, materialCode)
                        .orderByDesc(InboundOrderDetail::getCreateTime));
        List<Map<String, Object>> inboundRecords = new ArrayList<>();
        for (InboundOrderDetail d : inboundDetails) {
            Map<String, Object> rec = new HashMap<>();
            rec.put("orderNo", d.getOrderNo());
            rec.put("materialCode", d.getMaterialCode());
            rec.put("materialName", d.getMaterialName());
            rec.put("plannedQty", d.getPlannedQty());
            rec.put("actualQty", d.getActualQty());
            rec.put("status", d.getStatus());
            rec.put("createTime", d.getCreateTime());
            inboundRecords.add(rec);
        }

        // 出库记录
        List<OutboundOrderDetail> outboundDetails = outboundDetailService.list(
                new LambdaQueryWrapper<OutboundOrderDetail>()
                        .eq(OutboundOrderDetail::getMaterialCode, materialCode)
                        .orderByDesc(OutboundOrderDetail::getCreateTime));
        List<Map<String, Object>> outboundRecords = new ArrayList<>();
        for (OutboundOrderDetail d : outboundDetails) {
            Map<String, Object> rec = new HashMap<>();
            rec.put("orderNo", d.getOrderNo());
            rec.put("materialCode", d.getMaterialCode());
            rec.put("materialName", d.getMaterialName());
            rec.put("plannedQty", d.getPlannedQty());
            rec.put("actualQty", d.getActualQty());
            rec.put("status", d.getStatus());
            rec.put("createTime", d.getCreateTime());
            outboundRecords.add(rec);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("materialCode", materialCode);
        result.put("inventory", inventory);
        result.put("inboundRecords", inboundRecords);
        result.put("outboundRecords", outboundRecords);
        result.put("totalInbound", inboundRecords.stream()
                .mapToInt(r -> r.get("actualQty") != null ? (Integer) r.get("actualQty") : 0).sum());
        result.put("totalOutbound", outboundRecords.stream()
                .mapToInt(r -> r.get("actualQty") != null ? (Integer) r.get("actualQty") : 0).sum());
        return Result.success(result);
    }

    @Data
    public static class InboundOrderDTO {
        private InboundOrder order;
        private List<InboundOrderDetail> details;
    }

    @Data
    public static class ConfirmDTO {
        private Long detailId;
        private Integer actualQty;
    }
}

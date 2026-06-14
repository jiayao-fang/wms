package com.wms.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.backend.common.Result;
import com.wms.backend.entity.*;
import com.wms.backend.service.*;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/kanban")
public class KanbanController {

    @Autowired
    private KanbanService kanbanService;

    @Autowired
    private InboundOrderDetailService inboundOrderDetailService;

    @Autowired
    private OutboundOrderDetailService outboundOrderDetailService;

    @Autowired
    private InventoryService inventoryService;

    /**
     * 分页列表 - 支持多条件筛选
     */
    @GetMapping("/list")
    public Result<Page<Kanban>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String kanbanNo,
            @RequestParam(required = false) String materialCode,
            @RequestParam(required = false) String barcode,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer printStatus,
            @RequestParam(required = false) String kanbanType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Page<Kanban> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Kanban> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(kanbanNo)) {
            wrapper.like(Kanban::getKanbanNo, kanbanNo);
        }
        if (StringUtils.hasText(materialCode)) {
            wrapper.like(Kanban::getMaterialCode, materialCode);
        }
        if (StringUtils.hasText(barcode)) {
            wrapper.like(Kanban::getBarcode, barcode);
        }
        if (status != null) {
            wrapper.eq(Kanban::getStatus, status);
        }
        if (printStatus != null) {
            wrapper.eq(Kanban::getPrintStatus, printStatus);
        }
        if (StringUtils.hasText(kanbanType)) {
            wrapper.eq(Kanban::getKanbanType, kanbanType);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Kanban::getInboundDate, LocalDate.parse(startDate));
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Kanban::getInboundDate, LocalDate.parse(endDate));
        }
        wrapper.orderByDesc(Kanban::getCreateTime);
        return Result.success(kanbanService.page(page, wrapper));
    }

    /**
     * 根据入库单ID查询关联看板
     */
    @GetMapping("/byInbound/{inboundOrderId}")
    public Result<List<Kanban>> listByInboundOrder(@PathVariable Long inboundOrderId) {
        return Result.success(kanbanService.listByInboundOrderId(inboundOrderId));
    }

    /**
     * 获取全部（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<Kanban>> all() {
        return Result.success(kanbanService.list(
                new LambdaQueryWrapper<Kanban>().orderByDesc(Kanban::getCreateTime)));
    }

    @GetMapping("/{id}")
    public Result<Kanban> getById(@PathVariable Long id) {
        return Result.success(kanbanService.getById(id));
    }

    /**
     * 新建看板 - 自动生成编号和条码
     */
    @PostMapping
    public Result<?> save(@RequestBody Kanban kanban) {
        kanban.setKanbanNo(kanbanService.generateKanbanNo());
        if (!StringUtils.hasText(kanban.getBarcode())) {
            kanban.setBarcode("BC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")));
        }
        if (kanban.getStatus() == null) {
            kanban.setStatus(0);
        }
        if (kanban.getPrintStatus() == null) {
            kanban.setPrintStatus(0);
        }
        kanbanService.save(kanban);
        return Result.success();
    }

    /**
     * 批量新建看板
     */
    @PostMapping("/batch")
    public Result<?> saveBatch(@RequestBody KanbanBatchDTO dto) {
        List<Kanban> list = new ArrayList<>();
        for (int i = 0; i < dto.getCount(); i++) {
            Kanban k = new Kanban();
            k.setKanbanNo(kanbanService.generateKanbanNo());
            k.setBarcode("BC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS")) + i);
            k.setMaterialCode(dto.getMaterialCode());
            k.setMaterialName(dto.getMaterialName());
            k.setSupplierId(dto.getSupplierId());
            k.setSupplierName(dto.getSupplierName());
            k.setSupplierCode(dto.getSupplierCode());
            k.setQuantity(dto.getQuantity());
            k.setPackagingCapacity(dto.getPackagingCapacity());
            k.setPackagingModel(dto.getPackagingModel());
            k.setLocation(dto.getLocation());
            k.setWarehouseArea(dto.getWarehouseArea());
            k.setKanbanType(dto.getKanbanType());
            k.setStatus(0);
            k.setPrintStatus(0);
            k.setRemark(dto.getRemark());
            list.add(k);
            try { Thread.sleep(1); } catch (InterruptedException ignored) {}
        }
        kanbanService.saveBatch(list);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Kanban kanban) {
        kanbanService.updateById(kanban);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        kanbanService.removeById(id);
        return Result.success();
    }

    /**
     * 重置看板状态（回收后可重新使用）
     */
    @PostMapping("/reset/{id}")
    public Result<?> reset(@PathVariable Long id) {
        Kanban kanban = kanbanService.getById(id);
        if (kanban == null) return Result.error("看板不存在");
        kanban.setStatus(0);
        kanban.setPrintStatus(0);
        kanban.setInboundDate(null);
        kanban.setInboundTime(null);
        kanbanService.updateById(kanban);
        return Result.success();
    }

    /**
     * 标记看板为已打印
     */
    @PostMapping("/markPrinted/{id}")
    public Result<?> markPrinted(@PathVariable Long id) {
        Kanban kanban = kanbanService.getById(id);
        if (kanban == null) return Result.error("看板不存在");
        kanban.setPrintStatus(1);
        kanban.setPrintTime(LocalDateTime.now());
        kanbanService.updateById(kanban);
        return Result.success();
    }

    /**
     * 扫码入库 - 由入库管理页面调用
     */
    @PostMapping("/scan")
    public Result<?> scanInbound(@RequestBody ScanDTO dto) {
        try {
            kanbanService.scanInbound(dto.getBarcode(), dto.getOperator());
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 按看板ID确认单个包裹入库（部分入库）
     */
    @PostMapping("/confirmInbound/{id}")
    public Result<?> confirmInbound(@PathVariable Long id,
                                    @RequestParam(required = false) String operator) {
        try {
            kanbanService.confirmInboundByKanbanId(id, operator);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量标记看板为已打印（部分打印）
     */
    @PostMapping("/markPrintedBatch")
    public Result<?> markPrintedBatch(@RequestBody List<Long> ids) {
        kanbanService.markPrintedBatch(ids);
        return Result.success();
    }

    /**
     * 看板追溯 - 查询看板关联的所有入库/出库记录
     */
    @GetMapping("/trace/{kanbanNo}")
    public Result<?> trace(@PathVariable String kanbanNo) {
        Kanban kanban = kanbanService.getOne(
                new LambdaQueryWrapper<Kanban>().eq(Kanban::getKanbanNo, kanbanNo));
        if (kanban == null) return Result.error("看板不存在");

        String materialCode = kanban.getMaterialCode();

        // 当前库存
        Inventory inventory = inventoryService.getOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getMaterialCode, materialCode));

        // 入库记录
        List<InboundOrderDetail> inboundDetails = inboundOrderDetailService.list(
                new LambdaQueryWrapper<InboundOrderDetail>()
                        .eq(InboundOrderDetail::getMaterialCode, materialCode)
                        .orderByDesc(InboundOrderDetail::getCreateTime));

        // 出库记录
        List<OutboundOrderDetail> outboundDetails = outboundOrderDetailService.list(
                new LambdaQueryWrapper<OutboundOrderDetail>()
                        .eq(OutboundOrderDetail::getMaterialCode, materialCode)
                        .orderByDesc(OutboundOrderDetail::getCreateTime));

        Map<String, Object> result = new HashMap<>();
        result.put("kanban", kanban);
        result.put("materialCode", materialCode);
        result.put("inventory", inventory);
        result.put("inboundRecords", inboundDetails);
        result.put("outboundRecords", outboundDetails);
        result.put("totalInbound", inboundDetails.stream()
                .mapToInt(d -> d.getActualQty() != null ? d.getActualQty() : 0).sum());
        result.put("totalOutbound", outboundDetails.stream()
                .mapToInt(d -> d.getActualQty() != null ? d.getActualQty() : 0).sum());
        return Result.success(result);
    }

    /**
     * 获取看板打印数据
     */
    @GetMapping("/{id}/print")
    public Result<?> getPrintData(@PathVariable Long id) {
        Kanban kanban = kanbanService.getById(id);
        if (kanban == null) return Result.error("看板不存在");
        return Result.success(kanban);
    }

    @Data
    public static class ScanDTO {
        private String barcode;
        private String operator;
    }

    @Data
    public static class KanbanBatchDTO {
        private Integer count;
        private String materialCode;
        private String materialName;
        private Long supplierId;
        private String supplierName;
        private String supplierCode;
        private Integer quantity;
        private Integer packagingCapacity;
        private String packagingModel;
        private String location;
        private String warehouseArea;
        private String kanbanType;
        private String remark;
    }
}

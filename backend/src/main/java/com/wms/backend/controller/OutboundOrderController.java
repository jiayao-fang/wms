package com.wms.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.backend.common.Result;
import com.wms.backend.entity.OutboundOrder;
import com.wms.backend.entity.OutboundOrderDetail;
import com.wms.backend.service.OutboundOrderDetailService;
import com.wms.backend.service.OutboundOrderService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/outbound")
public class OutboundOrderController {

    @Autowired
    private OutboundOrderService outboundOrderService;

    @Autowired
    private OutboundOrderDetailService detailService;

    @GetMapping("/list")
    public Result<Page<OutboundOrder>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status) {
        Page<OutboundOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(orderNo)) {
            wrapper.like(OutboundOrder::getOrderNo, orderNo);
        }
        if (status != null) {
            wrapper.eq(OutboundOrder::getStatus, status);
        }
        wrapper.orderByDesc(OutboundOrder::getCreateTime);
        return Result.success(outboundOrderService.page(page, wrapper));
    }

    @GetMapping("/{id}")
    public Result<OutboundOrder> getById(@PathVariable Long id) {
        return Result.success(outboundOrderService.getById(id));
    }

    @GetMapping("/{id}/details")
    public Result<List<OutboundOrderDetail>> getDetails(@PathVariable Long id) {
        return Result.success(detailService.list(
                new LambdaQueryWrapper<OutboundOrderDetail>()
                        .eq(OutboundOrderDetail::getOutboundOrderId, id)
        ));
    }

    @PostMapping
    public Result<?> create(@RequestBody OutboundOrderDTO dto) {
        outboundOrderService.createOutboundOrder(dto.getOrder(), dto.getDetails());
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody OutboundOrder order) {
        outboundOrderService.updateById(order);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        detailService.remove(new LambdaQueryWrapper<OutboundOrderDetail>()
                .eq(OutboundOrderDetail::getOutboundOrderId, id));
        outboundOrderService.removeById(id);
        return Result.success();
    }

    @PostMapping("/confirm")
    public Result<?> confirm(@RequestBody ConfirmDTO dto) {
        outboundOrderService.confirmOutbound(dto.getDetailId(), dto.getActualQty());
        return Result.success();
    }

    @Data
    public static class OutboundOrderDTO {
        private OutboundOrder order;
        private List<OutboundOrderDetail> details;
    }

    @Data
    public static class ConfirmDTO {
        private Long detailId;
        private Integer actualQty;
    }
}

package com.wms.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.backend.common.Result;
import com.wms.backend.entity.DemandOrder;
import com.wms.backend.service.DemandOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demand")
public class DemandOrderController {

    @Autowired
    private DemandOrderService demandOrderService;

    @GetMapping("/list")
    public Result<Page<DemandOrder>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String demandNo,
            @RequestParam(required = false) String materialCode) {
        Page<DemandOrder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DemandOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(demandNo)) {
            wrapper.like(DemandOrder::getDemandNo, demandNo);
        }
        if (StringUtils.hasText(materialCode)) {
            wrapper.like(DemandOrder::getMaterialCode, materialCode);
        }
        wrapper.orderByDesc(DemandOrder::getCreateTime);
        return Result.success(demandOrderService.page(page, wrapper));
    }

    @PostMapping
    public Result<?> save(@RequestBody DemandOrder demandOrder) {
        demandOrderService.save(demandOrder);
        return Result.success();
    }

    @PostMapping("/batch")
    public Result<?> saveBatch(@RequestBody java.util.List<DemandOrder> list) {
        demandOrderService.saveBatch(list);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody DemandOrder demandOrder) {
        demandOrderService.updateById(demandOrder);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        demandOrderService.removeById(id);
        return Result.success();
    }
}

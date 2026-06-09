package com.wms.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.backend.common.Result;
import com.wms.backend.entity.Inventory;
import com.wms.backend.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/list")
    public Result<Page<Inventory>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String materialCode,
            @RequestParam(required = false) String materialName) {
        Page<Inventory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(materialCode)) {
            wrapper.like(Inventory::getMaterialCode, materialCode);
        }
        if (StringUtils.hasText(materialName)) {
            wrapper.like(Inventory::getMaterialName, materialName);
        }
        wrapper.orderByDesc(Inventory::getCreateTime);
        return Result.success(inventoryService.page(page, wrapper));
    }

    @GetMapping("/all")
    public Result<?> listAll() {
        return Result.success(inventoryService.list());
    }

    @GetMapping("/{id}")
    public Result<Inventory> getById(@PathVariable Long id) {
        return Result.success(inventoryService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Inventory inventory) {
        inventoryService.save(inventory);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Inventory inventory) {
        inventoryService.updateById(inventory);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        inventoryService.removeById(id);
        return Result.success();
    }

    /**
     * 获取低储预警列表
     */
    @GetMapping("/lowStock")
    public Result<List<Inventory>> getLowStockList() {
        List<Inventory> list = inventoryService.list(
                new LambdaQueryWrapper<Inventory>()
                        .apply("quantity <= low_storage_qty")
        );
        return Result.success(list);
    }

    /**
     * 获取高储预警列表
     */
    @GetMapping("/highStock")
    public Result<List<Inventory>> getHighStockList() {
        List<Inventory> list = inventoryService.list(
                new LambdaQueryWrapper<Inventory>()
                        .apply("quantity >= high_storage_qty")
        );
        return Result.success(list);
    }
}

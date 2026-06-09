package com.wms.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.backend.common.Result;
import com.wms.backend.entity.Packaging;
import com.wms.backend.service.PackagingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/packaging")
public class PackagingController {

    @Autowired
    private PackagingService packagingService;

    @GetMapping("/list")
    public Result<Page<Packaging>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String materialCode) {
        Page<Packaging> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Packaging> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(materialCode)) {
            wrapper.like(Packaging::getMaterialCode, materialCode);
        }
        wrapper.orderByDesc(Packaging::getCreateTime);
        return Result.success(packagingService.page(page, wrapper));
    }

    @GetMapping("/all")
    public Result<?> listAll() {
        return Result.success(packagingService.list());
    }

    @GetMapping("/{id}")
    public Result<Packaging> getById(@PathVariable Long id) {
        return Result.success(packagingService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Packaging packaging) {
        packagingService.save(packaging);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Packaging packaging) {
        packagingService.updateById(packaging);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        packagingService.removeById(id);
        return Result.success();
    }
}

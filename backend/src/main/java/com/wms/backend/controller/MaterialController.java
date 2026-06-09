package com.wms.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.backend.common.Result;
import com.wms.backend.entity.Material;
import com.wms.backend.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @GetMapping("/list")
    public Result<Page<Material>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String materialCode,
            @RequestParam(required = false) String materialName) {
        Page<Material> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(materialCode)) {
            wrapper.like(Material::getMaterialCode, materialCode);
        }
        if (StringUtils.hasText(materialName)) {
            wrapper.like(Material::getMaterialName, materialName);
        }
        wrapper.orderByDesc(Material::getCreateTime);
        return Result.success(materialService.page(page, wrapper));
    }

    @GetMapping("/all")
    public Result<?> listAll() {
        return Result.success(materialService.list());
    }

    @GetMapping("/{id}")
    public Result<Material> getById(@PathVariable Long id) {
        return Result.success(materialService.getById(id));
    }

    @PostMapping
    public Result<?> save(@RequestBody Material material) {
        materialService.save(material);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Material material) {
        materialService.updateById(material);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        materialService.removeById(id);
        return Result.success();
    }
}

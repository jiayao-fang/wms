package com.wms.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wms.backend.common.Result;
import com.wms.backend.entity.Barcode;
import com.wms.backend.service.BarcodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/barcode")
public class BarcodeController {

    @Autowired
    private BarcodeService barcodeService;

    @GetMapping("/list")
    public Result<Page<Barcode>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String materialCode,
            @RequestParam(required = false) String barcodeNo) {
        Page<Barcode> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Barcode> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(materialCode)) {
            wrapper.like(Barcode::getMaterialCode, materialCode);
        }
        if (StringUtils.hasText(barcodeNo)) {
            wrapper.like(Barcode::getBarcodeNo, barcodeNo);
        }
        wrapper.orderByDesc(Barcode::getCreateTime);
        return Result.success(barcodeService.page(page, wrapper));
    }

    @PostMapping
    public Result<?> save(@RequestBody Barcode barcode) {
        barcodeService.save(barcode);
        return Result.success();
    }

    @PutMapping
    public Result<?> update(@RequestBody Barcode barcode) {
        barcodeService.updateById(barcode);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        barcodeService.removeById(id);
        return Result.success();
    }
}

package com.wms.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.backend.entity.Barcode;
import com.wms.backend.mapper.BarcodeMapper;
import com.wms.backend.service.BarcodeService;
import org.springframework.stereotype.Service;

@Service
public class BarcodeServiceImpl extends ServiceImpl<BarcodeMapper, Barcode> implements BarcodeService {
}

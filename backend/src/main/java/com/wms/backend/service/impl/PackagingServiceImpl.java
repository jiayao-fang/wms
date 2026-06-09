package com.wms.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.backend.entity.Packaging;
import com.wms.backend.mapper.PackagingMapper;
import com.wms.backend.service.PackagingService;
import org.springframework.stereotype.Service;

@Service
public class PackagingServiceImpl extends ServiceImpl<PackagingMapper, Packaging> implements PackagingService {
}

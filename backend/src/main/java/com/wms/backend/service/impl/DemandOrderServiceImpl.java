package com.wms.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.backend.entity.DemandOrder;
import com.wms.backend.mapper.DemandOrderMapper;
import com.wms.backend.service.DemandOrderService;
import org.springframework.stereotype.Service;

@Service
public class DemandOrderServiceImpl extends ServiceImpl<DemandOrderMapper, DemandOrder>
        implements DemandOrderService {
}

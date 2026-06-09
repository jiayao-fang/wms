package com.wms.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.backend.entity.OutboundOrderDetail;
import com.wms.backend.mapper.OutboundOrderDetailMapper;
import com.wms.backend.service.OutboundOrderDetailService;
import org.springframework.stereotype.Service;

@Service
public class OutboundOrderDetailServiceImpl extends ServiceImpl<OutboundOrderDetailMapper, OutboundOrderDetail>
        implements OutboundOrderDetailService {
}

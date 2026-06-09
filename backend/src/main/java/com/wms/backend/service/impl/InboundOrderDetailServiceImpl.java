package com.wms.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wms.backend.entity.InboundOrderDetail;
import com.wms.backend.mapper.InboundOrderDetailMapper;
import com.wms.backend.service.InboundOrderDetailService;
import org.springframework.stereotype.Service;

@Service
public class InboundOrderDetailServiceImpl extends ServiceImpl<InboundOrderDetailMapper, InboundOrderDetail>
        implements InboundOrderDetailService {
}

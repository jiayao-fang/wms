package com.wms.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wms.backend.entity.OutboundOrder;

public interface OutboundOrderService extends IService<OutboundOrder> {
    /**
     * 创建出库单（含明细）
     */
    OutboundOrder createOutboundOrder(OutboundOrder order, java.util.List<com.wms.backend.entity.OutboundOrderDetail> details);

    /**
     * 确认出库
     */
    void confirmOutbound(Long detailId, Integer actualQty);
}

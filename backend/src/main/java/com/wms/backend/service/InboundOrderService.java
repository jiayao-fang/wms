package com.wms.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wms.backend.entity.InboundOrder;

public interface InboundOrderService extends IService<InboundOrder> {
    /**
     * 创建入库单（含明细）
     */
    InboundOrder createInboundOrder(InboundOrder order, java.util.List<com.wms.backend.entity.InboundOrderDetail> details);

    /**
     * 修改入库单（含明细更新）
     */
    void updateInboundOrder(InboundOrder order, java.util.List<com.wms.backend.entity.InboundOrderDetail> details);

    /**
     * 确认入库
     */
    void confirmInbound(Long detailId, Integer actualQty);
}

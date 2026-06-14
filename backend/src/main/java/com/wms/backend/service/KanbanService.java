package com.wms.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wms.backend.entity.InboundOrder;
import com.wms.backend.entity.InboundOrderDetail;
import com.wms.backend.entity.Kanban;

import java.util.List;

public interface KanbanService extends IService<Kanban> {
    /**
     * 生成看板编号
     */
    String generateKanbanNo();

    /**
     * 扫码入库 - 根据看板条码创建入库记录
     */
    void scanInbound(String barcodeNo, String operator);

    /**
     * 根据入库单明细自动生成看板（包裹）
     * 每条明细按 plannedQty / packagingCapacity 计算包裹数，向上取整
     * 每个包裹生成一个看板记录
     */
    void generateKanbanForInboundOrder(InboundOrder order, List<InboundOrderDetail> details);

    /**
     * 删除入库单关联的所有看板（用于更新入库单前清理旧看板）
     */
    void removeByInboundOrderId(Long inboundOrderId);

    /**
     * 查询入库单关联的所有看板
     */
    List<Kanban> listByInboundOrderId(Long inboundOrderId);

    /**
     * 按看板ID确认单个包裹入库
     * 累加关联明细的实际入库数量，并更新看板状态为已入库
     */
    void confirmInboundByKanbanId(Long kanbanId, String operator);

    /**
     * 批量标记看板为已打印
     */
    void markPrintedBatch(List<Long> kanbanIds);
}

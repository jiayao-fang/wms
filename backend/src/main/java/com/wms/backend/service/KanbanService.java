package com.wms.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wms.backend.entity.Kanban;

public interface KanbanService extends IService<Kanban> {
    /**
     * 生成看板编号
     */
    String generateKanbanNo();

    /**
     * 扫码入库 - 根据看板条码创建入库记录
     */
    void scanInbound(String barcodeNo, String operator);
}

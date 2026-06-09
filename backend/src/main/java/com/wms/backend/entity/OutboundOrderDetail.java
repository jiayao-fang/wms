package com.wms.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 出库单明细实体
 */
@Data
@TableName("outbound_order_detail")
public class OutboundOrderDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long outboundOrderId;
    private String orderNo;
    private String materialCode;
    private String materialName;
    private String packagingCode;
    private Integer plannedQty;
    private Integer actualQty;
    /** 出库状态:0-未完成,1-已完成 */
    private Integer status;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}

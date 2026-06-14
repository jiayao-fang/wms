package com.wms.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 看板实体
 */
@Data
@TableName("kanban")
public class Kanban {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String kanbanNo;
    /** 关联入库单ID */
    private Long inboundOrderId;
    /** 关联入库单明细ID */
    private Long inboundOrderDetailId;
    /** 包裹序号（第几个包裹） */
    private Integer packageNo;
    /** 总包裹数 */
    private Integer totalPackages;
    private String materialCode;
    private String materialName;
    private Long supplierId;
    private String supplierName;
    private String supplierCode;
    /** 本包裹数量 */
    private Integer quantity;
    private Integer packagingCapacity;
    private String packagingModel;
    private String location;
    private String warehouseArea;
    private String barcode;
    private String kanbanType;
    /** 看板状态:0-空闲,1-已发运,2-已收货,3-已入库 */
    private Integer status;
    /** 打印状态:0-未打印,1-已打印 */
    private Integer printStatus;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime printTime;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate inboundDate;
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime inboundTime;
    private String estimatedArrival;
    private String transferStatus;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}

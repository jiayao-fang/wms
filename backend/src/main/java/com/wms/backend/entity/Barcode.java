package com.wms.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 条码实体
 */
@Data
@TableName("barcode")
public class Barcode {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String materialCode;
    private String barcodeNo;
    /** 出入库状态:0-未使用,1-已入库,2-已出库 */
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}

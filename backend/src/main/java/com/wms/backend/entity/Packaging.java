package com.wms.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 包装/器具实体
 */
@Data
@TableName("packaging")
public class Packaging {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long materialId;
    private String materialCode;
    private Long supplierId;
    private String packagingModel;
    private Integer packagingCapacity;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}

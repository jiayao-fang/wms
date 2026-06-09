package com.wms.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wms.backend.entity.OutboundOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OutboundOrderMapper extends BaseMapper<OutboundOrder> {
}

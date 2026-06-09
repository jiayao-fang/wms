package com.wms.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wms.backend.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {
}

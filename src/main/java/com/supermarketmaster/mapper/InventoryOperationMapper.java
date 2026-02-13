package com.supermarketmaster.mapper;

import com.supermarketmaster.entity.InventoryOperation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 库存操作记录表 Mapper 接口
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Mapper
public interface InventoryOperationMapper extends BaseMapper<InventoryOperation> {

}

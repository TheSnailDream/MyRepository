package com.supermarketmaster.mapper;

import com.supermarketmaster.entity.Order;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 订单表 Mapper 接口
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

}

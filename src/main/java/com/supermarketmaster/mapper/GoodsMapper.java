package com.supermarketmaster.mapper;

import com.supermarketmaster.entity.Goods;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 商品表 Mapper 接口
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {

}

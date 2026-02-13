package com.supermarketmaster.mapper;

import com.supermarketmaster.entity.Category;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 商品分类表 Mapper 接口
 * </p>
 *
 * @author baomidou
 * @since 2026-02-10
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

}

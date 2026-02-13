package com.supermarketmaster.mapper;

import com.supermarketmaster.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户表 Mapper 接口
 * 所有基础CRUD方法都在继承的父类中包含， Mappe不再重复生成
 * @since 2026-02-10
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}

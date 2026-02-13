package com.supermarketmaster.service;

import com.supermarketmaster.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户表 服务类
 * @since 2026-02-10
 */
public interface UserService extends IService<User> {

    // 根据用户名查询用户
    User getUserByUsername(String username);

    // 修改密码
    boolean updatePassword(Integer userId, String oldPassword, String newPassword);

    // 重置密码
    boolean resetPassword(Integer userId);

    // 启用/禁用用户
    boolean updateStatus(Integer userId, Integer status);
}

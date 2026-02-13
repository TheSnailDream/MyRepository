package com.supermarketmaster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.supermarketmaster.entity.User;
import com.supermarketmaster.mapper.UserMapper;
import com.supermarketmaster.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 *
 * @since 2026-02-10
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User getUserByUsername(String username) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        queryWrapper.eq("deleted", 0);
        return getOne(queryWrapper);
    }
    @Override
    public boolean updatePassword(Integer userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null || !user.getPassword().equals(oldPassword)) {
            return false;
        }

        user.setPassword(newPassword);
        return updateById(user);
    }

    @Override
    public boolean resetPassword(Integer userId) {
        User user = getById(userId);
        if (user == null) {
            return false;
        }

        // 重置为默认密码
        user.setPassword("12345");
        return updateById(user);
    }

    @Override
    public boolean updateStatus(Integer userId, Integer status) {
        return false;
    }

    public boolean updateStatus(Integer userId, Byte status) {
        User user = new User();
        user.setId(userId);
        user.setStatus(status);
        return updateById(user);
    }
}
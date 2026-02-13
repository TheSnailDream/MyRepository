package com.supermarketmaster.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supermarketmaster.annotation.RequireRole;
import com.supermarketmaster.common.Result;
import com.supermarketmaster.dto.UserDTO;
import com.supermarketmaster.entity.User;
import com.supermarketmaster.service.UserService;
import com.supermarketmaster.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户表 前端控制器
 *
 * @since 2026-02-10
 */

@RestController
@RequestMapping("/user")
@RequireRole({"admin"}) // 只有管理员可以访问
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 用户分页查询
     */
    @GetMapping("/page")
    public Result<Page<UserVO>> getUserPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String role) {

        Page<User> page = new Page<>(pageNum, pageSize);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();

        if (username != null && !username.isEmpty()) {
            queryWrapper.like("username", username);
        }
        if (realName != null && !realName.isEmpty()) {
            queryWrapper.like("real_name", realName);
        }
        if (role != null && !role.isEmpty()) {
            queryWrapper.eq("role", role);
        }
        queryWrapper.eq("deleted", 0);
        queryWrapper.orderByDesc("create_time");

        Page<User> userPage = userService.page(page, queryWrapper);

        // 转换为VO
        Page<UserVO> voPage = new Page<>();
        BeanUtils.copyProperties(userPage, voPage);

        List<UserVO> voList = userPage.getRecords().stream().map(user -> {
            UserVO vo = new UserVO();
            BeanUtils.copyProperties(user, vo);
            // 设置角色名称
            String roleName = getRoleName(user.getRole());
            vo.setRoleName(roleName);
            // 设置状态描述
            vo.setStatusDesc(user.getStatus() == 1 ? "正常" : "禁用");
            return vo;
        }).collect(Collectors.toList());

        voPage.setRecords(voList);
        return Result.success(voPage);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(@PathVariable Integer id) {
        User user = userService.getById(id);
        if (user == null || user.getDeleted() == 1) {
            return Result.error("用户不存在");
        }

        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        vo.setRoleName(getRoleName(user.getRole()));
        vo.setStatusDesc(user.getStatus() == 1 ? "正常" : "禁用");

        return Result.success(vo);
    }

    /**
     * 添加用户
     */
    @PostMapping
    public Result<String> addUser(@Validated @RequestBody UserDTO userDTO) {
        // 检查用户名是否已存在
        User existUser = userService.getUserByUsername(userDTO.getUsername());
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        user.setStatus((byte) 1); // 默认启用

        boolean saved = userService.save(user);
        if (saved) {
            return Result.success("添加成功");
        }
        return Result.error("添加失败");
    }

    /**
     * 修改用户
     */
    @PutMapping("/{id}")
    public Result<String> updateUser(@PathVariable Integer id, @Validated @RequestBody UserDTO userDTO) {
        User user = userService.getById(id);
        if (user == null || user.getDeleted() == 1) {
            return Result.error("用户不存在");
        }

        // 如果修改了用户名，检查是否重复
        if (!user.getUsername().equals(userDTO.getUsername())) {
            User existUser = userService.getUserByUsername(userDTO.getUsername());
            if (existUser != null && !existUser.getId().equals(id)) {
                return Result.error("用户名已存在");
            }
        }

        BeanUtils.copyProperties(userDTO, user);
        user.setId(id);

        boolean updated = userService.updateById(user);
        if (updated) {
            return Result.success("修改成功");
        }
        return Result.error("修改失败");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Integer id) {
        // 逻辑删除
        User user = new User();
        user.setId(id);
        user.setDeleted((byte) 1);

        boolean deleted = userService.updateById(user);
        if (deleted) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 修改用户状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Integer id, @RequestParam Integer status) {
        boolean updated = userService.updateStatus(id, status);
        if (updated) {
            return Result.success(status == 1 ? "启用成功" : "禁用成功");
        }
        return Result.error("操作失败");
    }

    /**
     * 重置密码
     */
    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Integer id) {
        boolean reset = userService.resetPassword(id);
        if (reset) {
            return Result.success("密码重置成功");
        }
        return Result.error("重置失败");
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestAttribute Integer userId,
                                       @RequestParam String oldPassword,
                                       @RequestParam String newPassword) {
        boolean updated = userService.updatePassword(userId, oldPassword, newPassword);
        if (updated) {
            return Result.success("密码修改成功");
        }
        return Result.error("原密码错误");
    }

    // 辅助方法：获取角色名称
    private String getRoleName(String role) {
        switch (role) {
            case "admin":
                return "管理员";
            case "purchase":
                return "采购员";
            case "inventory":
                return "库存管理员";
            case "cashier":
                return "收银员";
            default:
                return "未知";
        }
    }
}
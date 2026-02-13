package com.supermarketmaster.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.supermarketmaster.common.Result;
import com.supermarketmaster.entity.User;
import com.supermarketmaster.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private UserService userService;

    /**
     * 测试查询所有用户
     */
    @GetMapping("/users")
    public Result<List<User>> getAllUsers() {
        List<User> users = userService.list();
        return Result.success(users);
    }

    /**
     * 测试分页查询用户
     */
    @GetMapping("/users/page")
    public Result<Page<User>> getUserPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        Page<User> result = userService.page(page);
        return Result.success(result);
    }

    /**
     * 测试添加用户
     */
    @PostMapping("/users")
    public Result<User> addUser(@RequestBody User user) {
        boolean saved = userService.save(user);
        if (saved) {
            return Result.success(user);
        }
        return Result.error("添加用户失败");
    }

    /**
     * 测试修改用户
     */
    @PutMapping("/users/{id}")
    public Result<User> updateUser(@PathVariable Integer id, @RequestBody User user) {
        user.setId(id);
        boolean updated = userService.updateById(user);
        if (updated) {
            return Result.success(user);
        }
        return Result.error("修改用户失败");
    }

    /**
     * 测试删除用户
     */
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Integer id) {
        boolean removed = userService.removeById(id);
        if (removed) {
            return Result.success();
        }
        return Result.error("删除用户失败");
    }
}
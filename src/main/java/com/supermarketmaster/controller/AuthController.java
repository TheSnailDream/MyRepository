package com.supermarketmaster.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.supermarketmaster.common.Result;
import com.supermarketmaster.dto.LoginDTO;
import com.supermarketmaster.entity.User;
import com.supermarketmaster.interceptor.IgnoreAuth;
import com.supermarketmaster.service.UserService;
import com.supermarketmaster.util.JwtUtil;
import com.supermarketmaster.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @IgnoreAuth
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        // 查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginDTO.getUsername());
        queryWrapper.eq("deleted", 0);
        User user = userService.getOne(queryWrapper);

        if (user == null) {
            return Result.error(401, "用户名或密码错误");
        }

        // 验证密码（这里简单比较，实际应该加密存储）
        if (!user.getPassword().equals(loginDTO.getPassword())) {
            return Result.error(401, "用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            return Result.error(403, "账号已被禁用");
        }

        // 生成token
        String token = jwtUtil.generateToken(
                user.getUsername(),
                user.getRole(),
                user.getId()
        );

        // 返回登录信息
        LoginVO loginVO = new LoginVO(
                token,
                user.getUsername(),
                user.getRealName(),
                user.getRole(),
                user.getAvatar()
        );

        return Result.success("登录成功", loginVO);
    }

    @IgnoreAuth
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "${jwt.header}", required = false) String token) {
        // 实际项目中可以将token加入黑名单
        return Result.success("退出成功");
    }

    @GetMapping("/info")
    public Result<LoginVO> getInfo(@RequestAttribute String username,
                                   @RequestAttribute String role,
                                   @RequestAttribute Integer userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error(401, "用户不存在");
        }

        LoginVO loginVO = new LoginVO(
                null, // 不返回token
                user.getUsername(),
                user.getRealName(),
                user.getRole(),
                user.getAvatar()
        );

        return Result.success(loginVO);
    }
}


package com.wms.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wms.backend.common.Result;
import com.wms.backend.entity.User;
import com.wms.backend.mapper.UserMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserMapper userMapper;

    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginRequest req) {
        if (req.getUsername() == null || req.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, req.getUsername())
        );

        if (user == null) {
            return Result.error("用户名不存在");
        }

        if (!user.getPassword().equals(req.getPassword())) {
            return Result.error("密码错误");
        }

        if (user.getStatus() != 1) {
            return Result.error("账户已被禁用");
        }

        // 生成 Token
        String token = UUID.randomUUID().toString().replace("-", "");
        user.setToken(token);
        userMapper.updateById(user);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());

        return Result.success(data);
    }

    @PostMapping("/logout")
    public Result<?> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            User user = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getToken, token)
            );
            if (user != null) {
                user.setToken(null);
                userMapper.updateById(user);
            }
        }
        return Result.success();
    }

    @GetMapping("/userinfo")
    public Result<?> getUserInfo(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            User user = userMapper.selectOne(
                    new LambdaQueryWrapper<User>().eq(User::getToken, token)
            );
            if (user != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("username", user.getUsername());
                data.put("realName", user.getRealName());
                data.put("role", user.getRole());
                return Result.success(data);
            }
        }
        return Result.error(401, "未登录");
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}

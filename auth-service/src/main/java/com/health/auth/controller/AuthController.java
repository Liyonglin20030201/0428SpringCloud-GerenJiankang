package com.health.auth.controller;

import com.health.common.dto.LoginDTO;
import com.health.common.dto.RegisterDTO;
import com.health.common.entity.User;
import com.health.common.result.Result;
import com.health.auth.service.UserService;
import com.health.common.util.JwtUtil;
import com.health.common.vo.LoginUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证接口", description = "用户登录注册相关接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginUserVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginUserVO vo = userService.login(loginDTO);
        return Result.success("登录成功", vo);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Boolean> register(@Valid @RequestBody RegisterDTO registerDTO) {
        boolean result = userService.register(registerDTO);
        return Result.success("注册成功", result);
    }

    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public Result<Boolean> logout(@RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        userService.logout(userId);
        return Result.success("登出成功", true);
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/refresh")
    public Result<String> refreshToken(@RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        if (!JwtUtil.validateToken(actualToken)) {
            return Result.failed("Token无效");
        }
        Long userId = JwtUtil.getUserId(actualToken);
        String username = JwtUtil.getUsername(actualToken);
        String roleCode = JwtUtil.getRoleCode(actualToken);
        String newToken = JwtUtil.generateToken(userId, username, roleCode);
        return Result.success(newToken);
    }
}

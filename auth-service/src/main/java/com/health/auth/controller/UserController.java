package com.health.auth.controller;

import com.health.common.entity.User;
import com.health.common.result.Result;
import com.health.auth.service.UserService;
import com.health.common.util.JwtUtil;
import com.health.common.vo.LoginUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户接口", description = "用户信息管理接口")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/current")
    public Result<LoginUserVO> getCurrentUser(@RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        LoginUserVO vo = userService.getCurrentUserInfo(userId);
        return Result.success(vo);
    }

    @Operation(summary = "根据ID获取用户信息")
    @GetMapping("/info/{id}")
    public Result<User> getUserById(@PathVariable("id") Long id) {
        User user = userService.getById(id);
        return Result.success(user);
    }

    @Operation(summary = "根据用户名获取用户信息")
    @GetMapping("/info/username")
    public Result<User> getUserByUsername(@RequestParam("username") String username) {
        User user = userService.getByUsername(username);
        return Result.success(user);
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/update")
    public Result<Boolean> updateUser(@RequestBody User user,
                                        @RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        user.setId(userId);
        boolean result = userService.updateUser(user);
        return Result.success(result);
    }

    @Operation(summary = "修改密码")
    @PostMapping("/password")
    public Result<Boolean> changePassword(@RequestParam("oldPassword") String oldPassword,
                                            @RequestParam("newPassword") String newPassword,
                                            @RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        User user = userService.getById(userId);
        if (user == null) {
            return Result.failed("用户不存在");
        }
        return Result.success(true);
    }
}

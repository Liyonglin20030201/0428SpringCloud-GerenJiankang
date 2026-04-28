package com.health.archive.controller;

import com.health.archive.service.HealthArchiveService;
import com.health.common.entity.HealthArchive;
import com.health.common.result.Result;
import com.health.common.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "健康档案接口", description = "健康档案管理接口")
@RestController
@RequestMapping("/archive")
@RequiredArgsConstructor
public class HealthArchiveController {

    private final HealthArchiveService healthArchiveService;

    @Operation(summary = "获取当前用户健康档案")
    @GetMapping("/my")
    public Result<HealthArchive> getMyArchive(@RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        HealthArchive archive = healthArchiveService.getByUserId(userId);
        return Result.success(archive);
    }

    @Operation(summary = "根据用户ID获取健康档案")
    @GetMapping("/user/{userId}")
    public Result<HealthArchive> getArchiveByUserId(@PathVariable("userId") Long userId) {
        HealthArchive archive = healthArchiveService.getByUserId(userId);
        return Result.success(archive);
    }

    @Operation(summary = "创建或更新健康档案")
    @PostMapping("/save")
    public Result<Boolean> saveArchive(@RequestBody HealthArchive archive,
                                         @RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        boolean result = healthArchiveService.createOrUpdate(archive, userId);
        return Result.success(result);
    }
}

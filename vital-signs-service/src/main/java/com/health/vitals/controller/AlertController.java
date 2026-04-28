package com.health.vitals.controller;

import com.health.common.entity.AlertRule;
import com.health.common.entity.HealthAlert;
import com.health.common.result.Result;
import com.health.common.util.JwtUtil;
import com.health.vitals.service.AlertRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "预警接口", description = "健康预警和规则配置接口")
@RestController
@RequestMapping("/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertRuleService alertRuleService;

    @Operation(summary = "获取预警列表")
    @GetMapping("/list")
    public Result<List<HealthAlert>> getAlertList(
            @RequestHeader("Authorization") String token,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "limit", required = false, defaultValue = "10") Integer limit) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        
        List<HealthAlert> alerts = alertRuleService.getUserAlerts(userId, status, limit);
        return Result.success(alerts);
    }

    @Operation(summary = "更新预警状态")
    @PutMapping("/{alertId}/status")
    public Result<Boolean> updateAlertStatus(
            @PathVariable("alertId") Long alertId,
            @RequestParam("status") Integer status,
            @RequestParam(value = "remark", required = false) String remark,
            @RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        
        boolean result = alertRuleService.updateAlertStatus(alertId, userId, status, remark);
        return Result.success(result);
    }

    @Operation(summary = "获取预警规则配置")
    @GetMapping("/config")
    public Result<List<AlertRule>> getAlertConfig() {
        List<AlertRule> rules = alertRuleService.getAllEnabledRules();
        return Result.success(rules);
    }

    @Operation(summary = "更新预警规则配置")
    @PutMapping("/config/{ruleId}")
    public Result<Boolean> updateAlertConfig(
            @PathVariable("ruleId") Long ruleId,
            @RequestBody AlertRule rule) {
        rule.setId(ruleId);
        boolean result = alertRuleService.updateRuleConfig(rule);
        return Result.success(result);
    }

    @Operation(summary = "手动触发预警检查")
    @PostMapping("/check")
    public Result<Map<String, Object>> checkAlerts(@RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        
        alertRuleService.generateAlertsForUser(userId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("userId", userId);
        result.put("message", "预警检查完成");
        
        return Result.success(result);
    }
}

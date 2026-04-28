package com.health.vitals.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.health.common.entity.VitalSigns;
import com.health.common.result.PageResult;
import com.health.common.result.Result;
import com.health.common.util.JwtUtil;
import com.health.common.vo.HealthTrendVO;
import com.health.common.vo.ShareLinkVO;
import com.health.vitals.service.VitalSignsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Tag(name = "体征数据接口", description = "体征数据录入与查询接口")
@RestController
@RequestMapping("/vitals")
@RequiredArgsConstructor
public class VitalSignsController {

    private final VitalSignsService vitalSignsService;

    @Operation(summary = "获取最新体征数据")
    @GetMapping("/latest")
    public Result<VitalSigns> getLatest(@RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        VitalSigns vitalSigns = vitalSignsService.getLatestByUserId(userId);
        return Result.success(vitalSigns);
    }

    @Operation(summary = "根据用户ID获取最新体征数据")
    @GetMapping("/latest/{userId}")
    public Result<VitalSigns> getLatestByUserId(@PathVariable("userId") Long userId) {
        VitalSigns vitalSigns = vitalSignsService.getLatestByUserId(userId);
        return Result.success(vitalSigns);
    }

    @Operation(summary = "获取体征数据列表")
    @GetMapping("/list")
    public Result<List<VitalSigns>> getList(
            @RequestHeader("Authorization") String token,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(value = "limit", required = false, defaultValue = "30") Integer limit) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        List<VitalSigns> list = vitalSignsService.getByUserId(userId, startDate, endDate, limit);
        return Result.success(list);
    }

    @Operation(summary = "根据用户ID获取体征数据列表")
    @GetMapping("/list/{userId}")
    public Result<List<VitalSigns>> getListByUserId(
            @PathVariable("userId") Long userId,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(value = "limit", required = false, defaultValue = "30") Integer limit) {
        List<VitalSigns> list = vitalSignsService.getByUserId(userId, startDate, endDate, limit);
        return Result.success(list);
    }

    @Operation(summary = "分页获取体征数据")
    @GetMapping("/page")
    public Result<PageResult<VitalSigns>> getPage(
            @RequestHeader("Authorization") String token,
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        Page<VitalSigns> page = vitalSignsService.getPageByUserId(userId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    @Operation(summary = "获取健康趋势数据")
    @GetMapping("/trend")
    public Result<HealthTrendVO> getTrend(
            @RequestHeader("Authorization") String token,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        HealthTrendVO trend = vitalSignsService.getTrendData(userId, startDate, endDate);
        return Result.success(trend);
    }

    @Operation(summary = "录入体征数据")
    @PostMapping("/add")
    public Result<Boolean> addVitalSigns(@RequestBody VitalSigns vitalSigns,
                                            @RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        boolean result = vitalSignsService.addVitalSigns(vitalSigns, userId);
        return Result.success(result);
    }

    @Operation(summary = "导出Excel")
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(
            @RequestHeader("Authorization") String token,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        
        byte[] data = vitalSignsService.exportToExcel(userId, startDate, endDate);
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String fileName = "体征数据_" + userId + "_" + timestamp + ".xlsx";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", URLEncoder.encode(fileName, StandardCharsets.UTF_8));
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    @Operation(summary = "导出PDF")
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @RequestHeader("Authorization") String token,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        String username = JwtUtil.getUsername(actualToken);
        
        byte[] data = vitalSignsService.exportToPdf(userId, username, startDate, endDate);
        
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String fileName = "体征数据_" + userId + "_" + timestamp + ".pdf";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", URLEncoder.encode(fileName, StandardCharsets.UTF_8));
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(data);
    }

    @Operation(summary = "生成分享链接和二维码")
    @PostMapping("/share/{recordId}")
    public Result<ShareLinkVO> generateShareLink(
            @PathVariable("recordId") Long recordId,
            @RequestParam(value = "expireMinutes", required = false, defaultValue = "1440") Integer expireMinutes,
            @RequestHeader("Authorization") String token) {
        String actualToken = token.replace("Bearer ", "");
        Long userId = JwtUtil.getUserId(actualToken);
        
        ShareLinkVO shareLink = vitalSignsService.generateShareLink(userId, recordId, expireMinutes);
        return Result.success(shareLink);
    }
}

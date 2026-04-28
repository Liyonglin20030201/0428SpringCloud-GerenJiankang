package com.health.vitals.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.health.common.entity.VitalSigns;
import com.health.common.vo.HealthTrendVO;
import com.health.common.vo.ShareLinkVO;

import java.time.LocalDateTime;
import java.util.List;

public interface VitalSignsService extends IService<VitalSigns> {

    VitalSigns getLatestByUserId(Long userId);

    List<VitalSigns> getByUserId(Long userId, LocalDateTime startDate, LocalDateTime endDate, Integer limit);

    Page<VitalSigns> getPageByUserId(Long userId, Integer pageNum, Integer pageSize);

    HealthTrendVO getTrendData(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    boolean addVitalSigns(VitalSigns vitalSigns, Long userId);

    byte[] exportToExcel(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    byte[] exportToPdf(Long userId, String userName, LocalDateTime startDate, LocalDateTime endDate);

    ShareLinkVO generateShareLink(Long userId, Long recordId, Integer expireMinutes);
}

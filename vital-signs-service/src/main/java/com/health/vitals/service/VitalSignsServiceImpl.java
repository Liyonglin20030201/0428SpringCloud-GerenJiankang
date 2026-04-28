package com.health.vitals.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.common.constant.CommonConstants;
import com.health.common.entity.VitalSigns;
import com.health.common.vo.HealthTrendVO;
import com.health.common.vo.ShareLinkVO;
import com.health.vitals.mapper.VitalSignsMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VitalSignsServiceImpl extends ServiceImpl<VitalSignsMapper, VitalSigns> implements VitalSignsService {

    private final VitalSignsMapper vitalSignsMapper;
    private final ExportService exportService;
    private final PdfExportService pdfExportService;
    private final ShareService shareService;

    @Override
    public VitalSigns getLatestByUserId(Long userId) {
        return vitalSignsMapper.selectOne(
                new LambdaQueryWrapper<VitalSigns>()
                        .eq(VitalSigns::getUserId, userId)
                        .eq(VitalSigns::getDeleted, CommonConstants.NOT_DELETED)
                        .orderByDesc(VitalSigns::getRecordTime)
                        .last("LIMIT 1")
        );
    }

    @Override
    public List<VitalSigns> getByUserId(Long userId, LocalDateTime startDate, LocalDateTime endDate, Integer limit) {
        LambdaQueryWrapper<VitalSigns> wrapper = new LambdaQueryWrapper<VitalSigns>()
                .eq(VitalSigns::getUserId, userId)
                .eq(VitalSigns::getDeleted, CommonConstants.NOT_DELETED);

        if (startDate != null) {
            wrapper.ge(VitalSigns::getRecordTime, startDate);
        }
        if (endDate != null) {
            wrapper.le(VitalSigns::getRecordTime, endDate);
        }

        wrapper.orderByDesc(VitalSigns::getRecordTime);

        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }

        return vitalSignsMapper.selectList(wrapper);
    }

    @Override
    public Page<VitalSigns> getPageByUserId(Long userId, Integer pageNum, Integer pageSize) {
        Page<VitalSigns> page = new Page<>(pageNum, pageSize);
        return vitalSignsMapper.selectPage(page,
                new LambdaQueryWrapper<VitalSigns>()
                        .eq(VitalSigns::getUserId, userId)
                        .eq(VitalSigns::getDeleted, CommonConstants.NOT_DELETED)
                        .orderByDesc(VitalSigns::getRecordTime)
        );
    }

    @Override
    public HealthTrendVO getTrendData(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        List<VitalSigns> records = getByUserId(userId, startDate, endDate, 30);

        HealthTrendVO vo = new HealthTrendVO();
        if (CollectionUtils.isEmpty(records)) {
            vo.setDates(new ArrayList<>());
            vo.setSystolicPressures(new ArrayList<>());
            vo.setDiastolicPressures(new ArrayList<>());
            vo.setHeartRates(new ArrayList<>());
            vo.setBloodGlucoses(new ArrayList<>());
            vo.setWeights(new ArrayList<>());
            return vo;
        }

        List<VitalSigns> sortedRecords = records.stream()
                .sorted((r1, r2) -> r1.getRecordTime().compareTo(r2.getRecordTime()))
                .collect(Collectors.toList());

        vo.setDates(sortedRecords.stream()
                .map(r -> r.getRecordTime().toLocalDate().toString())
                .collect(Collectors.toList()));
        vo.setSystolicPressures(sortedRecords.stream()
                .map(VitalSigns::getSystolicPressure)
                .collect(Collectors.toList()));
        vo.setDiastolicPressures(sortedRecords.stream()
                .map(VitalSigns::getDiastolicPressure)
                .collect(Collectors.toList()));
        vo.setHeartRates(sortedRecords.stream()
                .map(VitalSigns::getHeartRate)
                .collect(Collectors.toList()));
        vo.setBloodGlucoses(sortedRecords.stream()
                .map(VitalSigns::getBloodGlucose)
                .collect(Collectors.toList()));
        vo.setWeights(sortedRecords.stream()
                .map(VitalSigns::getWeight)
                .collect(Collectors.toList()));

        return vo;
    }

    @Override
    public boolean addVitalSigns(VitalSigns vitalSigns, Long userId) {
        vitalSigns.setUserId(userId);
        if (vitalSigns.getRecordTime() == null) {
            vitalSigns.setRecordTime(LocalDateTime.now());
        }
        vitalSigns.setDeleted(CommonConstants.NOT_DELETED);
        return save(vitalSigns);
    }

    @Override
    public byte[] exportToExcel(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        List<VitalSigns> list = getByUserId(userId, startDate, endDate, 1000);
        return exportService.exportToExcel(list);
    }

    @Override
    public byte[] exportToPdf(Long userId, String userName, LocalDateTime startDate, LocalDateTime endDate) {
        List<VitalSigns> list = getByUserId(userId, startDate, endDate, 1000);
        return pdfExportService.exportToPdf(userId, userName, list);
    }

    @Override
    public ShareLinkVO generateShareLink(Long userId, Long recordId, Integer expireMinutes) {
        return shareService.generateShareLink(userId, recordId, expireMinutes);
    }
}

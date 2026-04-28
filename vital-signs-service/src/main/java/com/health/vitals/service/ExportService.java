package com.health.vitals.service;

import com.alibaba.excel.EasyExcel;
import com.health.common.entity.VitalSigns;
import com.health.common.vo.VitalSignsExcelVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public byte[] exportToExcel(List<VitalSigns> vitalSignsList) {
        if (vitalSignsList == null || vitalSignsList.isEmpty()) {
            return new byte[0];
        }

        List<VitalSignsExcelVO> voList = vitalSignsList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            EasyExcel.write(outputStream, VitalSignsExcelVO.class)
                    .sheet("体征数据")
                    .doWrite(voList);
            log.info("导出Excel成功，记录数: {}", voList.size());
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("导出Excel失败: {}", e.getMessage(), e);
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    private VitalSignsExcelVO convertToVO(VitalSigns vitalSigns) {
        VitalSignsExcelVO vo = new VitalSignsExcelVO();
        if (vitalSigns.getRecordTime() != null) {
            vo.setRecordTime(vitalSigns.getRecordTime().format(DATE_FORMATTER));
        }
        vo.setSystolicPressure(vitalSigns.getSystolicPressure());
        vo.setDiastolicPressure(vitalSigns.getDiastolicPressure());
        vo.setHeartRate(vitalSigns.getHeartRate());
        vo.setTemperature(vitalSigns.getTemperature());
        vo.setOxygenSaturation(vitalSigns.getOxygenSaturation());
        vo.setBloodGlucose(vitalSigns.getBloodGlucose());
        vo.setWeight(vitalSigns.getWeight());
        vo.setRemarks(vitalSigns.getRemarks());
        return vo;
    }

    public String generateExcelFileName(Long userId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "体征数据_" + userId + "_" + timestamp + ".xlsx";
    }

    public String generatePdfFileName(Long userId) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "体征数据_" + userId + "_" + timestamp + ".pdf";
    }
}

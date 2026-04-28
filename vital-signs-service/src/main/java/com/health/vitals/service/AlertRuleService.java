package com.health.vitals.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.common.constant.CommonConstants;
import com.health.common.entity.AlertRule;
import com.health.common.entity.HealthAlert;
import com.health.common.entity.VitalSigns;
import com.health.vitals.mapper.AlertRuleMapper;
import com.health.vitals.mapper.HealthAlertMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertRuleService extends ServiceImpl<AlertRuleMapper, AlertRule> {

    private final AlertRuleMapper alertRuleMapper;
    private final HealthAlertMapper healthAlertMapper;
    private final VitalSignsService vitalSignsService;

    private static final Map<String, String> FIELD_MAP = new HashMap<>();
    static {
        FIELD_MAP.put("systolicPressure", "收缩压");
        FIELD_MAP.put("diastolicPressure", "舒张压");
        FIELD_MAP.put("heartRate", "心率");
        FIELD_MAP.put("temperature", "体温");
        FIELD_MAP.put("oxygenSaturation", "血氧饱和度");
        FIELD_MAP.put("bloodGlucose", "血糖");
        FIELD_MAP.put("weight", "体重");
    }

    public List<AlertRule> getAllEnabledRules() {
        return alertRuleMapper.selectList(
                new LambdaQueryWrapper<AlertRule>()
                        .eq(AlertRule::getEnabled, CommonConstants.STATUS_ENABLED)
                        .eq(AlertRule::getDeleted, CommonConstants.NOT_DELETED)
                        .orderByAsc(AlertRule::getSortOrder)
        );
    }

    public AlertRule getByRuleCode(String ruleCode) {
        return alertRuleMapper.selectOne(
                new LambdaQueryWrapper<AlertRule>()
                        .eq(AlertRule::getRuleCode, ruleCode)
                        .eq(AlertRule::getDeleted, CommonConstants.NOT_DELETED)
        );
    }

    @Transactional
    public boolean updateRuleConfig(AlertRule rule) {
        rule.setUpdateTime(LocalDateTime.now());
        return updateById(rule);
    }

    @Transactional
    public void generateAlertsForUser(Long userId) {
        List<VitalSigns> recentRecords = vitalSignsService.getByUserId(
                userId,
                LocalDateTime.now().minusDays(7),
                LocalDateTime.now(),
                100
        );

        if (recentRecords == null || recentRecords.isEmpty()) {
            log.info("用户{}最近7天没有体征数据", userId);
            return;
        }

        List<AlertRule> rules = getAllEnabledRules();
        if (rules == null || rules.isEmpty()) {
            log.info("没有启用的预警规则");
            return;
        }

        for (VitalSigns record : recentRecords) {
            for (AlertRule rule : rules) {
                try {
                    checkAndGenerateAlert(userId, record, rule);
                } catch (Exception e) {
                    log.error("检查预警规则失败: ruleCode={}, error={}", rule.getRuleCode(), e.getMessage());
                }
            }
        }
    }

    private void checkAndGenerateAlert(Long userId, VitalSigns record, AlertRule rule) {
        Object fieldValue = getFieldValue(record, rule.getDataField());
        if (fieldValue == null) {
            return;
        }

        BigDecimal value = convertToBigDecimal(fieldValue);
        if (value == null) {
            return;
        }

        boolean match = matchRule(value, rule);
        if (!match) {
            return;
        }

        boolean exists = healthAlertMapper.exists(
                new LambdaQueryWrapper<HealthAlert>()
                        .eq(HealthAlert::getUserId, userId)
                        .eq(HealthAlert::getRelatedId, record.getId())
                        .eq(HealthAlert::getAlertType, rule.getAlertType())
                        .eq(HealthAlert::getDeleted, CommonConstants.NOT_DELETED)
                        .apply("DATE(create_time) = CURDATE()")
        );

        if (exists) {
            return;
        }

        HealthAlert alert = new HealthAlert();
        alert.setUserId(userId);
        alert.setAlertType(rule.getAlertType());
        alert.setAlertLevel(rule.getAlertLevel());

        String valueStr = formatValue(fieldValue, rule.getDataField());
        String title = rule.getAlertTitle().replace("{value}", valueStr);
        String content = rule.getAlertContent().replace("{value}", valueStr);

        alert.setTitle(title);
        alert.setContent(content);
        alert.setRelatedId(record.getId());
        alert.setRelatedType("VITAL_SIGNS");
        alert.setAlertValue(valueStr);
        alert.setReferenceRange(rule.getReferenceRange());
        alert.setStatus(CommonConstants.ALERT_STATUS_UNREAD);
        alert.setDeleted(CommonConstants.NOT_DELETED);

        healthAlertMapper.insert(alert);
        log.info("生成预警: userId={}, alertType={}, value={}", userId, rule.getAlertType(), valueStr);
    }

    private Object getFieldValue(VitalSigns record, String fieldName) {
        return switch (fieldName) {
            case "systolicPressure" -> record.getSystolicPressure();
            case "diastolicPressure" -> record.getDiastolicPressure();
            case "heartRate" -> record.getHeartRate();
            case "temperature" -> record.getTemperature();
            case "oxygenSaturation" -> record.getOxygenSaturation();
            case "bloodGlucose" -> record.getBloodGlucose();
            case "weight" -> record.getWeight();
            default -> null;
        };
    }

    private BigDecimal convertToBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        return null;
    }

    private String formatValue(Object value, String fieldName) {
        if (value == null) {
            return "";
        }
        String unit = switch (fieldName) {
            case "systolicPressure", "diastolicPressure" -> " mmHg";
            case "heartRate" -> " 次/分";
            case "temperature" -> " °C";
            case "oxygenSaturation" -> "%";
            case "bloodGlucose" -> " mmol/L";
            case "weight" -> " kg";
            default -> "";
        };
        return value + unit;
    }

    private boolean matchRule(BigDecimal value, AlertRule rule) {
        BigDecimal threshold = parseThreshold(rule.getThresholdValue());
        BigDecimal thresholdMax = parseThreshold(rule.getThresholdMax());

        return switch (rule.getOperator()) {
            case "gt" -> value.compareTo(threshold) > 0;
            case "gte" -> value.compareTo(threshold) >= 0;
            case "lt" -> value.compareTo(threshold) < 0;
            case "lte" -> value.compareTo(threshold) <= 0;
            case "eq" -> value.compareTo(threshold) == 0;
            case "ne" -> value.compareTo(threshold) != 0;
            case "between" -> thresholdMax != null
                    && value.compareTo(threshold) >= 0
                    && value.compareTo(thresholdMax) <= 0;
            default -> false;
        };
    }

    private BigDecimal parseThreshold(String thresholdStr) {
        if (thresholdStr == null || thresholdStr.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(thresholdStr.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public List<HealthAlert> getUserAlerts(Long userId, Integer status, Integer limit) {
        LambdaQueryWrapper<HealthAlert> wrapper = new LambdaQueryWrapper<HealthAlert>()
                .eq(HealthAlert::getUserId, userId)
                .eq(HealthAlert::getDeleted, CommonConstants.NOT_DELETED);

        if (status != null) {
            wrapper.eq(HealthAlert::getStatus, status);
        }

        wrapper.orderByDesc(HealthAlert::getCreateTime);

        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }

        return healthAlertMapper.selectList(wrapper);
    }

    @Transactional
    public boolean updateAlertStatus(Long alertId, Long userId, Integer status, String remark) {
        HealthAlert alert = healthAlertMapper.selectById(alertId);
        if (alert == null || !alert.getUserId().equals(userId)) {
            return false;
        }

        alert.setStatus(status);
        if (remark != null) {
            alert.setProcessRemark(remark);
        }
        alert.setProcessTime(LocalDateTime.now());
        alert.setUpdateTime(LocalDateTime.now());

        return healthAlertMapper.updateById(alert) > 0;
    }
}

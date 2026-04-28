package com.health.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "健康趋势统计VO")
public class HealthTrendVO implements Serializable {

    @Schema(description = "日期列表")
    private List<String> dates;

    @Schema(description = "收缩压数据")
    private List<Integer> systolicPressures;

    @Schema(description = "舒张压数据")
    private List<Integer> diastolicPressures;

    @Schema(description = "心率数据")
    private List<Integer> heartRates;

    @Schema(description = "血糖数据")
    private List<Double> bloodGlucoses;

    @Schema(description = "体重数据")
    private List<Double> weights;
}

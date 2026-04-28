package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("vital_signs")
@Schema(description = "体征数据实体")
public class VitalSigns implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "记录时间")
    private LocalDateTime recordTime;

    @Schema(description = "收缩压(mmHg)")
    private Integer systolicPressure;

    @Schema(description = "舒张压(mmHg)")
    private Integer diastolicPressure;

    @Schema(description = "心率(次/分)")
    private Integer heartRate;

    @Schema(description = "体温(°C)")
    private Double temperature;

    @Schema(description = "血氧饱和度(%)")
    private Integer oxygenSaturation;

    @Schema(description = "血糖值(mmol/L)")
    private Double bloodGlucose;

    @Schema(description = "体重(kg)")
    private Double weight;

    @Schema(description = "备注")
    private String remarks;

    @TableLogic
    @Schema(description = "是否删除：0-否，1-是")
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

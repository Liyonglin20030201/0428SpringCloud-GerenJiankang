package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("medication")
@Schema(description = "用药记录实体")
public class Medication implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "药品名称")
    private String drugName;

    @Schema(description = "药品规格")
    private String specification;

    @Schema(description = "服用剂量")
    private String dosage;

    @Schema(description = "服用频率：1-每日一次，2-每日两次，3-每日三次，4-隔日一次，5-每周一次")
    private Integer frequency;

    @Schema(description = "服用时间(多个用逗号分隔)")
    private String takeTimes;

    @Schema(description = "开始日期")
    private LocalDateTime startDate;

    @Schema(description = "结束日期")
    private LocalDateTime endDate;

    @Schema(description = "服用说明")
    private String instructions;

    @Schema(description = "是否启用提醒：0-否，1-是")
    private Integer enableReminder;

    @Schema(description = "状态：0-停用，1-使用中")
    private Integer status;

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

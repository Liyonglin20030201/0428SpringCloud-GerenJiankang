package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("medication_reminder")
@Schema(description = "用药提醒实体")
public class MedicationReminder implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "提醒ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用药记录ID")
    private Long medicationId;

    @Schema(description = "提醒时间")
    private LocalDateTime reminderTime;

    @Schema(description = "药品名称")
    private String drugName;

    @Schema(description = "服用剂量")
    private String dosage;

    @Schema(description = "提醒状态：0-待提醒，1-已提醒，2-已确认，3-已忽略")
    private Integer status;

    @Schema(description = "确认时间")
    private LocalDateTime confirmTime;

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

package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("health_archive")
@Schema(description = "健康档案实体")
public class HealthArchive implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "档案ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "血型")
    private String bloodType;

    @Schema(description = "身高(cm)")
    private Double height;

    @Schema(description = "体重(kg)")
    private Double weight;

    @Schema(description = "过敏史")
    private String allergyHistory;

    @Schema(description = "既往病史")
    private String medicalHistory;

    @Schema(description = "家族病史")
    private String familyHistory;

    @Schema(description = "生活习惯")
    private String lifestyle;

    @Schema(description = "健康目标")
    private String healthGoals;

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

package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("doctor")
@Schema(description = "医生实体")
public class Doctor implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "医生ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "医生姓名")
    private String name;

    @Schema(description = "性别：1-男，2-女")
    private Integer gender;

    @Schema(description = "职称")
    private String title;

    @Schema(description = "科室")
    private String department;

    @Schema(description = "医院")
    private String hospital;

    @Schema(description = "执业证书编号")
    private String licenseNumber;

    @Schema(description = "专长领域")
    private String specialty;

    @Schema(description = "简介")
    private String introduction;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "评分(1-5星)")
    private Double rating;

    @Schema(description = "接诊次数")
    private Integer consultationCount;

    @Schema(description = "状态：0-离线，1-在线，2-忙碌")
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

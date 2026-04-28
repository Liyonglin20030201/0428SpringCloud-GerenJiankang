package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("consultation")
@Schema(description = "咨询会话实体")
public class Consultation implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "咨询ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "医生ID")
    private Long doctorId;

    @Schema(description = "咨询标题")
    private String title;

    @Schema(description = "咨询类型：1-健康咨询，2-用药咨询，3-报告解读，4-随访咨询")
    private Integer consultationType;

    @Schema(description = "问题描述")
    private String question;

    @Schema(description = "状态：0-待接诊，1-咨询中，2-已完成，3-已取消")
    private Integer status;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "医生回复")
    private String doctorReply;

    @Schema(description = "评分(1-5星)")
    private Integer rating;

    @Schema(description = "评价内容")
    private String review;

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

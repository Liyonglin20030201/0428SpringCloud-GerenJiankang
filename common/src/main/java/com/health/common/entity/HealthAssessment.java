package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("health_assessment")
@Schema(description = "健康评估实体")
public class HealthAssessment implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "评估ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "评估日期")
    private LocalDateTime assessmentDate;

    @Schema(description = "评估类型：1-日常评估，2-月度评估，3-年度评估，4-专项评估")
    private Integer assessmentType;

    @Schema(description = "整体健康评分(0-100)")
    private Integer overallScore;

    @Schema(description = "血压状态：1-正常，2-偏高，3-偏低")
    private Integer bloodPressureStatus;

    @Schema(description = "血糖状态：1-正常，2-偏高，3-偏低")
    private Integer bloodGlucoseStatus;

    @Schema(description = "体重状态：1-正常，2-偏胖，3-偏瘦")
    private Integer weightStatus;

    @Schema(description = "运动状态：1-达标，2-不足")
    private Integer exerciseStatus;

    @Schema(description = "饮食状态：1-合理，2-不合理")
    private Integer dietStatus;

    @Schema(description = "睡眠状态：1-良好，2-一般，3-较差")
    private Integer sleepStatus;

    @Schema(description = "主要健康问题")
    private String mainIssues;

    @Schema(description = "健康建议")
    private String suggestions;

    @Schema(description = "风险等级：1-低风险，2-中风险，3-高风险")
    private Integer riskLevel;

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

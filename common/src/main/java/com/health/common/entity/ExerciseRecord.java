package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("exercise_record")
@Schema(description = "运动记录实体")
public class ExerciseRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "记录日期")
    private LocalDateTime recordDate;

    @Schema(description = "运动类型")
    private String exerciseType;

    @Schema(description = "运动时长(分钟)")
    private Integer duration;

    @Schema(description = "消耗热量(kcal)")
    private BigDecimal caloriesBurned;

    @Schema(description = "运动强度：1-低，2-中，3-高")
    private Integer intensity;

    @Schema(description = "平均心率(次/分)")
    private Integer avgHeartRate;

    @Schema(description = "最高心率(次/分)")
    private Integer maxHeartRate;

    @Schema(description = "距离(公里)")
    private BigDecimal distance;

    @Schema(description = "步数")
    private Integer steps;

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

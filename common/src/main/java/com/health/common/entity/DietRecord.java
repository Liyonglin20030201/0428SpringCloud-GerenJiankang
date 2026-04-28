package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("diet_record")
@Schema(description = "饮食记录实体")
public class DietRecord implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "记录日期")
    private LocalDateTime recordDate;

    @Schema(description = "餐次类型：1-早餐，2-午餐，3-晚餐，4-加餐")
    private Integer mealType;

    @Schema(description = "食物名称")
    private String foodName;

    @Schema(description = "食物分量(g)")
    private Integer quantity;

    @Schema(description = "热量(kcal)")
    private BigDecimal calories;

    @Schema(description = "蛋白质(g)")
    private BigDecimal protein;

    @Schema(description = "脂肪(g)")
    private BigDecimal fat;

    @Schema(description = "碳水化合物(g)")
    private BigDecimal carbohydrates;

    @Schema(description = "膳食纤维(g)")
    private BigDecimal dietaryFiber;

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

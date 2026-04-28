package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("alert_rule")
@Schema(description = "预警规则实体")
public class AlertRule implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "规则ID")
    private Long id;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "规则编码")
    private String ruleCode;

    @Schema(description = "预警类型：1-血压异常，2-血糖异常，3-心率异常，4-体温异常，5-血氧异常，6-体重异常")
    private Integer alertType;

    @Schema(description = "数据字段")
    private String dataField;

    @Schema(description = "比较运算符：gt, lt, gte, lte, eq, ne, between")
    private String operator;

    @Schema(description = "阈值")
    private String thresholdValue;

    @Schema(description = "最大阈值")
    private String thresholdMax;

    @Schema(description = "预警级别：1-轻度，2-中度，3-重度")
    private Integer alertLevel;

    @Schema(description = "预警标题模板")
    private String alertTitle;

    @Schema(description = "预警内容模板")
    private String alertContent;

    @Schema(description = "参考范围")
    private String referenceRange;

    @Schema(description = "是否启用：0-禁用，1-启用")
    private Integer enabled;

    @Schema(description = "排序顺序")
    private Integer sortOrder;

    @TableLogic
    @Schema(description = "是否删除")
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

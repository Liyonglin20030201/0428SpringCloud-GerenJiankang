package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("health_alert")
@Schema(description = "健康预警实体")
public class HealthAlert implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "预警ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "预警类型：1-血压异常，2-血糖异常，3-心率异常，4-体温异常，5-用药提醒，6-运动不足")
    private Integer alertType;

    @Schema(description = "预警级别：1-轻度，2-中度，3-重度")
    private Integer alertLevel;

    @Schema(description = "预警标题")
    private String title;

    @Schema(description = "预警内容")
    private String content;

    @Schema(description = "关联数据ID")
    private Long relatedId;

    @Schema(description = "关联数据类型")
    private String relatedType;

    @Schema(description = "预警值")
    private String alertValue;

    @Schema(description = "参考范围")
    private String referenceRange;

    @Schema(description = "状态：0-未读，1-已读，2-已处理，3-已忽略")
    private Integer status;

    @Schema(description = "处理时间")
    private LocalDateTime processTime;

    @Schema(description = "处理备注")
    private String processRemark;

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

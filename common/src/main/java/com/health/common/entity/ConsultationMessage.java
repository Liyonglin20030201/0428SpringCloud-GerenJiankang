package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("consultation_message")
@Schema(description = "咨询消息实体")
public class ConsultationMessage implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "咨询会话ID")
    private Long consultationId;

    @Schema(description = "发送者ID")
    private Long senderId;

    @Schema(description = "发送者类型：1-用户，2-医生")
    private Integer senderType;

    @Schema(description = "消息类型：1-文本，2-图片，3-文件，4-系统消息")
    private Integer messageType;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "附件URL")
    private String attachmentUrl;

    @Schema(description = "附件名称")
    private String attachmentName;

    @Schema(description = "是否已读：0-未读，1-已读")
    private Integer isRead;

    @Schema(description = "读取时间")
    private LocalDateTime readTime;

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

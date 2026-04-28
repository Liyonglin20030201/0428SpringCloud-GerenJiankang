package com.health.common.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("medical_report")
@Schema(description = "体检报告实体")
public class MedicalReport implements Serializable {

    @TableId(type = IdType.AUTO)
    @Schema(description = "报告ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "报告标题")
    private String title;

    @Schema(description = "体检机构")
    private String institution;

    @Schema(description = "体检日期")
    private LocalDateTime examinationDate;

    @Schema(description = "报告类型：1-常规体检，2-专项检查，3-复查报告")
    private Integer reportType;

    @Schema(description = "原始文件存储路径")
    private String filePath;

    @Schema(description = "文件名称")
    private String fileName;

    @Schema(description = "文件大小(字节)")
    private Long fileSize;

    @Schema(description = "OCR识别后的文本内容")
    private String ocrText;

    @Schema(description = "结构化数据(JSON格式)")
    private String structuredData;

    @Schema(description = "整体结论")
    private String conclusion;

    @Schema(description = "医生建议")
    private String doctorAdvice;

    @Schema(description = "状态：0-待处理，1-已识别，2-已归档")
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

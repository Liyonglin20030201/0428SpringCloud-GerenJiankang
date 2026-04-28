package com.health.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "分享链接VO")
public class ShareLinkVO implements Serializable {

    @Schema(description = "短码")
    private String shortCode;

    @Schema(description = "分享链接")
    private String shareUrl;

    @Schema(description = "二维码Base64")
    private String qrCodeBase64;

    @Schema(description = "过期时间(分钟)")
    private Integer expireMinutes;
}

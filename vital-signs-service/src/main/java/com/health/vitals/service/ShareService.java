package com.health.vitals.service;

import com.alibaba.fastjson2.JSON;
import com.health.common.entity.VitalSigns;
import com.health.common.util.QRCodeUtil;
import com.health.common.util.ShortCodeUtil;
import com.health.common.vo.ShareLinkVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShareService {

    private final RedissonClient redissonClient;
    private final VitalSignsService vitalSignsService;

    @Value("${share.base-url:http://localhost:3000/share}")
    private String baseUrl;

    private static final String SHARE_KEY_PREFIX = "health:share:";
    private static final int DEFAULT_EXPIRE_MINUTES = 1440;

    public ShareLinkVO generateShareLink(Long userId, Long recordId, Integer expireMinutes) {
        if (expireMinutes == null || expireMinutes <= 0) {
            expireMinutes = DEFAULT_EXPIRE_MINUTES;
        }

        VitalSigns vitalSigns = null;
        if (recordId != null) {
            vitalSigns = vitalSignsService.getById(recordId);
            if (vitalSigns == null || !vitalSigns.getUserId().equals(userId)) {
                throw new RuntimeException("体征数据不存在或无权限");
            }
        }

        String shortCode = ShortCodeUtil.generateShortCode();
        String shareKey = SHARE_KEY_PREFIX + shortCode;

        Map<String, Object> shareData = new HashMap<>();
        shareData.put("userId", userId);
        shareData.put("recordId", recordId);
        shareData.put("createTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        shareData.put("expireMinutes", expireMinutes);

        if (vitalSigns != null) {
            shareData.put("vitalSigns", vitalSigns);
        }

        RBucket<String> bucket = redissonClient.getBucket(shareKey);
        bucket.set(JSON.toJSONString(shareData), expireMinutes, TimeUnit.MINUTES);

        String shareUrl = baseUrl + "?code=" + shortCode;
        String qrCodeBase64 = QRCodeUtil.generateQRCodeBase64(shareUrl);

        ShareLinkVO vo = new ShareLinkVO();
        vo.setShortCode(shortCode);
        vo.setShareUrl(shareUrl);
        vo.setQrCodeBase64(qrCodeBase64);
        vo.setExpireMinutes(expireMinutes);

        log.info("生成分享链接成功, shortCode: {}, expireMinutes: {}", shortCode, expireMinutes);
        return vo;
    }

    public ShareLinkVO generateShareLinkForList(Long userId, List<Long> recordIds, Integer expireMinutes) {
        if (expireMinutes == null || expireMinutes <= 0) {
            expireMinutes = DEFAULT_EXPIRE_MINUTES;
        }

        String shortCode = ShortCodeUtil.generateShortCode();
        String shareKey = SHARE_KEY_PREFIX + shortCode;

        Map<String, Object> shareData = new HashMap<>();
        shareData.put("userId", userId);
        shareData.put("recordIds", recordIds);
        shareData.put("shareType", "list");
        shareData.put("createTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        shareData.put("expireMinutes", expireMinutes);

        RBucket<String> bucket = redissonClient.getBucket(shareKey);
        bucket.set(JSON.toJSONString(shareData), expireMinutes, TimeUnit.MINUTES);

        String shareUrl = baseUrl + "?code=" + shortCode;
        String qrCodeBase64 = QRCodeUtil.generateQRCodeBase64(shareUrl);

        ShareLinkVO vo = new ShareLinkVO();
        vo.setShortCode(shortCode);
        vo.setShareUrl(shareUrl);
        vo.setQrCodeBase64(qrCodeBase64);
        vo.setExpireMinutes(expireMinutes);

        log.info("生成列表分享链接成功, shortCode: {}, expireMinutes: {}", shortCode, expireMinutes);
        return vo;
    }

    public Map<String, Object> getShareData(String shortCode) {
        String shareKey = SHARE_KEY_PREFIX + shortCode;
        RBucket<String> bucket = redissonClient.getBucket(shareKey);
        
        if (!bucket.isExists()) {
            throw new RuntimeException("分享链接已过期或不存在");
        }

        String json = bucket.get();
        Map<String, Object> shareData = JSON.parseObject(json);
        
        log.info("获取分享数据成功, shortCode: {}", shortCode);
        return shareData;
    }

    public boolean cancelShare(Long userId, String shortCode) {
        String shareKey = SHARE_KEY_PREFIX + shortCode;
        RBucket<String> bucket = redissonClient.getBucket(shareKey);
        
        if (!bucket.isExists()) {
            return true;
        }

        String json = bucket.get();
        Map<String, Object> shareData = JSON.parseObject(json);
        Long shareUserId = Long.valueOf(String.valueOf(shareData.get("userId")));
        
        if (!userId.equals(shareUserId)) {
            throw new RuntimeException("无权限取消该分享");
        }

        boolean result = bucket.delete();
        log.info("取消分享成功, shortCode: {}", shortCode);
        return result;
    }
}

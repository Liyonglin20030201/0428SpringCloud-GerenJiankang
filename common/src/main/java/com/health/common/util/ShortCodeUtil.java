package com.health.common.util;

import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
public class ShortCodeUtil {

    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 8;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyMMddHHmmss");

    public static String generateShortCode() {
        return generateShortCode(CODE_LENGTH);
    }

    public static String generateShortCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        Random random = ThreadLocalRandom.current();
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    public static String generateShortCodeWithTimestamp() {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        String random = generateShortCode(4);
        return timestamp + random;
    }

    public static String generateShareKey(Long userId, String type) {
        String timestamp = DateUtil.format(LocalDateTime.now(), "yyMMdd");
        String random = generateShortCode(6);
        return type + "_" + userId + "_" + timestamp + "_" + random;
    }
}

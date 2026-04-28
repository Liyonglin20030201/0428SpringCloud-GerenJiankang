package com.health.common.constant;

public class CommonConstants {

    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_DOCTOR = "DOCTOR";
    public static final String ROLE_USER = "USER";

    public static final Integer STATUS_ENABLED = 1;
    public static final Integer STATUS_DISABLED = 0;

    public static final Integer NOT_DELETED = 0;
    public static final Integer DELETED = 1;

    public static final Integer ALERT_STATUS_UNREAD = 0;
    public static final Integer ALERT_STATUS_READ = 1;
    public static final Integer ALERT_STATUS_PROCESSED = 2;
    public static final Integer ALERT_STATUS_IGNORED = 3;

    public static final Integer REMINDER_STATUS_PENDING = 0;
    public static final Integer REMINDER_STATUS_REMINDED = 1;
    public static final Integer REMINDER_STATUS_CONFIRMED = 2;
    public static final Integer REMINDER_STATUS_IGNORED = 3;

    public static final String WEBSOCKET_USER_PREFIX = "/user/";
    public static final String WEBSOCKET_TOPIC_PREFIX = "/topic/";
    public static final String WEBSOCKET_QUEUE_PREFIX = "/queue/";
}

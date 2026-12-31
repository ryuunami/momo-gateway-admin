package com.github.ryuunami.momo.gateway.utils;

/**
 * Redis缓存时间枚举类
 *
 * @author ryuunami
 * @see
 */

public enum RedisCacheTimeUtils {

    DATA_CACHE_HOUR(4 , "4小时"),
    TOKEN_CACHE_HOUR(12, "12小时"),
    MESSAGES_CACHE_HOUR(1, "1小时");


    private final int hour;
    private final String desc;

    RedisCacheTimeUtils(int hour, String desc) {
        this.hour = hour;
        this.desc = desc;
    }

    public static RedisCacheTimeUtils fromPrefix(int hour) {
        for (RedisCacheTimeUtils key : RedisCacheTimeUtils.values()) {
            if (key.hour == hour) {
                return key;
            }
        }
        throw new IllegalArgumentException("未找到枚举值: " + hour);
    }

    public int hour() {
        return this.hour;
    }

    public String desc() {
        return this.desc;
    }

    public int val() {
        return this.hour;
    }

    @Override
    public String toString() {
        return String.valueOf(this.hour);
    }
}

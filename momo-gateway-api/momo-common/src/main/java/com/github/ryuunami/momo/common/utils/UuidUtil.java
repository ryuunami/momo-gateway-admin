package com.github.ryuunami.momo.common.utils;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * UUID工具类
 * 提供基于 RFC 9562 标准的 UUID v7 生成逻辑（基于毫秒时间戳单调递增，非常适合数据库主键）
 */
public class UuidUtil {

    private UuidUtil() {
    }

    /**
     * 生成 32 位无连字符的 UUID v7（小写）
     * 前 48 位为毫秒级时间戳，按时间单调递增，可大幅减少 B+Tree 聚簇索引页分裂
     *
     * @return 32 位小写 UUID v7 字符串
     */
    public static String get32UUID() {
        return generateUuidV7().toString().replace("-", "");
    }

    /**
     * 生成 32 位无连字符的 UUID v7（大写）
     *
     * @return 32 位大写 UUID v7 字符串
     */
    public static String get32UpperUUID() {
        return get32UUID().toUpperCase();
    }

    /**
     * 生成标准的 UUID v7 对象 (RFC 9562)
     *
     * @return UUID v7 对象
     */
    public static UUID generateUuidV7() {
        long timestamp = System.currentTimeMillis();
        ThreadLocalRandom random = ThreadLocalRandom.current();

        // 高 64 位：48 位时间戳 + 4 位版本号(7) + 12 位随机数
        long mostSigBits = (timestamp << 16) | 0x7000L | (random.nextLong() & 0x0FFFL);

        // 低 64 位：2 位变体标识(10) + 62 位随机数
        long leastSigBits = 0x8000000000000000L | (random.nextLong() & 0x3FFFFFFFFFFFFFFFL);

        return new UUID(mostSigBits, leastSigBits);
    }
}



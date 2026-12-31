package com.github.ryuunami.momo.spark.util;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * 配置文件与环境变量解析工具类
 *
 * <p>优先级：
 * <ol>
 *   <li>大写下划线格式环境变量（如 SP_JDBC_URL）</li>
 *   <li>原始键名环境变量（如 sp.jdbc.url）</li>
 *   <li>config.properties 配置文件</li>
 * </ol>
 */
public final class MyPropsUtils {

    private static final ResourceBundle BUNDLE = loadBundle();

    private MyPropsUtils() {
    }

    /**
     * 获取配置值
     *
     * @param propsKey 配置键名（如 "sp.jdbc.url"）
     * @return 配置值，未获取到时返回空字符串 ""
     */
    public static String get(String propsKey) {
        if (propsKey == null || propsKey.isEmpty()) {
            return "";
        }
        return getEnv(toEnvName(propsKey))
                .or(() -> getEnv(propsKey))
                .or(() -> getFromBundle(propsKey))
                .orElse("");
    }

    /**
     * 将属性键转换为标准大写下划线环境变量名
     * 例如: "sp.jdbc.url" -> "SP_JDBC_URL"
     */
    private static String toEnvName(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }

    /**
     * 获取系统环境变量（过滤 null 与空字符串）
     */
    private static Optional<String> getEnv(String name) {
        return Optional.ofNullable(System.getenv(name))
                .filter(v -> !v.isEmpty());
    }

    /**
     * 从 config.properties 读取配置项
     */
    private static Optional<String> getFromBundle(String key) {
        if (BUNDLE == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(BUNDLE.getString(key))
                    .filter(v -> !v.isEmpty());
        } catch (MissingResourceException e) {
            return Optional.empty();
        }
    }

    private static ResourceBundle loadBundle() {
        try {
            return ResourceBundle.getBundle("config");
        } catch (MissingResourceException e) {
            return null;
        }
    }
}

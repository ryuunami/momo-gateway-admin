package com.github.ryuunami.momo.gateway.utils;

/**
 * 定义Redis存储Key格式
 */
public enum RedisKeyUtils {

    TOKENS("GW:TOKEN:", "权限转换过滤器用于存储令牌，后面+服务ID，值为token"),
    REL_CONVERT("GW:CONVERT:", "过滤器ID转换用,后面+转换类型(如PS):原ID，值为目标值"),
    REL_CONVERT_LOCK("GW:CONLOCK:", "转换用更新锁"),
    REL_FILTER("GW:FILTER:", "过滤器过滤消息体,后面+转换类型(如01):orgId，值为对应SET结构"),
    REL_FILTERLOCK("GW:FILLOCK:", "过滤用更新锁"),

    MESSAGES("GW:MESSAGE:", "消息存储，后面+groupId"),

    JWT_SINGLE_LIMTT("GW:JWT:SINGLE:", "JWT单点登录限制，后面+CLIENT_ID:USERID"),
    JWT_LIMIT_USER("GW:JWT:USER:", "用户令牌限制，后面+CLIENT_ID:USERID"),
    JWT_LIMIT_ALL("GW:JWT:ALL:", "客户端令牌限制，后面+CLIENT_ID"),
    JWT_AUTH("GW:AUTH:", "资源-权限对应，用于权限认证，后面+:GET:/sys/api/vi/user/info/**");


    private final String prefix;
    private final String desc;

    RedisKeyUtils(String prefix, String desc) {
        this.prefix = prefix;
        this.desc = desc;
    }

    public static RedisKeyUtils fromPrefix(String prefix) {
        for (RedisKeyUtils key : RedisKeyUtils.values()) {
            if (key.prefix.equalsIgnoreCase(prefix)) {
                return key;
            }
        }
        throw new IllegalArgumentException("未找到枚举值: " + prefix);
    }

    public String prefix() {
        return this.prefix;
    }

    public String desc() {
        return this.desc;
    }

    public String val() {
        return this.prefix;
    }

    @Override
    public String toString() {
        return this.prefix;
    }

    public boolean eq(String str) {
        return this.prefix.equals(str);
    }

}

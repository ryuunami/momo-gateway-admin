package com.github.ryuunami.momo.gateway.utils;

/**
 * 定义Redis存储Key格式
 */
public enum RedisKeyUtils {

    TOKENS("EX:TOKEN:", "权限转换过滤器用于存储令牌，后面+业务ID:USERID(业务级别不加)，值为token"),
    REL_REQ("EX:REQ:", "过滤器请求用于存储关联信息,后面+转换类型(如PS):业务ID:原值，值为目标值"),
    REL_RES("EX:RES:", "过滤器响应用于存储关联信息,后面+转换类型(如PS):业务ID:原值，值为目标值"),
    REL_FILTER("EX:FILTER:", "过滤器过滤消息体,后面+转换类型(如01):ORGANID:，值为对应SET结构"),
    ROUTE("EX:ROUTE:", "子路由重写用，后面+业务ID:企业ID（token中取得的organId），值为对应子路由区划"),
    REL_REQ_PS(REL_REQ.val() + "PS:", "过滤器请求用于存储关联信息,后面+转换类型(PS):业务ID:原值，值为目标值"),
    REL_RES_PS(REL_RES.val() + "PS:", "过滤器响应用于存储关联信息,后面+转换类型(PS):业务ID:原值，值为目标值"),
    REL_REQ_REGION(REL_REQ.val() + "REGION:", "过滤器请求用于存储关联信息,后面+转换类型(REGION):业务ID:原值，值为目标值"),
    REL_RES_REGION(REL_RES.val() + "REGION:", "过滤器响应用于存储关联信息,后面+转换类型(REGION):业务ID:原值，值为目标值"),

    MESSAGES("EX:MESSAGE:", "消息存储，后面+groupId"),

    JWT_SINGLE_LIMTT("EX:JWT:SINGLE:", "JWT单点登录限制，后面+CLIENT_ID:USERID"),
    JWT_LIMIT_USER("EX:JWT:USER:", "用户令牌限制，后面+CLIENT_ID:USERID"),
    JWT_LIMIT_ALL("EX:JWT:ALL:", "客户端令牌限制，后面+CLIENT_ID"),
    JWT_AUTH("EX:AUTH:", "资源-权限对应，用于权限认证，后面+:GET:/sys/api/vi/user/info/**");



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

package com.github.ryuunami.momo.gateway.utils;

/**
 * 代码表类型
 *
 * @author ryuunami
 */
public enum RouteAttribute {

    RTN_LENGTH("GW_RTN_LENGTH", "响应长度"),
    RTN_BODY("GW_RTN_BODY", "响应体"),
    START_TIME("GW_START_TIME", "请求开始时间"),
    BODY_JSON("GW_BODY_JSON", "请求体JSON"),
    TOKEN_USER("GW_TOKEN_USER", "用户使用token"),
    TOKEN_CREATE("GW_TOKEN_CREATE", "系统生成token"),
    SERVER_ORIGIN("GW_SERVER_ORIGIN", "原服务器地址"),
    HEADER_MODIFY("GW_HEADER_MODIFY", "请求头修改"),
    PATH_MODIFY("GW_PATH_MODIFY", "请求路径修改"),
    PARAM_MODIFY("GW_PARAM_MODIFY", "请求参数修改"),
    BODY_MODIFY("GW_BODY_MODIFY", "请求体修改"),

    ;
    private final String attributeCode;

    private final String attributeName;

    RouteAttribute(String attributeCode, String attributeName) {
        this.attributeCode = attributeCode;
        this.attributeName = attributeName;
    }

    public String codeName() {
        return this.attributeName;
    }

    public String val() {
        return this.attributeCode;
    }

    @Override
    public String toString() {
        return this.attributeCode;
    }

    public boolean eq(String str) {
        return this.attributeCode.equals(str);
    }

    public static RouteAttribute fromValue(String value) {
        for (RouteAttribute enumValue : RouteAttribute.values()) {
            if (enumValue.val().equals(value)) {
                return enumValue;
            }
        }
        throw new IllegalArgumentException("Invalid value: " + value);
    }
}

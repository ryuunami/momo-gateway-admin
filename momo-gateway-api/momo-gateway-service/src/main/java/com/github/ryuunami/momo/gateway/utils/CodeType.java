package com.github.ryuunami.momo.gateway.utils;

/**
 * 代码表类型
 *
 * @author ryuunami
 */
public enum CodeType {

    FILTER_TYPE("filterType", "过滤类型码表"),
    CONVERT_TYPE("ConvertType", "转换类型码表"),
    PROCESS_METHOD("ProcessMethod", "无关联处理方式代码表");


    private final String codeType;

    private final String codeName;

    CodeType(String codeType, String codeName) {
        this.codeType = codeType;
        this.codeName = codeName;
    }

    public String codeName() {
        return this.codeName;
    }

    public String val() {
        return this.codeType;
    }

    @Override
    public String toString() {
        return this.codeType;
    }

    public boolean eq(String str) {
        return this.codeType.equals(str);
    }

    public static CodeType fromValue(String value) {
        for (CodeType enumValue : CodeType.values()) {
            if (enumValue.val().equals(value)) {
                return enumValue;
            }
        }
        throw new IllegalArgumentException("Invalid value: " + value);
    }
}

package com.github.ryuunami.momo.model.utils;

public enum AuthCode {

    RESOURCE_TYPE_MENU("MENU", "资源类型：菜单"),
    RESOURCE_TYPE_BUTTON("BUTTON", "资源类型：按钮"),
    RESOURCE_TYPE_URL("URL", "资源类型：地址UEL");


    private final String code;
    private final String describe;

    AuthCode(String code, String describe) {
        this.code = code;
        this.describe = describe;
    }

    public String val() {
        return this.code;
    }

    public String describe() {
        return this.describe;
    }

    @Override
    public String toString() {
        return this.code;
    }

    public boolean eq(String str) {
        return this.code.equals(str);
    }

    public static AuthCode fromValue(String value) {
        for (AuthCode enumValue : AuthCode.values()) {
            if (enumValue.val().equals(value)) {
                return enumValue;
            }
        }
        throw new IllegalArgumentException("Invalid value: " + value);
    }

}

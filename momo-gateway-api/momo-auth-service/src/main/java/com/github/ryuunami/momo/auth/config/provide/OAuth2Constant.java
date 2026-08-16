package com.github.ryuunami.momo.auth.config.provide;

import org.springframework.security.oauth2.core.AuthorizationGrantType;

/**
 * 模式常量类
 *
 * @author ryuunami
 */
public class OAuth2Constant {
    /**
     * 密码模式（自定义）
     */
    public static final AuthorizationGrantType PASSWORD = new AuthorizationGrantType("password");

    /**
     * base64模式
     */
    public static final AuthorizationGrantType BASE = new AuthorizationGrantType("base");

    /**
     * 手机号密码模式（自定义）
     */
    public static final AuthorizationGrantType MOBILE = new AuthorizationGrantType("mobile");

    /**
     * 邮箱密码模式（自定义）
     */
    public static final AuthorizationGrantType EMAIL = new AuthorizationGrantType("email");

    /**
     * rsa模式（自定义）
     */
    public static final AuthorizationGrantType RSA_CODE = new AuthorizationGrantType("rsa_code");


    /**
     * 构造方法私有化
     */
    private OAuth2Constant(){

    }
}

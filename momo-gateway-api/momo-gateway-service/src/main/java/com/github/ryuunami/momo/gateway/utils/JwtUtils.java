package com.github.ryuunami.momo.gateway.utils;

import com.github.ryuunami.momo.common.utils.LocalDateTimeUtil;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.shaded.gson.internal.LinkedTreeMap;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

/**
 * Jwt工具类
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/11/2 11:12
 */
public class JwtUtils {

    public static boolean verifyToken(String jwtToken) {
        RSAPublicKey publicKey = loadPublicKey();
        JWSVerifier verifier = new RSASSAVerifier(publicKey);
        SignedJWT signedJWT;
        try {
            signedJWT = SignedJWT.parse(jwtToken);
            if (signedJWT.verify(verifier)) {
                JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
                Date expirationTime = claimsSet.getExpirationTime();
                if (expirationTime == null) {
                    return true;
                }
                LocalDateTime expTime = LocalDateTimeUtil.parseLdt(expirationTime);
                // 还有1小时以上过期，屏蔽服务器时间不同步导致的误差
                return expTime.isAfter(LocalDateTime.now().plusHours(1));
            } else {
                return false;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static JwtCreateInfo convertJwt(String jwtToken) {
        RSAPublicKey publicKey = loadPublicKey();
        try {
            // 使用公钥创建JWS验证器
            JWSVerifier verifier = new RSASSAVerifier(publicKey);
            SignedJWT signedJWT = SignedJWT.parse(jwtToken);
            // 验证签名
            if (signedJWT.verify(verifier)) {
                // 验证成功，获取JWT声明
                JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();
                return JwtCreateInfo.builder()
                        .userId(claimsSet.getStringClaim("id"))
                        .loginId(claimsSet.getStringClaim("loginId"))
                        .userName(claimsSet.getStringClaim("realName"))
                        .roles(claimsSet.getStringClaim("authorities"))
                        .clientId(claimsSet.getStringClaim("client_id"))
                        .orgId(claimsSet.getStringClaim("orgId"))
                        .orgName(claimsSet.getStringClaim("orgName"))
                        .orgCode(claimsSet.getStringClaim("orgCode"))
                        .scope(claimsSet.getClaim("scope") == null ? null :
                                String.join(",", claimsSet.getStringListClaim("scope")))
                        .build();
            } else {
                return new JwtCreateInfo();
            }
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

    public static RSAPublicKey loadPublicKey() {
        StringBuilder publicKeyBuilder = new StringBuilder();
        ClassPathResource resource = new ClassPathResource("public.txt");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // 处理每一行的数据
                if (!line.startsWith("-----")) {
                    publicKeyBuilder.append(line);
                }
            }
            byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyBuilder.toString());
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return (RSAPublicKey) keyFactory.generatePublic(keySpec);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static RSAKey loadRSAKey() {
        ClassPathResource resource = new ClassPathResource("oauth2.jks");
        KeyStore jks;
        try {
            jks = KeyStore.getInstance("jks");
            String pass = "oauth2";
            char[] pem = pass.toCharArray();
            jks.load(resource.getInputStream(), pem);
            return RSAKey.load(jks, "oauth2", pem);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

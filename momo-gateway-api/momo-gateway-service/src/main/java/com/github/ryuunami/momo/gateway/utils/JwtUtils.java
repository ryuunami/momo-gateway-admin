package com.github.ryuunami.momo.gateway.utils;

import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Jwt工具类
 *
 * @author ryuunami
 */
@Slf4j
public class JwtUtils {

    /**
     * 静态常量缓存公钥与私钥，类加载时初始化一次，避免高频请求重复进行磁盘 I/O 与 RSA 密钥解析
     */
    private static final RSAPublicKey PUBLIC_KEY = initPublicKey();
    private static final RSAKey RSA_KEY = initRSAKey();

    /**
     * 校验 Token 签名和有效期（允许 60 秒时钟误差）
     */
    public static boolean verifyToken(String jwtToken) {
        if (StringUtils.isBlank(jwtToken)) {
            return false;
        }
        try {
            SignedJWT signedJWT = SignedJWT.parse(cleanToken(jwtToken));
            JWSVerifier verifier = new RSASSAVerifier(PUBLIC_KEY);
            if (!signedJWT.verify(verifier)) {
                return false;
            }
            Date expirationTime = signedJWT.getJWTClaimsSet().getExpirationTime();
            if (expirationTime == null) {
                return true;
            }
            // 允许 60 秒时钟同步误差，避免提前失效
            return expirationTime.toInstant().isAfter(Instant.now().minusSeconds(60));
        } catch (Exception e) {
            log.warn("Token 验签失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 提取 JWT 信息（仅解析 Claims，无需重复进行高开销的 RSA 验签）
     * 适用于已通过网关安全链路的限流器、全局日志、请求头转换等场景
     */
    public static JwtCreateInfo convertJwt(String jwtToken) {
        if (StringUtils.isBlank(jwtToken)) {
            return new JwtCreateInfo();
        }
        try {
            SignedJWT signedJWT = SignedJWT.parse(cleanToken(jwtToken));
            JWTClaimsSet claimsSet = signedJWT.getJWTClaimsSet();

            // 提取角色权限，防止 NPE，并兼容 authorities 集合与 auth 字符串
            String roles = null;
            List<Object> authorities = claimsSet.getListClaim("authorities");
            if (authorities != null) {
                roles = authorities.stream()
                        .filter(Objects::nonNull)
                        .map(Object::toString)
                        .map(String::trim)
                        .filter(StringUtils::isNotBlank)
                        .collect(Collectors.joining(","));
            } else if (claimsSet.getStringClaim("auth") != null) {
                roles = claimsSet.getStringClaim("auth");
            }

            // 提取 scope，防止 NPE
            String scope = null;
            List<String> scopeList = claimsSet.getStringListClaim("scope");
            if (scopeList != null) {
                scope = String.join(",", scopeList);
            }

            return JwtCreateInfo.builder()
                    .userId(claimsSet.getStringClaim("id"))
                    .loginId(claimsSet.getStringClaim("loginId"))
                    .userName(claimsSet.getStringClaim("realName"))
                    .roles(roles)
                    .clientId(claimsSet.getStringClaim("client_id"))
                    .orgId(claimsSet.getStringClaim("orgId"))
                    .orgName(claimsSet.getStringClaim("orgName"))
                    .orgCode(claimsSet.getStringClaim("orgCode"))
                    .scope(scope)
                    .build();
        } catch (Exception e) {
            log.warn("解析 JWT Claims 失败: {}", e.getMessage());
            return new JwtCreateInfo();
        }
    }

    /**
     * 获取缓存的公钥（供 GatewayConfig 启动初始化使用）
     */
    public static RSAPublicKey loadPublicKey() {
        return PUBLIC_KEY;
    }

    /**
     * 获取缓存的 RSAKey（供 AuthorityServiceImpl 签发 Token 使用）
     */
    public static RSAKey loadRSAKey() {
        return RSA_KEY;
    }

    private static String cleanToken(String token) {
        String trimmed = token.trim();
        if (trimmed.startsWith("Bearer ") || trimmed.startsWith("bearer ")) {
            return trimmed.substring(7).trim();
        }
        return trimmed;
    }

    private static RSAPublicKey initPublicKey() {
        StringBuilder publicKeyBuilder = new StringBuilder();
        ClassPathResource resource = new ClassPathResource("public.txt");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("-----")) {
                    publicKeyBuilder.append(line);
                }
            }
            byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyBuilder.toString());
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return (RSAPublicKey) keyFactory.generatePublic(keySpec);
        } catch (Exception e) {
            log.error("加载 public.txt 公钥失败", e);
            throw new RuntimeException("加载 public.txt 公钥失败", e);
        }
    }

    private static RSAKey initRSAKey() {
        ClassPathResource resource = new ClassPathResource("oauth2.jks");
        try {
            KeyStore jks = KeyStore.getInstance("jks");
            String pass = "ym_pass";
            char[] pem = pass.toCharArray();
            jks.load(resource.getInputStream(), pem);
            return RSAKey.load(jks, "ym_alias", pem);
        } catch (Exception e) {
            log.error("加载 oauth2.jks 私钥失败", e);
            throw new RuntimeException("加载 oauth2.jks 私钥失败", e);
        }
    }
}

package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.common.exception.CommonUnprocessableEntityException;
import com.github.ryuunami.momo.gateway.entity.PermissionTokenEntity;
import com.github.ryuunami.momo.gateway.repository.PermissionTokenRepository;
import com.github.ryuunami.momo.gateway.service.AuthorityService;
import com.github.ryuunami.momo.gateway.utils.JwtCreateInfo;
import com.github.ryuunami.momo.gateway.utils.JwtUtils;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/11/1 16:26
 */
@RequiredArgsConstructor
@Service
public class AuthorityServiceImpl implements AuthorityService {

    private final PermissionTokenRepository permissionTokenRepository;


    @Override
    public Mono<String> getTokenByServiceId(String serviceId) {
        return permissionTokenRepository.findFirstByServiceId(serviceId)
                .flatMap(tk -> {
                    JwtCreateInfo tokenInfo = JwtCreateInfo.builder()
                            .userId(tk.getUserId())
                            .loginId(tk.getLoginId())
                            .userName(tk.getUserName())
                            .orgId(tk.getOrgId())
                            .orgCode(tk.getOrgCode())
                            .orgName(tk.getOrgName())
                            .roles(tk.getRoles())
                            .clientId(tk.getClientId())
                            .scope(tk.getScope())
                            .build();
                    JWTClaimsSet claimsSet = getJwtClaimsSet(tokenInfo);
                    String token = createToken(claimsSet);
                    return Mono.just(token);
                });
    }

    @Override
    public Mono<String> exchangeToken(String serviceId, String originToken) {
        return permissionTokenRepository.findFirstByServiceId(serviceId)
                .flatMap(tk -> {
                    JwtCreateInfo originJwtInfo;
                    if (StringUtils.hasText(originToken)) {
                        originJwtInfo = JwtUtils.convertJwt(originToken);
                    } else if (!checkUserInfoAllExists(tk)) {
                        return Mono.error(new CommonUnprocessableEntityException("权限令牌配置错误，缺少必要参数"));
                    } else {
                        originJwtInfo = new JwtCreateInfo();
                    }
                    JwtCreateInfo tokenInfo = JwtCreateInfo.builder()
                            .userId(StringUtils.hasText(originJwtInfo.getUserId()) ? originJwtInfo.getUserId() : tk.getUserId())// 用户id处理，原token中存在用户ID，则用原token中的
                            .loginId(StringUtils.hasText(tk.getLoginId()) ? tk.getLoginId() : originJwtInfo.getLoginId())
                            .userName(StringUtils.hasText(tk.getUserName()) ? tk.getUserName() : originJwtInfo.getUserName())
                            .orgId(StringUtils.hasText(tk.getOrgId()) ? tk.getOrgId() : originJwtInfo.getOrgId())
                            .orgCode(StringUtils.hasText(tk.getOrgCode()) ? tk.getOrgCode() : originJwtInfo.getOrgCode())
                            .orgName(StringUtils.hasText(tk.getOrgName()) ? tk.getOrgName() : originJwtInfo.getOrgName())
                            .roles(StringUtils.hasText(tk.getRoles()) ? tk.getRoles() : originJwtInfo.getRoles())
                            .clientId(StringUtils.hasText(tk.getClientId()) ? tk.getClientId() : originJwtInfo.getClientId())
                            .scope(StringUtils.hasText(tk.getScope()) ? tk.getScope() : originJwtInfo.getScope())
                            .build();
                    JWTClaimsSet claimsSet = getJwtClaimsSet(tokenInfo);
                    String token = createToken(claimsSet);
                    return Mono.just(token);
                });
    }

    private String createToken(JWTClaimsSet claimsSet) {
        try {
            RSAKey rsaKey = JwtUtils.loadRSAKey();
            // 使用私钥创建JWS签名器
            JWSSigner signer = new RSASSASigner(rsaKey);
            // 创建JWT声明和头部，以及设置有效载荷
            JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                    .type(JOSEObjectType.JWT)
                    .build();

            // 创建JWS对象并进行签名
            JWSObject jwsObject = new JWSObject(header, new Payload(claimsSet.toJSONObject()));
            jwsObject.sign(signer);
            // 生成最终的JWT令牌
            String jwtToken = jwsObject.serialize();

            return jwtToken;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private JWTClaimsSet getJwtClaimsSet(JwtCreateInfo tokenInfo) {
        JWTClaimsSet.Builder chaimBuild = new JWTClaimsSet.Builder()
                .jwtID(UUID.randomUUID().toString())
                .issuer("gateway")
                .expirationTime(new Date(System.currentTimeMillis() + 43_200_000));
        if (StringUtils.hasText(tokenInfo.getOrgId())) {
            chaimBuild.claim("organId", tokenInfo.getOrgId());
        }
        if (StringUtils.hasText(tokenInfo.getOrgName())) {
            chaimBuild.claim("orgName", tokenInfo.getOrgName());
        }
        if (StringUtils.hasText(tokenInfo.getOrgCode())) {
            chaimBuild.claim("orgCode", tokenInfo.getOrgCode());
        }
        if (StringUtils.hasText(tokenInfo.getLoginId())) {
            chaimBuild.claim("loginId", tokenInfo.getLoginId());
            chaimBuild.claim("user_name", tokenInfo.getLoginId());
        }
        if (StringUtils.hasText(tokenInfo.getUserName())) {
            chaimBuild.claim("realName", tokenInfo.getUserName());
        }
        if (StringUtils.hasText(tokenInfo.getRoles())) {
            chaimBuild.claim("roles", tokenInfo.getRoles());
        }
        if (StringUtils.hasText(tokenInfo.getClientId())) {
            chaimBuild.claim("client_id", tokenInfo.getClientId());
        }
        if (StringUtils.hasText(tokenInfo.getUserId())) {
            chaimBuild.claim("id", tokenInfo.getUserId());
        }

        if (StringUtils.hasText(tokenInfo.getScope())) {
            chaimBuild.claim("scope", List.of(tokenInfo.getScope().split(",")));
        }

        return chaimBuild.build();
    }

    private boolean checkUserInfoAllExists(PermissionTokenEntity userInfo) {
        return StringUtils.hasText(userInfo.getUserId())
                && StringUtils.hasText(userInfo.getLoginId())
                && StringUtils.hasText(userInfo.getUserName())
                && StringUtils.hasText(userInfo.getOrgId())
                && StringUtils.hasText(userInfo.getOrgCode())
                && StringUtils.hasText(userInfo.getOrgName())
                && StringUtils.hasText(userInfo.getRoles())
                && StringUtils.hasText(userInfo.getClientId())
                && StringUtils.hasText(userInfo.getScope());
    }
}

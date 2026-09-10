package com.github.ryuunami.momo.gateway.service;

import reactor.core.publisher.Mono;

/**
 * 权限处理服务
 * 用于token信息提取、生成等
 *
 * @author ryuunami
 */
public interface AuthorityService {

    /**
     * 根据BusinessId获取token
     *
     * @param serviceId
     * @return reactor.core.publisher.Mono<java.lang.String>
     */
    Mono<String> getTokenByServiceId(String serviceId);

    /**
     * 根据原token和business取得Token
     *
     * @param serviceId
     * @param originToken
     * @return reactor.core.publisher.Mono<java.lang.String>
     */
    Mono<String> exchangeToken(String serviceId, String originToken);

}

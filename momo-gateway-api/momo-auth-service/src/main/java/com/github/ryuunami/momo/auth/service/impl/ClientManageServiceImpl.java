package com.github.ryuunami.momo.auth.service.impl;

import com.github.ryuunami.momo.auth.service.ClientManageService;
import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.model.entity.ClientManageEntity;
import com.github.ryuunami.momo.model.mapper.ClientManageMapper;
import com.github.ryuunami.momo.model.repository.ClientManageRepository;
import com.github.ryuunami.momo.model.vo.ClientManageVo;
import com.github.ryuunami.momo.model.vo.ClientTidyVo;
import com.github.ryuunami.momo.model.vo.search.ClientManagePageSearch;
import com.github.ryuunami.momo.model.vo.search.ClientManageSearch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * 客户端管理服务
 *
 * @author ryuunami
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClientManageServiceImpl implements ClientManageService {

    private final ClientManageRepository clientManageRepository;
    private final RegisteredClientRepository registeredClientRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public ClientManageVo getClientManageById(String id) {
        ClientManageVo vo = clientManageRepository.findById(id)
                .map(ClientManageMapper.INSTANCE::toVO)
                .orElseThrow(() -> new CommonResourceNotFoundException("客户端信息不存在"));
        populatePublishStatus(vo);
        return vo;
    }

    @Override
    public PagedModel<ClientManageVo> getClientManagePage(ClientManagePageSearch search) {
        PagedModel<ClientManageVo> page = clientManageRepository.queryClientManagePage(search);
        if (page != null && !page.getContent().isEmpty()) {
            populatePublishStatus(page.getContent());
        }
        return page;
    }

    @Override
    public List<ClientManageVo> getClientManages(ClientManageSearch search) {
        List<ClientManageVo> list = clientManageRepository.queryClientManages(search);
        if (list != null) {
            populatePublishStatus(list);
        }
        return list;
    }

    @Override
    public List<ClientTidyVo> getClientForChoose() {
        return clientManageRepository.queryClientForChoose();
    }

    /**
     * 批量查询并设置客户端发布状态 (通过 Repository 批量查询避免 N+1)
     *
     * @param voList 客户端 VO 列表
     */
    private void populatePublishStatus(List<ClientManageVo> voList) {
        if (voList == null || voList.isEmpty()) {
            return;
        }

        List<String> clientIds = voList.stream()
                .map(ClientManageVo::getClientId)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();

        if (clientIds.isEmpty()) {
            return;
        }

        Set<String> publishedClientIds = clientManageRepository.findPublishedClientIds(clientIds);

        for (ClientManageVo vo : voList) {
            if (vo != null && StringUtils.hasText(vo.getClientId())) {
                vo.setPublish(publishedClientIds.contains(vo.getClientId()));
            }
        }
    }

    /**
     * 单个客户端设置发布状态
     *
     * @param vo 客户端 VO
     */
    private void populatePublishStatus(ClientManageVo vo) {
        if (vo != null) {
            populatePublishStatus(Collections.singletonList(vo));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClientManageVo addClientManage(ClientManageVo client) {
        if (clientManageRepository.existsByClientId(client.getClientId())) {
            throw new CommonConflictException("客户端ID已存在");
        }

        client.setClientManageId(UuidUtil.get32UUID());
        if (!StringUtils.hasText(client.getClientSecret())) {
            client.setClientSecret(UuidUtil.get32UUID());
        }

        ClientManageEntity entity = ClientManageMapper.INSTANCE.toEntity(client);

        // 设置默认值
        if (entity.getAccessTokenValidity() == null) {
            entity.setAccessTokenValidity(7200);
        }
        if (entity.getRefreshTokenValidity() == null) {
            entity.setRefreshTokenValidity(259200);
        }
        if (!StringUtils.hasText(entity.getRequireAuthorizationConsent())
                || "false".equalsIgnoreCase(entity.getRequireAuthorizationConsent())
                || "0".equals(entity.getRequireAuthorizationConsent())) {
            entity.setRequireAuthorizationConsent("0");
        } else {
            entity.setRequireAuthorizationConsent("1");
        }
        if (!StringUtils.hasText(entity.getAuthorizationGrantTypes())) {
            entity.setAuthorizationGrantTypes("authorization_code,refresh_token,client_credentials");
        }
        if (!StringUtils.hasText(entity.getClientAuthenticationMethods())) {
            entity.setClientAuthenticationMethods("client_secret_basic,client_secret_post");
        }
        if (!StringUtils.hasText(entity.getScopes())) {
            entity.setScopes("openid,userinfo.menu");
        }

        ClientManageEntity saved = clientManageRepository.save(entity);
        return ClientManageMapper.INSTANCE.toVO(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveClientManage(ClientManageVo client) {
        ClientManageEntity entity = clientManageRepository.findById(client.getClientManageId())
                .orElseThrow(() -> new CommonResourceNotFoundException("客户端信息不存在"));

        if (StringUtils.hasText(client.getClientId()) &&
                clientManageRepository.existsByClientIdAndClientManageIdNot(client.getClientId(), client.getClientManageId())) {
            throw new CommonConflictException("客户端ID已被其他记录使用");
        }

        String originalSecret = entity.getClientSecret();
        ClientManageMapper.INSTANCE.updateEntity(client, entity);

        if (!StringUtils.hasText(client.getClientSecret())) {
            entity.setClientSecret(originalSecret);
        }

        if (!StringUtils.hasText(entity.getRequireAuthorizationConsent())
                || "false".equalsIgnoreCase(entity.getRequireAuthorizationConsent())
                || "0".equals(entity.getRequireAuthorizationConsent())) {
            entity.setRequireAuthorizationConsent("0");
        } else {
            entity.setRequireAuthorizationConsent("1");
        }

        clientManageRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteClientManage(String id) {
        ClientManageEntity entity = clientManageRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("客户端信息不存在"));

        // 同时注销/删除已发布的 OAuth2.1 客户端记录
        if (StringUtils.hasText(entity.getClientId())) {
            clientManageRepository.deleteRegisteredClient(entity.getClientId(), entity.getClientManageId());
        }

        clientManageRepository.delete(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishClient(String clientManageId) {
        ClientManageEntity entity = clientManageRepository.findById(clientManageId)
                .orElseThrow(() -> new CommonResourceNotFoundException("客户端信息不存在"));

        if (!StringUtils.hasText(entity.getClientId())) {
            throw new CommonBadRequestException("客户端ID不能为空");
        }

        // 检查 oauth2_registered_client 表中是否已经存在该 clientId 的记录
        RegisteredClient existing = registeredClientRepository.findByClientId(entity.getClientId());

        // 如果存在则复用其内部主键 ID 和 issuedAt，否则以 clientManageId 作为主键 ID
        String registeredClientId = (existing != null) ? existing.getId() : entity.getClientManageId();
        Instant issuedAt = (existing != null && existing.getClientIdIssuedAt() != null)
                ? existing.getClientIdIssuedAt()
                : Instant.now();

        RegisteredClient.Builder builder = RegisteredClient.withId(registeredClientId)
                .clientId(entity.getClientId())
                .clientName(StringUtils.hasText(entity.getClientName()) ? entity.getClientName() : entity.getClientId())
                .clientIdIssuedAt(issuedAt);

        // 处理 clientSecret：若已带加密前缀（如 {bcrypt}、{noop} 等）则直接使用，否则使用 PasswordEncoder 进行加密
        String clientSecret = entity.getClientSecret();
        if (StringUtils.hasText(clientSecret)) {
            if (clientSecret.startsWith("{") && clientSecret.contains("}")) {
                builder.clientSecret(clientSecret);
            } else {
                builder.clientSecret(passwordEncoder.encode(clientSecret));
            }
        } else if (existing != null && StringUtils.hasText(existing.getClientSecret())) {
            builder.clientSecret(existing.getClientSecret());
        }

        // 处理 clientAuthenticationMethods (客户端认证方式)
        if (StringUtils.hasText(entity.getClientAuthenticationMethods())) {
            Arrays.stream(entity.getClientAuthenticationMethods().split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .map(ClientAuthenticationMethod::new)
                    .forEach(builder::clientAuthenticationMethod);
        } else {
            builder.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC);
        }

        // 处理 authorizationGrantTypes (授权模式)
        if (StringUtils.hasText(entity.getAuthorizationGrantTypes())) {
            Arrays.stream(entity.getAuthorizationGrantTypes().split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .map(AuthorizationGrantType::new)
                    .forEach(builder::authorizationGrantType);
        } else {
            builder.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE);
            builder.authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN);
        }

        // 处理 redirectUris (重定向跳转地址)
        if (StringUtils.hasText(entity.getRedirectUris())) {
            Arrays.stream(entity.getRedirectUris().split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .forEach(builder::redirectUri);
        }

        // 处理 postLogoutRedirectUris (登出重定向跳转地址)
        if (StringUtils.hasText(entity.getPostLogoutRedirectUris())) {
            Arrays.stream(entity.getPostLogoutRedirectUris().split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .forEach(builder::postLogoutRedirectUri);
        }

        // 处理 scopes (授权范围权限)
        if (StringUtils.hasText(entity.getScopes())) {
            Arrays.stream(entity.getScopes().split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .forEach(builder::scope);
        }

        // 处理 clientSettings (是否需要手动授权确认)
        boolean requireConsent = "1".equals(entity.getRequireAuthorizationConsent())
                || "true".equalsIgnoreCase(entity.getRequireAuthorizationConsent());
        ClientSettings clientSettings = ClientSettings.builder()
                .requireAuthorizationConsent(requireConsent)
                .build();
        builder.clientSettings(clientSettings);

        // 处理 tokenSettings (令牌有效期配置)
        int accessValidity = (entity.getAccessTokenValidity() != null && entity.getAccessTokenValidity() > 0)
                ? entity.getAccessTokenValidity()
                : 7200;
        int refreshValidity = (entity.getRefreshTokenValidity() != null && entity.getRefreshTokenValidity() > 0)
                ? entity.getRefreshTokenValidity()
                : 259200;

        TokenSettings tokenSettings = TokenSettings.builder()
                .accessTokenTimeToLive(Duration.ofSeconds(accessValidity))
                .refreshTokenTimeToLive(Duration.ofSeconds(refreshValidity))
                .build();
        builder.tokenSettings(tokenSettings);

        // 持久化到 oauth2_registered_client 表
        registeredClientRepository.save(builder.build());
        log.info("OAuth2.1 客户端发布成功: clientId={}, clientName={}", entity.getClientId(), entity.getClientName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPublishClient(String clientManageId) {
        ClientManageEntity entity = clientManageRepository.findById(clientManageId)
                .orElseThrow(() -> new CommonResourceNotFoundException("客户端信息不存在"));

        if (!StringUtils.hasText(entity.getClientId())) {
            return;
        }

        // 从 oauth2_registered_client 表中删除该客户端注册信息
        int count = clientManageRepository.deleteRegisteredClient(entity.getClientId(), entity.getClientManageId());
        log.info("OAuth2.1 客户端取消发布: clientId={}, 影响行数={}", entity.getClientId(), count);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePublishStatus(String clientManageId, Integer enable) {
        if (enable == null) {
            throw new CommonBadRequestException("发布状态参数 enable 不能为空");
        }
        if (enable == 1) {
            publishClient(clientManageId);
        } else if (enable == 0) {
            cancelPublishClient(clientManageId);
        } else {
            throw new CommonBadRequestException("无效的发布状态参数: " + enable + "，仅支持 1(发布注册) 或 0(取消注册)");
        }
    }
}

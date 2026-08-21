package com.github.ryuunami.momo.auth.service.impl;

import com.github.ryuunami.momo.auth.service.ClientManageService;
import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.model.entity.ClientManageEntity;
import com.github.ryuunami.momo.model.mapper.ClientManageMapper;
import com.github.ryuunami.momo.model.repository.ClientManageRepository;
import com.github.ryuunami.momo.model.vo.ClientManageVo;
import com.github.ryuunami.momo.model.vo.search.ClientManagePageSearch;
import com.github.ryuunami.momo.model.vo.search.ClientManageSearch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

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

    @Override
    public ClientManageVo getClientManageById(String id) {
        return clientManageRepository.findById(id)
                .map(ClientManageMapper.INSTANCE::toVO)
                .orElseThrow(() -> new CommonResourceNotFoundException("客户端信息不存在"));
    }

    @Override
    public PagedModel<ClientManageVo> getClientManagePage(ClientManagePageSearch search) {
        return clientManageRepository.queryClientManagePage(search);
    }

    @Override
    public List<ClientManageVo> getClientManages(ClientManageSearch search) {
        return clientManageRepository.queryClientManages(search);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClientManageVo addClientManage(ClientManageVo client) {
        if (clientManageRepository.existsByClientId(client.getClientId())) {
            throw new CommonConflictException("客户端ID已存在");
        }

        client.setClientManageId(UuidUtil.get32UUID());
        ClientManageEntity entity = ClientManageMapper.INSTANCE.toEntity(client);

        // 设置默认值
        if (entity.getAccessTokenValidity() == null) {
            entity.setAccessTokenValidity(7200); // 默认2小时
        }
        if (entity.getRefreshTokenValidity() == null) {
            entity.setRefreshTokenValidity(259200); // 默认3天
        }
        if (!StringUtils.hasText(entity.getRequireAuthorizationConsent())) {
            entity.setRequireAuthorizationConsent("0");
        }
        if (!StringUtils.hasText(entity.getAuthorizationGrantTypes())) {
            entity.setAuthorizationGrantTypes("authorization_code,refresh_token,client_credentials");
        }
        if (!StringUtils.hasText(entity.getClientAuthenticationMethods())) {
            entity.setClientAuthenticationMethods("client_secret_basic,client_secret_post");
        }
        if (!StringUtils.hasText(entity.getScopes())) {
            entity.setScopes("openid,profile");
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

        ClientManageMapper.INSTANCE.updateEntity(client, entity);
        clientManageRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteClientManage(String id) {
        ClientManageEntity entity = clientManageRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("客户端信息不存在"));

        clientManageRepository.delete(entity);
    }
}

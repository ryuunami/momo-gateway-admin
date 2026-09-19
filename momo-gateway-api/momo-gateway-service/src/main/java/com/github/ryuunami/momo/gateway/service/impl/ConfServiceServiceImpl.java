package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.exception.CommonUnprocessableEntityException;
import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.gateway.entity.PermissionTokenEntity;
import com.github.ryuunami.momo.gateway.entity.ServiceEntity;
import com.github.ryuunami.momo.gateway.mapper.PermissionTokenMapper;
import com.github.ryuunami.momo.gateway.mapper.ServiceMapper;
import com.github.ryuunami.momo.gateway.repository.PermissionTokenRepository;
import com.github.ryuunami.momo.gateway.repository.ServiceRepository;
import com.github.ryuunami.momo.gateway.repository.ServiceRouteRepository;
import com.github.ryuunami.momo.gateway.service.ConfServiceService;
import com.github.ryuunami.momo.gateway.utils.TokenUser;
import com.github.ryuunami.momo.gateway.vo.PermissionTokenVo;
import com.github.ryuunami.momo.gateway.vo.ServiceVo;
import com.github.ryuunami.momo.gateway.vo.search.ServicePageSearch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConfServiceServiceImpl implements ConfServiceService {

    private final ServiceRepository serviceRepository;
    private final ServiceRouteRepository serviceRouteRepository;
    private final PermissionTokenRepository permissionTokenRepository;
    private final TokenUser tokenUser;

    @Override
    public Mono<ServiceVo> findServiceById(String serviceId) {
        return serviceRepository.findById(serviceId)
                .flatMap(business -> Mono.just(ServiceMapper.INSTANCE.toVO(business)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到业务服务")));
    }

    @Override
    public Mono<PagedModel<ServiceVo>> findServiceAndPager(ServicePageSearch search) {
        return serviceRepository.queryServicePage(search)
                .flatMap(bs -> {
                    List<ServiceVo> serviceVos = ServiceMapper.INSTANCE.toVOList(bs.getContent());
                    List<String> serviceIds = serviceVos.stream().map(ServiceVo::getServiceId).toList();
                    Mono<List<PermissionTokenEntity>> tokenMono = permissionTokenRepository.findByServiceIdIn(serviceIds).collectList();
                    return tokenMono.flatMap(t -> {
                        Map<String, PermissionTokenVo> tokenMap = t.stream()
                                .map(PermissionTokenMapper.INSTANCE::toVO)
                                .collect(Collectors.toMap(PermissionTokenVo::getServiceId, Function.identity(), (k1, k2) -> k1));
                        serviceVos.forEach(bsVo -> {
                            bsVo.setPermissionTokenVo(tokenMap.get(bsVo.getServiceId()));
                        });
                        PagedModel<ServiceVo> servicePage = PageHelper.of(serviceVos,
                                search.getNumber(),
                                search.getSize(), bs.getMetadata().totalElements());

                        return Mono.just(servicePage);
                    });
                });
    }

    @Override
    public Mono<List<ServiceVo>> findServiceAll(String enable) {
        return serviceRepository.queryServices(enable).collectList()
                .flatMap(bs -> Mono.just(ServiceMapper.INSTANCE.toVOList(bs)));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceVo> addService(ServiceVo serviceVo) throws CommonBadRequestException {
        serviceVo.setServiceId(UuidUtil.get32UUID());
        LocalDateTime now = LocalDateTime.now();
        serviceVo.setCreateTime(now);
        return tokenUser.getUserInfo().flatMap(userinfo -> {
            ServiceEntity service = ServiceMapper.INSTANCE.toEntity(serviceVo);
            service.setCreateTime(now);
            service.setOperateUser(userinfo.getUserId());
            return serviceRepository.insert(service).then(Mono.just(serviceVo));
        });
    }

    @Override
    public Mono<ServiceVo> saveService(ServiceVo serviceVo) throws CommonBadRequestException {
        return serviceRepository.findById(serviceVo.getServiceId())
                .flatMap(se -> tokenUser.getUserInfo().flatMap(userinfo -> {
                            ServiceMapper.INSTANCE.updateEntity(serviceVo, se);
                            se.setOperateUser(userinfo.getUserId());
                            return serviceRepository.save(se).flatMap(__ -> Mono.just(serviceVo));
                        })
                ).switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到该业务系统")));
    }

    @Override
    public Mono<Void> deleteService(String serviceId) throws CommonUnprocessableEntityException {
        return serviceRouteRepository.existsByServiceId(serviceId)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("业务服务存在接口信息，不能删除"));
                    } else {
                        return serviceRepository.deleteById(serviceId)
                                .then(Mono.empty());
                    }
                });
    }

    @Override
    public Mono<ServiceVo> updateServiceEnable(String serviceId, String enable) {
        if (!StringUtils.hasText(enable) || !List.of("0", "1").contains(enable)) {
            throw new CommonBadRequestException("enable参数错误");
        }
        return serviceRepository.findById(serviceId)
                .flatMap(se -> {
                    se.setEnable(enable);
                    return tokenUser.getUserInfo().flatMap(userinfo -> {
                        se.setOperateUser(userinfo.getUserId());
                        ServiceVo serviceVo = ServiceMapper.INSTANCE.toVO(se);
                        return serviceRepository.save(se).flatMap(service -> Mono.just(serviceVo));
                    });
                }).switchIfEmpty(Mono.error(new CommonResourceNotFoundException("业务服务不存在")));
    }

    @Override
    public Mono<PermissionTokenVo> findTokenByServiceId(String serviceId) {
        return permissionTokenRepository.findFirstByServiceId(serviceId)
                .flatMap(permissionToken -> Mono.just(PermissionTokenMapper.INSTANCE.toVO(permissionToken)));
    }

    @Override
    public Mono<PermissionTokenVo> findTokenByPermissionTokenId(String permissionTokenId) {
        return permissionTokenRepository.findById(permissionTokenId)
                .flatMap(permissionToken -> Mono.just(PermissionTokenMapper.INSTANCE.toVO(permissionToken)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到此业务服务令牌信息")));
    }

    @Override
    public Mono<PermissionTokenVo> addToken(PermissionTokenVo tokenVo) throws CommonUnprocessableEntityException {
        return permissionTokenRepository.findFirstByServiceId(tokenVo.getServiceId())
                .flatMap(_ -> Mono.error(new CommonUnprocessableEntityException("该业务系统已存在令牌信息，不能新增")))
                .switchIfEmpty(Mono.defer(() -> {
                            tokenVo.setPermissionTokenId(UuidUtil.get32UUID());
                            return tokenUser.getUserInfo().flatMap(userinfo -> {
                                PermissionTokenEntity permissionToken = PermissionTokenMapper.INSTANCE.toEntity(tokenVo);
                                permissionToken.setCreateTime(LocalDateTime.now());
                                permissionToken.setOperateUser(userinfo.getUserId());
                                return permissionTokenRepository.insert(permissionToken).then(Mono.just(PermissionTokenMapper.INSTANCE.toVO(permissionToken)));
                            });
                        })
                ).then(Mono.just(tokenVo));
    }

    @Override
    public Mono<PermissionTokenVo> saveToken(PermissionTokenVo tokenVo) throws CommonBadRequestException {
        return permissionTokenRepository.findById(tokenVo.getPermissionTokenId())
                .flatMap(tk -> tokenUser.getUserInfo().flatMap(userinfo -> {
                    PermissionTokenMapper.INSTANCE.updateEntity(tokenVo, tk);
                    tk.setOperateUser(userinfo.getUserId());
                    return permissionTokenRepository.save(tk).flatMap(v -> Mono.just(tokenVo));
                })).switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到该业务服务令牌")));
    }

    @Override
    public Mono<Void> deleteToken(String permissionTokenId) {
        return permissionTokenRepository.deleteById(permissionTokenId);
    }
}

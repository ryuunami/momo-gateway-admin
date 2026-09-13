package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.exception.CommonUnprocessableEntityException;
import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.gateway.entity.*;
import com.github.ryuunami.momo.gateway.mapper.*;
import com.github.ryuunami.momo.gateway.repository.*;
import com.github.ryuunami.momo.gateway.service.ConfRouteService;
import com.github.ryuunami.momo.gateway.utils.TokenUser;
import com.github.ryuunami.momo.gateway.vo.*;
import com.github.ryuunami.momo.gateway.vo.search.ServiceRoutePageSearch;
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
public class ConfRouteServiceImpl implements ConfRouteService {

    private final ServiceRepository serviceRepository;
    private final ServiceRouteRepository serviceRouteRepository;
    private final ServiceRouteHeaderRepository serviceRouteHeaderRepository;
    private final ServiceRoutePathRepository serviceRoutePathRepository;
    private final ServiceRouteParamRepository serviceRouteParamRepository;
    private final ServiceRouteRequestRepository serviceRouteRequestRepository;
    private final ServiceRouteResponseRepository serviceRouteResponseRepository;
    private final ServiceRouteFilterRepository serviceRouteFilterRepository;
    private final TokenUser tokenUser;
    
    @Override
    public Mono<ServiceRouteVo> findServiceRouteById(String serviceRouteId) {
        return serviceRouteRepository.findById(serviceRouteId)
                .flatMap(serviceRoute -> Mono.just(
                        ServiceRouteMapper.INSTANCE.toVO(serviceRoute)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到接口信息")));
    }

    @Override
    public Mono<PagedModel<ServiceRouteVo>> findServiceRouteAndPager(ServiceRoutePageSearch search) {
        return serviceRouteRepository.queryServiceRoutePage(search)
                .flatMap(bs -> {
                    List<ServiceRouteVo> serviceRouteVo =
                            ServiceRouteMapper.INSTANCE.toVOList(bs.getContent());
                    List<String> serviceIds = serviceRouteVo.stream()
                            .map(ServiceRouteVo::getServiceId).toList();
                    List<String> serviceRouteIds = serviceRouteVo.stream()
                            .map(ServiceRouteVo::getServiceRouteId).collect(Collectors.toList());
                    Mono<List<ServiceEntity>> businessMono =
                            serviceRepository.findByServiceIdIn(serviceIds).collectList();
                    Mono<List<ServiceRouteHeaderEntity>> headerMono = serviceRouteHeaderRepository
                            .findByServiceRouteIdIn(serviceRouteIds).collectList();
                    Mono<List<ServiceRoutePathEntity>> pathMono = serviceRoutePathRepository
                            .findByServiceRouteIdIn(serviceRouteIds).collectList();
                    Mono<List<ServiceRouteParamEntity>> paramMono = serviceRouteParamRepository
                            .findByServiceRouteIdIn(serviceRouteIds).collectList();
                    Mono<List<ServiceRouteRequestEntity>> requestMono = serviceRouteRequestRepository
                            .findByServiceRouteIdIn(serviceRouteIds).collectList();
                    Mono<List<ServiceRouteResponseEntity>> responseMono = serviceRouteResponseRepository
                            .findByServiceRouteIdIn(serviceRouteIds).collectList();
                    Mono<List<ServiceRouteFilterEntity>> filterMono = serviceRouteFilterRepository
                            .findByServiceRouteIdIn(serviceRouteIds).collectList();
                    return Mono.zip(businessMono, headerMono, pathMono, paramMono, requestMono, responseMono, filterMono)
                            .flatMap(m -> {
                                Map<String, ServiceEntity> bsMap = m.getT1().stream()
                                        .collect(Collectors.toMap(
                                                ServiceEntity::getServiceId, Function.identity(), (k1, k2) -> k1));
                                Map<String, List<ServiceRouteHeaderVo>> headerMap = m.getT2().stream()
                                        .map(ServiceRouteHeaderMapper.INSTANCE::toVO)
                                        .collect(Collectors.groupingBy(
                                                ServiceRouteHeaderVo::getServiceRouteId));
                                Map<String, List<ServiceRoutePathVo>> pathMap = m.getT3().stream()
                                        .map(ServiceRoutePathMapper.INSTANCE::toVO)
                                        .collect(Collectors.groupingBy(
                                                ServiceRoutePathVo::getServiceRouteId));
                                Map<String, List<ServiceRouteParamVo>> paramMap = m.getT4().stream()
                                        .map(ServiceRouteParamMapper.INSTANCE::toVO)
                                        .collect(Collectors.groupingBy(
                                                ServiceRouteParamVo::getServiceRouteId));
                                Map<String, List<ServiceRouteRequestVo>> requestMap = m.getT5().stream()
                                        .map(ServiceRouteRequestMapper.INSTANCE::toVO)
                                        .collect(Collectors.groupingBy(
                                                ServiceRouteRequestVo::getServiceRouteId));
                                Map<String, List<ServiceRouteResponseVo>> responseMap = m.getT6().stream()
                                        .map(ServiceRouteResponseMapper.INSTANCE::toVO)
                                        .collect(Collectors.groupingBy(
                                                ServiceRouteResponseVo::getServiceRouteId));

                                Map<String, List<ServiceRouteFilterVo>> filterMap = m.getT7().stream()
                                        .map(ServiceRouteFilterMapper.INSTANCE::toVO)
                                        .collect(Collectors.groupingBy(
                                                ServiceRouteFilterVo::getServiceRouteId));

                                serviceRouteVo.forEach(in -> {
                                    in.setServiceName(bsMap.get(in.getServiceId()).getServiceName());
                                    in.setBaseUrl(bsMap.get(in.getServiceId()).getBaseUrl());
                                    in.setHeaders(headerMap.get(in.getServiceRouteId()));
                                    in.setPaths(pathMap.get(in.getServiceRouteId()));
                                    in.setParams(paramMap.get(in.getServiceRouteId()));
                                    in.setRequests(requestMap.get(in.getServiceRouteId()));
                                    in.setResponses(responseMap.get(in.getServiceRouteId()));
                                    in.setFilters(filterMap.get(in.getServiceRouteId()));
                                });
                                PagedModel<ServiceRouteVo> servicePage = PageHelper.of(serviceRouteVo,
                                        search.getNumber(),
                                        search.getSize(), bs.getMetadata().totalElements());
                                return Mono.just(servicePage);
                            });

                });
    }

    @Override
    public Mono<List<ServiceRouteVo>> findServiceRouteByServiceId(String serviceId) {
        return serviceRouteRepository.findByServiceId(serviceId)
                .collectList()
                .flatMap(inters -> Mono.just(ServiceRouteMapper.INSTANCE.toVOList(inters)));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteVo> addServiceRoute(ServiceRouteVo serviceRouteVo) throws CommonBadRequestException {
        serviceRouteVo.setServiceRouteId(UuidUtil.get32UUID());
        ServiceRouteEntity bs = ServiceRouteMapper.INSTANCE.toEntity(serviceRouteVo);
        bs.setCreateTime(LocalDateTime.now());
        return tokenUser.getUserInfo().flatMap(user -> {
            bs.setOperateUser(user.getUserId());
            return serviceRouteRepository.insert(bs).then(Mono.just(serviceRouteVo));
        });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteVo> saveServiceRoute(ServiceRouteVo serviceRouteVo) throws CommonBadRequestException {
        return serviceRouteRepository.findById(serviceRouteVo.getServiceRouteId())
                .flatMap(deServiceRoute -> {
                    ServiceRouteMapper.INSTANCE.updateEntity(serviceRouteVo, deServiceRoute);
                    return tokenUser.getUserInfo().flatMap(user -> {
                        deServiceRoute.setOperateUser(user.getUserId());
                        return serviceRouteRepository.save(deServiceRoute)
                                .flatMap(__ -> Mono.just(serviceRouteVo));
                    });
                }).switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到接口信息")));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<Void> deleteServiceRoute(String serviceRouteId) throws CommonUnprocessableEntityException {
        // 删除请求头
        Mono<Void> deleteHeader = serviceRouteHeaderRepository.deleteByServiceRouteId(serviceRouteId);
        // 删除路径转换
        Mono<Void> deletePath = serviceRoutePathRepository.deleteByServiceRouteId(serviceRouteId);
        // 删除参数转换
        Mono<Void> deleteParam = serviceRouteParamRepository.deleteByServiceRouteId(serviceRouteId);
        // 删除请求体转换
        Mono<Void> deleteRequest = serviceRouteRequestRepository.deleteByServiceRouteId(serviceRouteId);
        // 删除响应体转换
        Mono<Void> deleteResponse = serviceRouteResponseRepository
                .deleteByServiceRouteId(serviceRouteId);
        // 删除接口
        Mono<Void> deleteInterface = serviceRouteRepository.deleteById(serviceRouteId);
        return Mono.when(deleteHeader, deletePath, deleteParam, deleteRequest, deleteResponse, deleteInterface);

    }

    @Override
    public Mono<ServiceRouteVo> updateServiceRouteEnable(String serviceRouteId, String enable) {
        if (!StringUtils.hasText(enable) || !List.of("0", "1").contains(enable)) {
            throw new CommonBadRequestException("enable参数错误");
        }
        return serviceRouteRepository.findById(serviceRouteId)
                .flatMap(inter -> {
                    inter.setEnable(enable);
                    return tokenUser.getUserInfo().flatMap(userinfo -> {
                        inter.setOperateUser(userinfo.getUserId());
                        ServiceRouteVo interfaceVo =
                                ServiceRouteMapper.INSTANCE.toVO(inter);
                        return serviceRouteRepository.save(inter)
                                .flatMap(business -> Mono.just(interfaceVo));
                    });
                }).switchIfEmpty(Mono.error(new CommonResourceNotFoundException("业务系统接口不存在")));
    }

    @Override
    public Mono<ServiceRouteHeaderVo> findHeaderById(String serviceRouteHeaderId) {
        return serviceRouteHeaderRepository.findById(serviceRouteHeaderId)
                .flatMap(header -> Mono.just(
                        ServiceRouteHeaderMapper.INSTANCE.toVO(header)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到请求头信息")));
    }

    @Override
    public Mono<List<ServiceRouteHeaderVo>> findHeaderByServiceRouteId(String serviceRouteId) {
        return serviceRouteHeaderRepository.findByServiceRouteId(serviceRouteId)
                .collectList()
                .flatMap(headers ->
                        Mono.just(ServiceRouteHeaderMapper.INSTANCE.toVOList(headers)));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteHeaderVo> addHeader(ServiceRouteHeaderVo headerVo) {
        return serviceRouteHeaderRepository.existsByServiceRouteIdAndHeaderKey(
                        headerVo.getServiceRouteId(), headerVo.getHeaderKey())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该请求头信息已存在"));
                    } else {
                        headerVo.setServiceRouteHeaderId(UuidUtil.get32UUID());
                        ServiceRouteHeaderEntity deHeader =
                                ServiceRouteHeaderMapper.INSTANCE.toEntity(headerVo);
                        deHeader.setCreateTime(LocalDateTime.now());
                        return serviceRouteHeaderRepository.insert(deHeader).flatMap(v -> Mono.just(headerVo));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteHeaderVo> saveHeader(ServiceRouteHeaderVo headerVo) {
        return serviceRouteHeaderRepository.existsByServiceRouteIdAndHeaderKeyAndServiceRouteHeaderIdNot(
                        headerVo.getServiceRouteId(),
                        headerVo.getHeaderKey(),
                        headerVo.getServiceRouteHeaderId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该请求头信息已存在"));
                    } else {
                        return serviceRouteHeaderRepository.findById(headerVo.getServiceRouteHeaderId())
                                .flatMap(deHeader -> {
                                    ServiceRouteHeaderMapper.INSTANCE
                                            .updateEntity(headerVo, deHeader);
                                    return serviceRouteHeaderRepository.save(deHeader).then(Mono.just(headerVo));
                                })
                                .switchIfEmpty(Mono.defer(() ->
                                        Mono.error(new CommonResourceNotFoundException("未找到该请求头信息"))));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<Void> deleteHeader(String serviceRouteHeaderId) {
        return serviceRouteHeaderRepository.deleteById(serviceRouteHeaderId);
    }

    @Override
    public Mono<ServiceRoutePathVo> findPathById(String serviceRoutePathId) {
        return serviceRoutePathRepository.findById(serviceRoutePathId)
                .flatMap(path -> Mono.just(ServiceRoutePathMapper.INSTANCE.toVO(path)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到请求路径信息")));
    }

    @Override
    public Mono<List<ServiceRoutePathVo>> findPathByServiceRouteId(String serviceRouteId) {
        return serviceRoutePathRepository.findByServiceRouteId(serviceRouteId)
                .collectList()
                .flatMap(paths -> Mono.just(ServiceRoutePathMapper.INSTANCE.toVOList(paths)));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRoutePathVo> addPath(ServiceRoutePathVo pathVo) {
        return serviceRoutePathRepository.existsByServiceRouteIdAndPathPosition(
                        pathVo.getServiceRouteId(), pathVo.getPathPosition())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该请求路径信息已存在"));
                    } else {
                        pathVo.setServiceRoutePathId(UuidUtil.get32UUID());
                        ServiceRoutePathEntity path =
                                ServiceRoutePathMapper.INSTANCE.toEntity(pathVo);
                        path.setCreateTime(LocalDateTime.now());
                        return serviceRoutePathRepository.insert(path).flatMap(v -> Mono.just(pathVo));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRoutePathVo> savePath(ServiceRoutePathVo pathVo) {
        return serviceRoutePathRepository.existsByServiceRouteIdAndPathPositionAndServiceRoutePathIdNot(
                        pathVo.getServiceRouteId(),
                        pathVo.getPathPosition(),
                        pathVo.getServiceRoutePathId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该请求路径位置信息已存在"));
                    } else {
                        return serviceRoutePathRepository.findById(pathVo.getServiceRoutePathId())
                                .flatMap(dePath -> {
                                    ServiceRoutePathMapper.INSTANCE
                                            .updateEntity(pathVo, dePath);
                                    return serviceRoutePathRepository.save(dePath).then(Mono.just(pathVo));
                                })
                                .switchIfEmpty(Mono.defer(() ->
                                        Mono.error(new CommonResourceNotFoundException("未找到该请路径头信息"))));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<Void> deletePath(String serviceRoutePathId) {
        return serviceRoutePathRepository.deleteById(serviceRoutePathId);
    }

    @Override
    public Mono<ServiceRouteParamVo> findParamById(String serviceRouteParamId) {
        return serviceRouteParamRepository.findById(serviceRouteParamId)
                .flatMap(param -> Mono.just(ServiceRouteParamMapper.INSTANCE.toVO(param)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到请求参数信息")));
    }

    @Override
    public Mono<List<ServiceRouteParamVo>> findParamByServiceRouteId(String serviceRouteId) {
        return serviceRouteParamRepository.findByServiceRouteId(serviceRouteId)
                .collectList()
                .flatMap(params -> Mono.just(ServiceRouteParamMapper.INSTANCE.toVOList(params)));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteParamVo> addParam(ServiceRouteParamVo paramVo) {
        return serviceRouteParamRepository.existsByServiceRouteIdAndParamName(
                        paramVo.getServiceRouteId(), paramVo.getParamName())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该请求参数名称已存在"));
                    } else {
                        paramVo.setServiceRouteParamId(UuidUtil.get32UUID());
                        ServiceRouteParamEntity param =
                                ServiceRouteParamMapper.INSTANCE.toEntity(paramVo);
                        param.setCreateTime(LocalDateTime.now());
                        return serviceRouteParamRepository.insert(param).flatMap(v -> Mono.just(paramVo));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteParamVo> saveParam(ServiceRouteParamVo paramVo) {
        return serviceRouteParamRepository.existsByServiceRouteIdAndParamNameAndServiceRouteParamIdNot(
                        paramVo.getServiceRouteId(),
                        paramVo.getParamName(),
                        paramVo.getServiceRouteParamId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该请求参数名称信息已存在"));
                    } else {
                        return serviceRouteParamRepository.findById(paramVo.getServiceRouteParamId())
                                .flatMap(deParam -> {
                                    ServiceRouteParamMapper.INSTANCE
                                            .updateEntity(paramVo, deParam);
                                    return serviceRouteParamRepository.save(deParam).then(Mono.just(paramVo));
                                })
                                .switchIfEmpty(Mono.defer(() ->
                                        Mono.error(new CommonResourceNotFoundException("未找到该请求参数信息"))));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<Void> deleteParam(String serviceRouteParamId) {
        return serviceRouteParamRepository.deleteById(serviceRouteParamId);
    }

    @Override
    public Mono<ServiceRouteRequestVo> findRequestById(String serviceRouteRequestId) {
        return serviceRouteRequestRepository.findById(serviceRouteRequestId)
                .flatMap(request -> Mono.just(
                        ServiceRouteRequestMapper.INSTANCE.toVO(request)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到请求体信息")));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<List<ServiceRouteRequestVo>> findRequestByServiceRouteId(String serviceRouteId) {
        return serviceRouteRequestRepository.findByServiceRouteId(serviceRouteId)
                .collectList()
                .flatMap(requests ->
                        Mono.just(ServiceRouteRequestMapper.INSTANCE.toVOList(requests)));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteRequestVo> addRequest(ServiceRouteRequestVo requestVo) {
        return serviceRouteRequestRepository.existsByServiceRouteIdAndConvertPath(
                        requestVo.getServiceRouteId(), requestVo.getConvertPath())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该请求体路径信息已存在"));
                    } else {
                        requestVo.setServiceRouteRequestId(UuidUtil.get32UUID());
                        ServiceRouteRequestEntity request =
                                ServiceRouteRequestMapper.INSTANCE.toEntity(requestVo);
                        request.setCreateTime(LocalDateTime.now());
                        return serviceRouteRequestRepository.insert(request).flatMap(v -> Mono.just(requestVo));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteRequestVo> saveRequest(ServiceRouteRequestVo requestVo) {
        return serviceRouteRequestRepository
                .existsByServiceRouteIdAndConvertPathAndServiceRouteRequestIdNot(
                        requestVo.getServiceRouteId(),
                        requestVo.getConvertPath(),
                        requestVo.getServiceRouteRequestId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该请求体路径信息已存在"));
                    } else {
                        return serviceRouteRequestRepository.findById(requestVo.getServiceRouteRequestId())
                                .flatMap(deRequest -> {
                                    ServiceRouteRequestMapper.INSTANCE
                                            .updateEntity(requestVo, deRequest);
                                    return serviceRouteRequestRepository
                                            .save(deRequest).then(Mono.just(requestVo));
                                })
                                .switchIfEmpty(Mono.defer(() ->
                                        Mono.error(new CommonResourceNotFoundException("未找到该请求体信息"))));
                    }
                });
    }

    @Override
    public Mono<Void> deleteRequest(String serviceRouteHeaderId) {
        return serviceRouteRequestRepository.deleteById(serviceRouteHeaderId);
    }

    @Override
    public Mono<ServiceRouteResponseVo> findResponseById(String serviceRouteResponseId) {
        return serviceRouteResponseRepository.findById(serviceRouteResponseId)
                .flatMap(response -> Mono.just(
                        ServiceRouteResponseMapper.INSTANCE.toVO(response)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到响应体信息")));
    }

    @Override
    public Mono<List<ServiceRouteResponseVo>> findResponseByServiceRouteId(String serviceRouteId) {
        return serviceRouteResponseRepository.findByServiceRouteId(serviceRouteId)
                .collectList()
                .flatMap(responses -> Mono.just(
                        ServiceRouteResponseMapper.INSTANCE.toVOList(responses)));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteResponseVo> addResponse(ServiceRouteResponseVo responseVo) {
        return serviceRouteResponseRepository.existsByServiceRouteIdAndConvertPath(
                        responseVo.getServiceRouteId(), responseVo.getConvertPath())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该响应体路径已存在"));
                    } else {
                        responseVo.setServiceRouteResponseId(UuidUtil.get32UUID());
                        ServiceRouteResponseEntity response =
                                ServiceRouteResponseMapper.INSTANCE.toEntity(responseVo);
                        response.setCreateTime(LocalDateTime.now());
                        return serviceRouteResponseRepository.insert(response)
                                .flatMap(v -> Mono.just(responseVo));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteResponseVo> saveResponse(ServiceRouteResponseVo responseVo) {
        return serviceRouteResponseRepository
                .existsByServiceRouteIdAndConvertPathAndServiceRouteResponseIdNot(
                        responseVo.getServiceRouteId(),
                        responseVo.getConvertPath(),
                        responseVo.getServiceRouteResponseId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该响应体路径已存在"));
                    } else {
                        return serviceRouteResponseRepository.findById(responseVo.getServiceRouteResponseId())
                                .flatMap(deResponse -> {
                                    ServiceRouteResponseMapper.INSTANCE
                                            .updateEntity(responseVo, deResponse);
                                    return serviceRouteResponseRepository
                                            .save(deResponse).then(Mono.just(responseVo));
                                })
                                .switchIfEmpty(Mono.defer(() ->
                                        Mono.error(new CommonResourceNotFoundException("未找到该响应体信息"))));
                    }
                });
    }
    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<Void> deleteResponse(String serviceRouteHeaderId) {
        return serviceRouteResponseRepository.deleteById(serviceRouteHeaderId);
    }

    @Override
    public Mono<ServiceRouteFilterVo> findFilterById(String serviceRouteFilterId) {
        return serviceRouteFilterRepository.findById(serviceRouteFilterId)
                .flatMap(filter -> Mono.just(ServiceRouteFilterMapper.INSTANCE.toVO(filter)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到过滤信息")));
    }

    @Override
    public Mono<List<ServiceRouteFilterVo>> findFilterByServiceRouteId(String serviceRouteId) {
        return serviceRouteFilterRepository.findByServiceRouteId(serviceRouteId)
                .collectList()
                .flatMap(filters ->
                        Mono.just(ServiceRouteFilterMapper.INSTANCE.toVOList(filters)));
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteFilterVo> addFilter(ServiceRouteFilterVo filterVo) {
        return serviceRouteFilterRepository.existsByServiceRouteIdAndFilterHeaderAndFilterPosition(
                        filterVo.getServiceRouteId(), filterVo.getFilterHeader(), filterVo.getFilterPosition())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该过滤信息已存在"));
                    } else {
                        filterVo.setServiceRouteFilterId(UuidUtil.get32UUID());
                        ServiceRouteFilterEntity filter =
                                ServiceRouteFilterMapper.INSTANCE.toEntity(filterVo);
                        filter.setCreateTime(LocalDateTime.now());
                        return serviceRouteFilterRepository.insert(filter).flatMap(v -> Mono.just(filterVo));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<ServiceRouteFilterVo> saveFilter(ServiceRouteFilterVo filterVo) {
        return serviceRouteFilterRepository.existsByServiceRouteIdAndFilterHeaderAndFilterPositionAndServiceRouteFilterIdNot(
                        filterVo.getServiceRouteId(),
                        filterVo.getFilterHeader(),
                        filterVo.getFilterPosition(),
                        filterVo.getServiceRouteFilterId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonUnprocessableEntityException("该过滤信息已存在"));
                    } else {
                        return serviceRouteFilterRepository.findById(filterVo.getServiceRouteFilterId())
                                .flatMap(deHeader -> {
                                    ServiceRouteFilterMapper.INSTANCE
                                            .updateEntity(filterVo, deHeader);
                                    return serviceRouteFilterRepository.save(deHeader).then(Mono.just(filterVo));
                                })
                                .switchIfEmpty(Mono.defer(() ->
                                        Mono.error(new CommonResourceNotFoundException("未找到过滤信息"))));
                    }
                });
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public Mono<Void> deleteFilter(String serviceRouteFilterId) {
        return serviceRouteFilterRepository.deleteById(serviceRouteFilterId);
    }
}

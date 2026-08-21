package com.github.ryuunami.momo.auth.service.impl;

import com.github.ryuunami.momo.auth.service.ServiceRouteService;
import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.model.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.model.mapper.ServiceRouteMapper;
import com.github.ryuunami.momo.model.repository.ServiceRepository;
import com.github.ryuunami.momo.model.repository.ServiceRouteRepository;
import com.github.ryuunami.momo.model.vo.ServiceRouteVo;
import com.github.ryuunami.momo.model.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.model.vo.search.ServiceRouteSearch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 服务路由管理服务
 *
 * @author ryuunami
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceRouteServiceImpl implements ServiceRouteService {

    private final ServiceRouteRepository serviceRouteRepository;
    private final ServiceRepository serviceRepository;

    @Override
    public ServiceRouteVo getServiceRouteById(String id) {
        return serviceRouteRepository.findById(id)
                .map(ServiceRouteMapper.INSTANCE::toVO)
                .orElseThrow(() -> new CommonResourceNotFoundException("服务路由不存在"));
    }

    @Override
    public PagedModel<ServiceRouteVo> getServiceRoutePage(ServiceRoutePageSearch search) {
        return serviceRouteRepository.queryServiceRoutePage(search);
    }

    @Override
    public List<ServiceRouteVo> getServiceRoutes(ServiceRouteSearch search) {
        return serviceRouteRepository.queryServiceRoutes(search);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceRouteVo addServiceRoute(ServiceRouteVo route) {
        if (!StringUtils.hasText(route.getServiceId()) || !serviceRepository.existsById(route.getServiceId())) {
            throw new CommonResourceNotFoundException("所属服务不存在");
        }

        if (StringUtils.hasText(route.getRouteName()) &&
                serviceRouteRepository.existsByServiceIdAndRouteName(route.getServiceId(), route.getRouteName())) {
            throw new CommonConflictException("该服务下路由名称已存在");
        }

        route.setServiceRouteId(UuidUtil.get32UUID());
        ServiceRouteEntity entity = ServiceRouteMapper.INSTANCE.toEntity(route);
        if (!StringUtils.hasText(entity.getEnable())) {
            entity.setEnable("1");
        }

        ServiceRouteEntity saved = serviceRouteRepository.save(entity);
        return ServiceRouteMapper.INSTANCE.toVO(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveServiceRoute(ServiceRouteVo route) {
        ServiceRouteEntity entity = serviceRouteRepository.findById(route.getServiceRouteId())
                .orElseThrow(() -> new CommonResourceNotFoundException("服务路由不存在"));

        String serviceId = StringUtils.hasText(route.getServiceId()) ? route.getServiceId() : entity.getServiceId();
        if (!serviceRepository.existsById(serviceId)) {
            throw new CommonResourceNotFoundException("所属服务不存在");
        }

        if (StringUtils.hasText(route.getRouteName()) &&
                serviceRouteRepository.existsByServiceIdAndRouteNameAndServiceRouteIdNot(serviceId, route.getRouteName(), route.getServiceRouteId())) {
            throw new CommonConflictException("该服务下路由名称已存在");
        }

        ServiceRouteMapper.INSTANCE.updateEntity(route, entity);
        serviceRouteRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteServiceRoute(String id) {
        ServiceRouteEntity entity = serviceRouteRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("服务路由不存在"));

        serviceRouteRepository.delete(entity);
    }
}

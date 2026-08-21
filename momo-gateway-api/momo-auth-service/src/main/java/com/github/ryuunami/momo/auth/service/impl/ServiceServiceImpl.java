package com.github.ryuunami.momo.auth.service.impl;

import com.github.ryuunami.momo.auth.service.ServiceService;
import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.model.entity.ServiceEntity;
import com.github.ryuunami.momo.model.mapper.ServiceMapper;
import com.github.ryuunami.momo.model.repository.ServiceRepository;
import com.github.ryuunami.momo.model.repository.ServiceRouteRepository;
import com.github.ryuunami.momo.model.vo.ServiceVo;
import com.github.ryuunami.momo.model.vo.search.ServicePageSearch;
import com.github.ryuunami.momo.model.vo.search.ServiceSearch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 服务管理服务
 *
 * @author ryuunami
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceServiceImpl implements ServiceService {

    private final ServiceRepository serviceRepository;
    private final ServiceRouteRepository serviceRouteRepository;

    @Override
    public ServiceVo getServiceById(String id) {
        return serviceRepository.findById(id)
                .map(ServiceMapper.INSTANCE::toVO)
                .orElseThrow(() -> new CommonResourceNotFoundException("服务信息不存在"));
    }

    @Override
    public PagedModel<ServiceVo> getServicePage(ServicePageSearch search) {
        return serviceRepository.queryServicePage(search);
    }

    @Override
    public List<ServiceVo> getServices(ServiceSearch search) {
        return serviceRepository.queryServices(search);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceVo addService(ServiceVo service) {
        if (serviceRepository.existsByServiceName(service.getServiceName())) {
            throw new CommonConflictException("服务名称已存在");
        }

        service.setServiceId(UuidUtil.get32UUID());
        ServiceEntity entity = ServiceMapper.INSTANCE.toEntity(service);
        if (!StringUtils.hasText(entity.getEnable())) {
            entity.setEnable("1");
        }

        ServiceEntity saved = serviceRepository.save(entity);
        return ServiceMapper.INSTANCE.toVO(saved);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveService(ServiceVo service) {
        ServiceEntity entity = serviceRepository.findById(service.getServiceId())
                .orElseThrow(() -> new CommonResourceNotFoundException("服务信息不存在"));

        if (StringUtils.hasText(service.getServiceName()) &&
                serviceRepository.existsByServiceNameAndServiceIdNot(service.getServiceName(), service.getServiceId())) {
            throw new CommonConflictException("服务名称已被其他服务使用");
        }

        ServiceMapper.INSTANCE.updateEntity(service, entity);
        serviceRepository.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteService(String id) {
        ServiceEntity entity = serviceRepository.findById(id)
                .orElseThrow(() -> new CommonResourceNotFoundException("服务信息不存在"));

        if (serviceRouteRepository.existsByServiceId(entity.getServiceId())) {
            throw new CommonConflictException("服务下存在已配置的路由，无法删除");
        }

        serviceRepository.delete(entity);
    }
}

package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 业务系统服务路由 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceRouteMapper {

    ServiceRouteMapper INSTANCE = Mappers.getMapper(ServiceRouteMapper.class);

    ServiceRouteVo toVO(ServiceRouteEntity entity);

    ServiceRouteEntity toEntity(ServiceRouteVo vo);

    @Mapping(target = "serviceRouteId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ServiceRouteVo vo, @MappingTarget ServiceRouteEntity entity);

    List<ServiceRouteVo> toVOList(List<ServiceRouteEntity> entityList);

    List<ServiceRouteEntity> toEntityList(List<ServiceRouteVo> voList);
}

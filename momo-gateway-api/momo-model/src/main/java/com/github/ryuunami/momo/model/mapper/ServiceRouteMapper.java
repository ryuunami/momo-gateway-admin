package com.github.ryuunami.momo.model.mapper;

import com.github.ryuunami.momo.model.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.model.vo.ServiceRouteVo;
import org.mapstruct.Mapper;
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

    List<ServiceRouteVo> toVOList(List<ServiceRouteEntity> entityList);

    List<ServiceRouteEntity> toEntityList(List<ServiceRouteVo> voList);
}

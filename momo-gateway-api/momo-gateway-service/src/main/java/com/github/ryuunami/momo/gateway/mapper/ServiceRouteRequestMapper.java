package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteRequestEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteRequestVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 请求体转换 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceRouteRequestMapper {

    ServiceRouteRequestMapper INSTANCE = Mappers.getMapper(ServiceRouteRequestMapper.class);

    ServiceRouteRequestVo toVO(ServiceRouteRequestEntity entity);

    ServiceRouteRequestEntity toEntity(ServiceRouteRequestVo vo);

    @Mapping(target = "serviceRouteRequestId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ServiceRouteRequestVo vo, @MappingTarget ServiceRouteRequestEntity entity);

    List<ServiceRouteRequestVo> toVOList(List<ServiceRouteRequestEntity> entityList);

    List<ServiceRouteRequestEntity> toEntityList(List<ServiceRouteRequestVo> voList);
}

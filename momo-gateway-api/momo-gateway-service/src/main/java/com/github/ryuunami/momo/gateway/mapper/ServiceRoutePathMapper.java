package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.ServiceRoutePathEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceRoutePathVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 请求路径转换 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceRoutePathMapper {

    ServiceRoutePathMapper INSTANCE = Mappers.getMapper(ServiceRoutePathMapper.class);

    ServiceRoutePathVo toVO(ServiceRoutePathEntity entity);

    ServiceRoutePathEntity toEntity(ServiceRoutePathVo vo);

    @Mapping(target = "serviceRoutePathId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ServiceRoutePathVo vo, @MappingTarget ServiceRoutePathEntity entity);

    List<ServiceRoutePathVo> toVOList(List<ServiceRoutePathEntity> entityList);

    List<ServiceRoutePathEntity> toEntityList(List<ServiceRoutePathVo> voList);
}

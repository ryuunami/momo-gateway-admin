package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteParamEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteParamVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 请求参数转换 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceRouteParamMapper {

    ServiceRouteParamMapper INSTANCE = Mappers.getMapper(ServiceRouteParamMapper.class);

    ServiceRouteParamVo toVO(ServiceRouteParamEntity entity);

    ServiceRouteParamEntity toEntity(ServiceRouteParamVo vo);

    @Mapping(target = "serviceRouteParamId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ServiceRouteParamVo vo, @MappingTarget ServiceRouteParamEntity entity);

    List<ServiceRouteParamVo> toVOList(List<ServiceRouteParamEntity> entityList);

    List<ServiceRouteParamEntity> toEntityList(List<ServiceRouteParamVo> voList);
}

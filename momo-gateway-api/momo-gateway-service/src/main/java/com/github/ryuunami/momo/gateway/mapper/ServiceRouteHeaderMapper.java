package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteHeaderEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteHeaderVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 请求头增加 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceRouteHeaderMapper {

    ServiceRouteHeaderMapper INSTANCE = Mappers.getMapper(ServiceRouteHeaderMapper.class);

    ServiceRouteHeaderVo toVO(ServiceRouteHeaderEntity entity);

    ServiceRouteHeaderEntity toEntity(ServiceRouteHeaderVo vo);

    @Mapping(target = "serviceRouteHeaderId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ServiceRouteHeaderVo vo, @MappingTarget ServiceRouteHeaderEntity entity);

    List<ServiceRouteHeaderVo> toVOList(List<ServiceRouteHeaderEntity> entityList);

    List<ServiceRouteHeaderEntity> toEntityList(List<ServiceRouteHeaderVo> voList);
}

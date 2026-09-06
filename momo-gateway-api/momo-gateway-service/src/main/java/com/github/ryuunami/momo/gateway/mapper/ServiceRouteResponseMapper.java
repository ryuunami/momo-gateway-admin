package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteResponseEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteResponseVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 响应信息转换 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceRouteResponseMapper {

    ServiceRouteResponseMapper INSTANCE = Mappers.getMapper(ServiceRouteResponseMapper.class);

    ServiceRouteResponseVo toVO(ServiceRouteResponseEntity entity);

    ServiceRouteResponseEntity toEntity(ServiceRouteResponseVo vo);

    @Mapping(target = "serviceRouteResponseId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ServiceRouteResponseVo vo, @MappingTarget ServiceRouteResponseEntity entity);

    List<ServiceRouteResponseVo> toVOList(List<ServiceRouteResponseEntity> entityList);

    List<ServiceRouteResponseEntity> toEntityList(List<ServiceRouteResponseVo> voList);
}

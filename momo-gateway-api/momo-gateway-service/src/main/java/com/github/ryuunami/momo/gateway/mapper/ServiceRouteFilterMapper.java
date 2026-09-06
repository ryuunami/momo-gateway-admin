package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.ServiceRouteFilterEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteFilterVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 业务系统接口数据过滤 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceRouteFilterMapper {

    ServiceRouteFilterMapper INSTANCE = Mappers.getMapper(ServiceRouteFilterMapper.class);

    ServiceRouteFilterVo toVO(ServiceRouteFilterEntity entity);

    ServiceRouteFilterEntity toEntity(ServiceRouteFilterVo vo);

    @Mapping(target = "serviceRouteFilterId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ServiceRouteFilterVo vo, @MappingTarget ServiceRouteFilterEntity entity);

    List<ServiceRouteFilterVo> toVOList(List<ServiceRouteFilterEntity> entityList);

    List<ServiceRouteFilterEntity> toEntityList(List<ServiceRouteFilterVo> voList);
}

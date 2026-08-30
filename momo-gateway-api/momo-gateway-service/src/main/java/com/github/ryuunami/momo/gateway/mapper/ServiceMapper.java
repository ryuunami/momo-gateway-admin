package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.ServiceEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 业务系统服务信息 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ServiceMapper {

    ServiceMapper INSTANCE = Mappers.getMapper(ServiceMapper.class);

    ServiceVo toVO(ServiceEntity entity);

    ServiceEntity toEntity(ServiceVo vo);

    @Mapping(target = "serviceId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ServiceVo vo, @MappingTarget ServiceEntity entity);

    List<ServiceVo> toVOList(List<ServiceEntity> entityList);

    List<ServiceEntity> toEntityList(List<ServiceVo> voList);
}

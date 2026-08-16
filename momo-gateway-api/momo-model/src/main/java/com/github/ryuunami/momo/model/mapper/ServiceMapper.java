package com.github.ryuunami.momo.model.mapper;

import com.github.ryuunami.momo.model.entity.ServiceEntity;
import com.github.ryuunami.momo.model.vo.ServiceVo;
import org.mapstruct.Mapper;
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

    List<ServiceVo> toVOList(List<ServiceEntity> entityList);

    List<ServiceEntity> toEntityList(List<ServiceVo> voList);
}

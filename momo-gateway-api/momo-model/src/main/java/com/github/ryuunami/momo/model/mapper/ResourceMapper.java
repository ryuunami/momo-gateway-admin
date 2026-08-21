package com.github.ryuunami.momo.model.mapper;

import com.github.ryuunami.momo.model.entity.ResourceEntity;
import com.github.ryuunami.momo.model.vo.ResourceVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 业务系统资源 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ResourceMapper {

    ResourceMapper INSTANCE = Mappers.getMapper(ResourceMapper.class);

    ResourceVo toVO(ResourceEntity entity);

    ResourceEntity toEntity(ResourceVo vo);

    @Mapping(target = "resourceId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ResourceVo vo, @MappingTarget ResourceEntity entity);

    List<ResourceVo> toVOList(List<ResourceEntity> entityList);

    List<ResourceEntity> toEntityList(List<ResourceVo> voList);
}

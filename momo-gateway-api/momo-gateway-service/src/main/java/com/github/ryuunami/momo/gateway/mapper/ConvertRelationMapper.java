package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.ConvertRelationEntity;
import com.github.ryuunami.momo.gateway.vo.ConvertRelationVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * ID关联 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ConvertRelationMapper {

    ConvertRelationMapper INSTANCE = Mappers.getMapper(ConvertRelationMapper.class);

    ConvertRelationVo toVO(ConvertRelationEntity entity);

    ConvertRelationEntity toEntity(ConvertRelationVo vo);

    @Mapping(target = "convertRelationId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ConvertRelationVo vo, @MappingTarget ConvertRelationEntity entity);

    List<ConvertRelationVo> toVOList(List<ConvertRelationEntity> entityList);

    List<ConvertRelationEntity> toEntityList(List<ConvertRelationVo> voList);
}

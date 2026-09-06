package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
import com.github.ryuunami.momo.gateway.vo.FilterRelationVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 过滤用机构对应业务信息 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FilterRelationMapper {

    FilterRelationMapper INSTANCE = Mappers.getMapper(FilterRelationMapper.class);

    FilterRelationVo toVO(FilterRelationEntity entity);

    FilterRelationEntity toEntity(FilterRelationVo vo);

    @Mapping(target = "filterRelationId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(FilterRelationVo vo, @MappingTarget FilterRelationEntity entity);

    List<FilterRelationVo> toVOList(List<FilterRelationEntity> entityList);

    List<FilterRelationEntity> toEntityList(List<FilterRelationVo> voList);
}

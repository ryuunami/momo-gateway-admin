package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.FilterEntity;
import com.github.ryuunami.momo.gateway.vo.FilterVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 过滤配置信息 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = {FilterRelationMapper.class})
public interface FilterMapper {

    FilterMapper INSTANCE = Mappers.getMapper(FilterMapper.class);

    FilterVo toVO(FilterEntity entity);

    FilterEntity toEntity(FilterVo vo);

    @Mapping(target = "filterId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(FilterVo vo, @MappingTarget FilterEntity entity);

    List<FilterVo> toVOList(List<FilterEntity> entityList);

    List<FilterEntity> toEntityList(List<FilterVo> voList);
}

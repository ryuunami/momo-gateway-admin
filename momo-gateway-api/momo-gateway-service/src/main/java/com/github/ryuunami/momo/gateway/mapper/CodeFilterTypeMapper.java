package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.CodeFilterTypeEntity;
import com.github.ryuunami.momo.gateway.vo.CodeFilterTypeVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 机构对应类型代码表 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CodeFilterTypeMapper {

    CodeFilterTypeMapper INSTANCE = Mappers.getMapper(CodeFilterTypeMapper.class);

    CodeFilterTypeVo toVO(CodeFilterTypeEntity entity);

    CodeFilterTypeEntity toEntity(CodeFilterTypeVo vo);

    @Mapping(target = "filterTypeCode", ignore = true)
    void updateEntity(CodeFilterTypeVo vo, @MappingTarget CodeFilterTypeEntity entity);

    List<CodeFilterTypeVo> toVOList(List<CodeFilterTypeEntity> entityList);

    List<CodeFilterTypeEntity> toEntityList(List<CodeFilterTypeVo> voList);
}

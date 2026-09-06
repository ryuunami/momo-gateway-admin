package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.CodeConvertTypeEntity;
import com.github.ryuunami.momo.gateway.vo.CodeConvertTypeVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 转换类型码表 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CodeConvertTypeMapper {

    CodeConvertTypeMapper INSTANCE = Mappers.getMapper(CodeConvertTypeMapper.class);

    CodeConvertTypeVo toVO(CodeConvertTypeEntity entity);

    CodeConvertTypeEntity toEntity(CodeConvertTypeVo vo);

    @Mapping(target = "convertTypeCode", ignore = true)
    void updateEntity(CodeConvertTypeVo vo, @MappingTarget CodeConvertTypeEntity entity);

    List<CodeConvertTypeVo> toVOList(List<CodeConvertTypeEntity> entityList);

    List<CodeConvertTypeEntity> toEntityList(List<CodeConvertTypeVo> voList);
}

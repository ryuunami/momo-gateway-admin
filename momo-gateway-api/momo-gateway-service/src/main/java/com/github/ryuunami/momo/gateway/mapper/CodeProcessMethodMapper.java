package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.CodeProcessMethodEntity;
import com.github.ryuunami.momo.gateway.vo.CodeProcessMethodVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 代码表-无关联处理方式 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CodeProcessMethodMapper {

    CodeProcessMethodMapper INSTANCE = Mappers.getMapper(CodeProcessMethodMapper.class);

    CodeProcessMethodVo toVO(CodeProcessMethodEntity entity);

    CodeProcessMethodEntity toEntity(CodeProcessMethodVo vo);

    @Mapping(target = "processMethodCode", ignore = true)
    void updateEntity(CodeProcessMethodVo vo, @MappingTarget CodeProcessMethodEntity entity);

    List<CodeProcessMethodVo> toVOList(List<CodeProcessMethodEntity> entityList);

    List<CodeProcessMethodEntity> toEntityList(List<CodeProcessMethodVo> voList);
}

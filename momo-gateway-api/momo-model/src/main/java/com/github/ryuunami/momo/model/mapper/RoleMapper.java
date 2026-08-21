package com.github.ryuunami.momo.model.mapper;

import com.github.ryuunami.momo.model.entity.RoleEntity;
import com.github.ryuunami.momo.model.vo.RoleVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 角色 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RoleMapper {

    RoleMapper INSTANCE = Mappers.getMapper(RoleMapper.class);

    RoleVo toVO(RoleEntity entity);

    RoleEntity toEntity(RoleVo vo);

    @Mapping(target = "roleId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(RoleVo vo, @MappingTarget RoleEntity entity);

    List<RoleVo> toVOList(List<RoleEntity> entityList);

    List<RoleEntity> toEntityList(List<RoleVo> voList);
}

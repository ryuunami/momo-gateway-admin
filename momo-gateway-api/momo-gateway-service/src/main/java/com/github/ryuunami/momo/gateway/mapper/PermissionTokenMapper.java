package com.github.ryuunami.momo.gateway.mapper;

import com.github.ryuunami.momo.gateway.entity.PermissionTokenEntity;
import com.github.ryuunami.momo.gateway.vo.PermissionTokenVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 业务系统令牌信息 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PermissionTokenMapper {

    PermissionTokenMapper INSTANCE = Mappers.getMapper(PermissionTokenMapper.class);

    PermissionTokenVo toVO(PermissionTokenEntity entity);

    PermissionTokenEntity toEntity(PermissionTokenVo vo);

    @Mapping(target = "permissionTokenId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(PermissionTokenVo vo, @MappingTarget PermissionTokenEntity entity);

    List<PermissionTokenVo> toVOList(List<PermissionTokenEntity> entityList);

    List<PermissionTokenEntity> toEntityList(List<PermissionTokenVo> voList);
}

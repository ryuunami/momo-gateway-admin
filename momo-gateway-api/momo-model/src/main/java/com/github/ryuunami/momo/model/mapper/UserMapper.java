package com.github.ryuunami.momo.model.mapper;

import com.github.ryuunami.momo.model.entity.UserEntity;
import com.github.ryuunami.momo.model.vo.UserVo;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 用户 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    UserVo toVO(UserEntity entity);

    UserEntity toEntity(UserVo vo);

    List<UserVo> toVOList(List<UserEntity> entityList);

    List<UserEntity> toEntityList(List<UserVo> voList);
}

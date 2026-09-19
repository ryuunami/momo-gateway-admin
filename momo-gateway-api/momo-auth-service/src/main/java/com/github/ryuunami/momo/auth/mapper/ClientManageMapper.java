package com.github.ryuunami.momo.auth.mapper;

import com.github.ryuunami.momo.auth.entity.ClientManageEntity;
import com.github.ryuunami.momo.auth.vo.ClientManageVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 客户端管理 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ClientManageMapper {

    ClientManageMapper INSTANCE = Mappers.getMapper(ClientManageMapper.class);

    ClientManageVo toVO(ClientManageEntity entity);

    ClientManageEntity toEntity(ClientManageVo vo);

    @Mapping(target = "clientManageId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ClientManageVo vo, @MappingTarget ClientManageEntity entity);

    List<ClientManageVo> toVOList(List<ClientManageEntity> entityList);

    List<ClientManageEntity> toEntityList(List<ClientManageVo> voList);
}

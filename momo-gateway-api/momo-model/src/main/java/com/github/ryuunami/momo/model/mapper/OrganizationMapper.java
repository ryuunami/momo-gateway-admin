package com.github.ryuunami.momo.model.mapper;

import com.github.ryuunami.momo.model.entity.OrganizationEntity;
import com.github.ryuunami.momo.model.vo.OrganizationVo;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 机构 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrganizationMapper {

    OrganizationMapper INSTANCE = Mappers.getMapper(OrganizationMapper.class);

    OrganizationVo toVO(OrganizationEntity entity);

    OrganizationEntity toEntity(OrganizationVo vo);

    List<OrganizationVo> toVOList(List<OrganizationEntity> entityList);

    List<OrganizationEntity> toEntityList(List<OrganizationVo> voList);
}

package com.github.ryuunami.momo.task.mapper;

import com.github.ryuunami.momo.task.entity.ScheduledEtlDb;
import com.github.ryuunami.momo.task.vo.ScheduledEtlDbVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 数据 ETL 用数据库 MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ScheduledEtlDbMapper {

    ScheduledEtlDbMapper INSTANCE = Mappers.getMapper(ScheduledEtlDbMapper.class);

    ScheduledEtlDbVo toVO(ScheduledEtlDb entity);

    ScheduledEtlDb toEntity(ScheduledEtlDbVo vo);

    @Mapping(target = "convertDbId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ScheduledEtlDbVo vo, @MappingTarget ScheduledEtlDb entity);

    List<ScheduledEtlDbVo> toVOList(List<ScheduledEtlDb> entityList);

    List<ScheduledEtlDb> toEntityList(List<ScheduledEtlDbVo> voList);

}

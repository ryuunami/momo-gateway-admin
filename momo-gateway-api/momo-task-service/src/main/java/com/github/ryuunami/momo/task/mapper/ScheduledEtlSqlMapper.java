package com.github.ryuunami.momo.task.mapper;

import com.github.ryuunami.momo.task.entity.ScheduledEtlSql;
import com.github.ryuunami.momo.task.vo.ScheduledEtlSqlVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 数据 ETL 用 SQL MapStruct 映射器
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ScheduledEtlSqlMapper {

    ScheduledEtlSqlMapper INSTANCE = Mappers.getMapper(ScheduledEtlSqlMapper.class);

    ScheduledEtlSqlVo toVO(ScheduledEtlSql entity);

    ScheduledEtlSql toEntity(ScheduledEtlSqlVo vo);

    @Mapping(target = "convertSqlId", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    void updateEntity(ScheduledEtlSqlVo vo, @MappingTarget ScheduledEtlSql entity);

    List<ScheduledEtlSqlVo> toVOList(List<ScheduledEtlSql> entityList);

    List<ScheduledEtlSql> toEntityList(List<ScheduledEtlSqlVo> voList);

}

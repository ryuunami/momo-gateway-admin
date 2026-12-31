package com.github.ryuunami.momo.task.repository.executor.impl;

import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.task.entity.QScheduledEtlSql;
import com.github.ryuunami.momo.task.entity.ScheduledEtlSql;
import com.github.ryuunami.momo.task.mapper.ScheduledEtlSqlMapper;
import com.github.ryuunami.momo.task.repository.executor.ScheduledEtlSqlExecutor;
import com.github.ryuunami.momo.task.vo.ScheduledEtlSqlVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlSqlSearch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 数据 ETL 用 SQL Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ScheduledEtlSqlExecutorImpl implements ScheduledEtlSqlExecutor {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public PagedModel<ScheduledEtlSqlVo> queryScheduledEtlSqlPage(ScheduledEtlSqlPageSearch search) {
        QScheduledEtlSql sql = QScheduledEtlSql.scheduledEtlSql;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getConvertSqlId())) {
                where.and(sql.convertSqlId.contains(search.getConvertSqlId()));
            }
            if (StringUtils.hasText(search.getConvertSqlName())) {
                where.and(sql.convertSqlName.contains(search.getConvertSqlName()));
            }
            if (StringUtils.hasText(search.getSourceDb())) {
                where.and(sql.sourceDb.eq(search.getSourceDb()));
            }
            if (StringUtils.hasText(search.getTargetDb())) {
                where.and(sql.targetDb.eq(search.getTargetDb()));
            }
            if (StringUtils.hasText(search.getTargetTable())) {
                where.and(sql.targetTable.contains(search.getTargetTable()));
            }
            if (search.getGroupId() != null) {
                where.and(sql.groupId.eq(search.getGroupId()));
            }
        }

        Long total = jpaQueryFactory
                .select(sql.count())
                .from(sql)
                .where(where)
                .fetchOne();
        long totalElements = total != null ? total : 0L;

        if (totalElements == 0) {
            return PageHelper.of(List.of(), search.getNumber(), search.getSize(), 0L);
        }

        List<ScheduledEtlSql> entities = jpaQueryFactory
                .selectFrom(sql)
                .where(where)
                .orderBy(sql.createTime.desc().nullsLast())
                .offset(search.getOffset())
                .limit(search.getSize())
                .fetch();

        List<ScheduledEtlSqlVo> voList = ScheduledEtlSqlMapper.INSTANCE.toVOList(entities);
        return PageHelper.of(voList, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public List<ScheduledEtlSqlVo> queryScheduledEtlSqls(ScheduledEtlSqlSearch search) {
        QScheduledEtlSql sql = QScheduledEtlSql.scheduledEtlSql;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getConvertSqlId())) {
                where.and(sql.convertSqlId.contains(search.getConvertSqlId()));
            }
            if (StringUtils.hasText(search.getConvertSqlName())) {
                where.and(sql.convertSqlName.contains(search.getConvertSqlName()));
            }
            if (StringUtils.hasText(search.getSourceDb())) {
                where.and(sql.sourceDb.eq(search.getSourceDb()));
            }
            if (StringUtils.hasText(search.getTargetDb())) {
                where.and(sql.targetDb.eq(search.getTargetDb()));
            }
            if (StringUtils.hasText(search.getTargetTable())) {
                where.and(sql.targetTable.contains(search.getTargetTable()));
            }
            if (search.getGroupId() != null) {
                where.and(sql.groupId.eq(search.getGroupId()));
            }
        }

        List<ScheduledEtlSql> entities = jpaQueryFactory
                .selectFrom(sql)
                .where(where)
                .orderBy(sql.createTime.desc().nullsLast())
                .fetch();

        return ScheduledEtlSqlMapper.INSTANCE.toVOList(entities);
    }

}

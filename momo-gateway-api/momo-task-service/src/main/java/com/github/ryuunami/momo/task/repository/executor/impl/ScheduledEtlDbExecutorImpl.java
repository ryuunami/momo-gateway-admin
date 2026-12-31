package com.github.ryuunami.momo.task.repository.executor.impl;

import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.task.entity.QScheduledEtlDb;
import com.github.ryuunami.momo.task.entity.ScheduledEtlDb;
import com.github.ryuunami.momo.task.mapper.ScheduledEtlDbMapper;
import com.github.ryuunami.momo.task.repository.executor.ScheduledEtlDbExecutor;
import com.github.ryuunami.momo.task.vo.ScheduledEtlDbVo;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbPageSearch;
import com.github.ryuunami.momo.task.vo.search.ScheduledEtlDbSearch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 数据 ETL 用数据库 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ScheduledEtlDbExecutorImpl implements ScheduledEtlDbExecutor {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public PagedModel<ScheduledEtlDbVo> queryScheduledEtlDbPage(ScheduledEtlDbPageSearch search) {
        QScheduledEtlDb db = QScheduledEtlDb.scheduledEtlDb;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getConvertDbId())) {
                where.and(db.convertDbId.contains(search.getConvertDbId()));
            }
            if (StringUtils.hasText(search.getDbDescribe())) {
                where.and(db.dbDescribe.contains(search.getDbDescribe()));
            }
            if (StringUtils.hasText(search.getDbType())) {
                where.and(db.dbType.eq(search.getDbType()));
            }
            if (StringUtils.hasText(search.getDbName())) {
                where.and(db.dbName.contains(search.getDbName()));
            }
        }

        Long total = jpaQueryFactory
                .select(db.count())
                .from(db)
                .where(where)
                .fetchOne();
        long totalElements = total != null ? total : 0L;

        if (totalElements == 0) {
            return PageHelper.of(List.of(), search.getNumber(), search.getSize(), 0L);
        }

        List<ScheduledEtlDb> entities = jpaQueryFactory
                .selectFrom(db)
                .where(where)
                .orderBy(db.createTime.desc().nullsLast())
                .offset(search.getOffset())
                .limit(search.getSize())
                .fetch();

        List<ScheduledEtlDbVo> voList = ScheduledEtlDbMapper.INSTANCE.toVOList(entities);
        return PageHelper.of(voList, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public List<ScheduledEtlDbVo> queryScheduledEtlDbs(ScheduledEtlDbSearch search) {
        QScheduledEtlDb db = QScheduledEtlDb.scheduledEtlDb;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getConvertDbId())) {
                where.and(db.convertDbId.contains(search.getConvertDbId()));
            }
            if (StringUtils.hasText(search.getDbDescribe())) {
                where.and(db.dbDescribe.contains(search.getDbDescribe()));
            }
            if (StringUtils.hasText(search.getDbType())) {
                where.and(db.dbType.eq(search.getDbType()));
            }
            if (StringUtils.hasText(search.getDbName())) {
                where.and(db.dbName.contains(search.getDbName()));
            }
        }

        List<ScheduledEtlDb> entities = jpaQueryFactory
                .selectFrom(db)
                .where(where)
                .orderBy(db.createTime.desc().nullsLast())
                .fetch();

        return ScheduledEtlDbMapper.INSTANCE.toVOList(entities);
    }

    @Override
    public List<ScheduledEtlDbVo> queryScheduledEtlDbOptions() {
        QScheduledEtlDb db = QScheduledEtlDb.scheduledEtlDb;
        return jpaQueryFactory
                .select(db.convertDbId, db.dbDescribe, db.dbName)
                .from(db)
                .orderBy(db.createTime.desc().nullsLast())
                .fetch()
                .stream()
                .map(tuple -> {
                    ScheduledEtlDbVo vo = new ScheduledEtlDbVo();
                    vo.setConvertDbId(tuple.get(db.convertDbId));
                    String describe = tuple.get(db.dbDescribe);
                    String name = tuple.get(db.dbName);
                    if (StringUtils.hasText(describe) && StringUtils.hasText(name)) {
                        vo.setDbDescribe(describe + "(" + name + ")");
                    } else if (StringUtils.hasText(describe)) {
                        vo.setDbDescribe(describe);
                    } else {
                        vo.setDbDescribe(name);
                    }
                    return vo;
                })
                .toList();
    }

}

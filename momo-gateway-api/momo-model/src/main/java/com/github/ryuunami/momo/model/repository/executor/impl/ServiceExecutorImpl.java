package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.QServiceEntity;
import com.github.ryuunami.momo.model.entity.ServiceEntity;
import com.github.ryuunami.momo.model.mapper.ServiceMapper;
import com.github.ryuunami.momo.model.repository.executor.ServiceExecutor;
import com.github.ryuunami.momo.model.utils.PageHelper;
import com.github.ryuunami.momo.model.vo.ServiceVo;
import com.github.ryuunami.momo.model.vo.search.ServicePageSearch;
import com.github.ryuunami.momo.model.vo.search.ServiceSearch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 业务系统服务信息 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ServiceExecutorImpl implements ServiceExecutor {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public PagedModel<ServiceVo> queryServicePage(ServicePageSearch search) {
        QServiceEntity service = QServiceEntity.serviceEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (StringUtils.hasText(search.getServiceName())) {
            where.and(service.serviceName.contains(search.getServiceName()));
        }

        Long total = jpaQueryFactory
                .select(service.count())
                .from(service)
                .where(where)
                .fetchOne();
        long totalElements = total != null ? total : 0L;

        if (totalElements == 0) {
            return PageHelper.of(List.of(), search.getNumber(), search.getSize(), 0L);
        }

        List<ServiceEntity> entities = jpaQueryFactory
                .selectFrom(service)
                .where(where)
                .orderBy(service.createTime.desc().nullsLast())
                .offset(search.getOffset())
                .limit(search.getSize())
                .fetch();

        List<ServiceVo> voList = ServiceMapper.INSTANCE.toVOList(entities);
        return PageHelper.of(voList, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public List<ServiceVo> queryServices(ServiceSearch search) {
        QServiceEntity service = QServiceEntity.serviceEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getServiceName())) {
                where.and(service.serviceName.contains(search.getServiceName()));
            }
        }

        List<ServiceEntity> entities = jpaQueryFactory
                .selectFrom(service)
                .where(where)
                .orderBy(service.createTime.desc().nullsLast())
                .fetch();

        return ServiceMapper.INSTANCE.toVOList(entities);
    }
}

package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.QServiceRouteEntity;
import com.github.ryuunami.momo.model.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.model.mapper.ServiceRouteMapper;
import com.github.ryuunami.momo.model.repository.executor.ServiceRouteExecutor;
import com.github.ryuunami.momo.model.utils.PageHelper;
import com.github.ryuunami.momo.model.vo.ServiceRouteVo;
import com.github.ryuunami.momo.model.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.model.vo.search.ServiceRouteSearch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 业务系统服务路由 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ServiceRouteExecutorImpl implements ServiceRouteExecutor {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public PagedModel<ServiceRouteVo> queryServiceRoutePage(ServiceRoutePageSearch search) {
        QServiceRouteEntity serviceRoute = QServiceRouteEntity.serviceRouteEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (StringUtils.hasText(search.getServiceId())) {
            where.and(serviceRoute.serviceId.eq(search.getServiceId()));
        }
        if (StringUtils.hasText(search.getRouteName())) {
            where.and(serviceRoute.routeName.contains(search.getRouteName()));
        }

        Long total = jpaQueryFactory
                .select(serviceRoute.count())
                .from(serviceRoute)
                .where(where)
                .fetchOne();
        long totalElements = total != null ? total : 0L;

        if (totalElements == 0) {
            return PageHelper.of(List.of(), search.getNumber(), search.getSize(), 0L);
        }

        List<ServiceRouteEntity> entities = jpaQueryFactory
                .selectFrom(serviceRoute)
                .where(where)
                .orderBy(serviceRoute.orderNum.asc().nullsLast(), serviceRoute.createTime.desc().nullsLast())
                .offset(search.getOffset())
                .limit(search.getSize())
                .fetch();

        List<ServiceRouteVo> voList = ServiceRouteMapper.INSTANCE.toVOList(entities);
        return PageHelper.of(voList, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public List<ServiceRouteVo> queryServiceRoutes(ServiceRouteSearch search) {
        QServiceRouteEntity serviceRoute = QServiceRouteEntity.serviceRouteEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getServiceId())) {
                where.and(serviceRoute.serviceId.eq(search.getServiceId()));
            }
            if (StringUtils.hasText(search.getRouteName())) {
                where.and(serviceRoute.routeName.contains(search.getRouteName()));
            }
        }

        List<ServiceRouteEntity> entities = jpaQueryFactory
                .selectFrom(serviceRoute)
                .where(where)
                .orderBy(serviceRoute.orderNum.asc().nullsLast(), serviceRoute.createTime.desc().nullsLast())
                .fetch();

        return ServiceRouteMapper.INSTANCE.toVOList(entities);
    }
}

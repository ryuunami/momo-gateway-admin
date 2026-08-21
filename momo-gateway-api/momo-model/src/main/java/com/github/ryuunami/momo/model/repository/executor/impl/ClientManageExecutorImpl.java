package com.github.ryuunami.momo.model.repository.executor.impl;

import com.github.ryuunami.momo.model.entity.ClientManageEntity;
import com.github.ryuunami.momo.model.entity.QClientManageEntity;
import com.github.ryuunami.momo.model.mapper.ClientManageMapper;
import com.github.ryuunami.momo.model.repository.executor.ClientManageExecutor;
import com.github.ryuunami.momo.model.utils.PageHelper;
import com.github.ryuunami.momo.model.vo.ClientManageVo;
import com.github.ryuunami.momo.model.vo.search.ClientManagePageSearch;
import com.github.ryuunami.momo.model.vo.search.ClientManageSearch;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 客户端管理 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ClientManageExecutorImpl implements ClientManageExecutor {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public PagedModel<ClientManageVo> queryClientManagePage(ClientManagePageSearch search) {
        QClientManageEntity clientManage = QClientManageEntity.clientManageEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (StringUtils.hasText(search.getClientId())) {
            where.and(clientManage.clientId.contains(search.getClientId()));
        }
        if (StringUtils.hasText(search.getClientName())) {
            where.and(clientManage.clientName.contains(search.getClientName()));
        }

        Long total = jpaQueryFactory
                .select(clientManage.count())
                .from(clientManage)
                .where(where)
                .fetchOne();
        long totalElements = total != null ? total : 0L;

        if (totalElements == 0) {
            return PageHelper.of(List.of(), search.getNumber(), search.getSize(), 0L);
        }

        List<ClientManageEntity> entities = jpaQueryFactory
                .selectFrom(clientManage)
                .where(where)
                .orderBy(clientManage.createTime.desc().nullsLast())
                .offset(search.getOffset())
                .limit(search.getSize())
                .fetch();

        List<ClientManageVo> voList = ClientManageMapper.INSTANCE.toVOList(entities);
        return PageHelper.of(voList, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public List<ClientManageVo> queryClientManages(ClientManageSearch search) {
        QClientManageEntity clientManage = QClientManageEntity.clientManageEntity;
        BooleanBuilder where = new BooleanBuilder();

        if (search != null) {
            if (StringUtils.hasText(search.getClientId())) {
                where.and(clientManage.clientId.contains(search.getClientId()));
            }
            if (StringUtils.hasText(search.getClientName())) {
                where.and(clientManage.clientName.contains(search.getClientName()));
            }
        }

        List<ClientManageEntity> entities = jpaQueryFactory
                .selectFrom(clientManage)
                .where(where)
                .orderBy(clientManage.createTime.desc().nullsLast())
                .fetch();

        return ClientManageMapper.INSTANCE.toVOList(entities);
    }
}

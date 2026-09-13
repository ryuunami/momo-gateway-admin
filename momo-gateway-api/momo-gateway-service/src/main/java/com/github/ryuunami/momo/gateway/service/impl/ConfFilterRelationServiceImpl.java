package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.gateway.mapper.FilterRelationMapper;
import com.github.ryuunami.momo.gateway.repository.FilterRelationRepository;
import com.github.ryuunami.momo.gateway.service.ConfFilterRelationService;
import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.vo.FilterRelationOrgVo;
import com.github.ryuunami.momo.gateway.vo.FilterRelationVo;
import com.github.ryuunami.momo.gateway.vo.ServiceRouteVo;
import com.github.ryuunami.momo.gateway.vo.search.FilterRelationPageSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 过滤关系服务实现类
 *
 * @author ryuunami
 */
@Service
@RequiredArgsConstructor
public class ConfFilterRelationServiceImpl implements ConfFilterRelationService {

    private final FilterRelationRepository filterRelationRepository;
    private final GatewayCacheService gatewayCacheService;

    @Override
    public Mono<FilterRelationVo> findFilterRelationById(String filterRelationId) {
        return filterRelationRepository.findById(filterRelationId)
                .flatMap(relation -> Mono.just(
                        FilterRelationMapper.INSTANCE.toVO(relation)
                )).switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到过滤关联信息")));
    }

    @Override
    public Mono<PagedModel<FilterRelationVo>> findFilterRelationAndPager(FilterRelationPageSearch search) {
        return filterRelationRepository.pagedFilterRelation(search)
                .map(relationPage -> {
                    List<FilterRelationVo> relationVos =
                            FilterRelationMapper.INSTANCE.toVOList(relationPage.getContent());
                    return PageHelper.of(relationVos,
                            search.getNumber(),
                            search.getSize(), relationPage.getMetadata().totalElements());
                });
    }

    @Override
    public Mono<FilterRelationVo> addFilterRelation(FilterRelationVo filterRelationVo) throws CommonBadRequestException {
        return null;
    }

    @Override
    public Mono<Void> updateOrganFilterRelation(FilterRelationOrgVo relations) throws CommonBadRequestException {
        return null;
    }

    @Override
    public Mono<FilterRelationVo> saveFilterRelation(FilterRelationVo filterRelationVo) throws CommonBadRequestException {
        return null;
    }

    @Override
    public Mono<Void> deleteFilterRelation(String filterRelationId) {
        return null;
    }

    @Override
    public Mono<FilterRelationVo> updateFilterRelationEnable(String filterRelationId, String enable) {
        return null;
    }
}

package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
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
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
        return filterRelationRepository.existsByOrgIdAndFilterTypeAndRelationId(
                        filterRelationVo.getOrgId(), filterRelationVo.getFilterType(), filterRelationVo.getRelationId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonBadRequestException("该过滤关系已存在"));
                    } else {
                        filterRelationVo.setFilterRelationId(UuidUtil.get32UUID());
                        FilterRelationEntity relation
                                = FilterRelationMapper.INSTANCE.toEntity(filterRelationVo);
                        relation.setCreateTime(LocalDateTime.now());
                        return filterRelationRepository.insert(relation).then(Mono.just(filterRelationVo));
                    }
                });
    }

    @Override
    public Mono<Void> updateOrgFilterRelation(FilterRelationOrgVo relations) throws CommonBadRequestException {
        return filterRelationRepository.deleteByOrgIdAndFilterType(relations.getOrgId(), relations.getFilterType())
                .then(
                        Mono.fromCallable(() -> {
                                    List<FilterRelationEntity> deFilterRelations = new ArrayList<>();
                                    relations.getRelationIds().forEach(relationId -> {
                                        FilterRelationEntity relation = FilterRelationEntity.builder()
                                                .filterRelationId(UuidUtil.get32UUID())
                                                .orgId(relations.getOrgId())
                                                .filterType(relations.getFilterType())
                                                .relationId(relationId)
                                                .enable("1")
                                                .createTime(LocalDateTime.now())
                                                .build();
                                        deFilterRelations.add(relation);
                                    });
                                    return deFilterRelations;

                                }).flatMapMany(filterRelations -> {
                                    // 将List转换为Flux，然后对每个元素执行insert操作
                                    return Flux.fromIterable(filterRelations)
                                            .flatMap(filterRelationRepository::insert);
                                }).then()
                );
    }

    @Override
    public Mono<FilterRelationVo> saveFilterRelation(FilterRelationVo filterRelationVo) throws CommonBadRequestException {
        return filterRelationRepository.findById(filterRelationVo.getFilterRelationId())
                .flatMap(relation ->
                        filterRelationRepository
                                .existsByOrgIdAndFilterTypeAndRelationIdAndFilterRelationIdNot(
                                        filterRelationVo.getOrgId(),
                                        filterRelationVo.getFilterType(),
                                        filterRelationVo.getRelationId(),
                                        filterRelationVo.getFilterRelationId()
                                ).flatMap(exists -> {
                                    if (exists) {
                                        return Mono.error(new CommonBadRequestException("该过滤关系已存在"));
                                    } else {
                                        FilterRelationMapper.INSTANCE.updateEntity(filterRelationVo, relation);
                                        return filterRelationRepository.save(relation).flatMap(
                                                __ -> Mono.just(filterRelationVo));
                                    }
                                })
                ).switchIfEmpty(Mono.error(new CommonBadRequestException("未找到该过滤关系")));
    }

    @Override
    public Mono<Void> deleteFilterRelation(String filterRelationId) {
        return filterRelationRepository.deleteById(filterRelationId);
    }

    @Override
    public Mono<FilterRelationVo> updateFilterRelationEnable(String filterRelationId, String enable) {
        if (!StringUtils.hasText(enable) || !List.of("0", "1").contains(enable)) {
            throw new CommonBadRequestException("enable参数错误");
        }
        return filterRelationRepository.findById(filterRelationId)
                .flatMap(relation -> {
                    relation.setEnable(enable);
                    FilterRelationVo relationVo =
                            FilterRelationMapper.INSTANCE.toVO(relation);
                    return filterRelationRepository.save(relation).flatMap(
                            __ -> Mono.just(relationVo));
                }).switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到该过滤关系")));
    }
}

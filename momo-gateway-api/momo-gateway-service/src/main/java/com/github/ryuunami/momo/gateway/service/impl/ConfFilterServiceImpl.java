package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.gateway.entity.FilterEntity;
import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
import com.github.ryuunami.momo.gateway.mapper.FilterMapper;
import com.github.ryuunami.momo.gateway.mapper.FilterRelationMapper;
import com.github.ryuunami.momo.gateway.repository.FilterRelationRepository;
import com.github.ryuunami.momo.gateway.repository.FilterRepository;
import com.github.ryuunami.momo.gateway.service.ConfFilterService;
import com.github.ryuunami.momo.gateway.vo.FilterRelationOrgVo;
import com.github.ryuunami.momo.gateway.vo.FilterRelationVo;
import com.github.ryuunami.momo.gateway.vo.FilterVo;
import com.github.ryuunami.momo.gateway.vo.search.FilterPageSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 过滤配置服务实现类
 *
 * @author ryuunami
 */
@Service
@RequiredArgsConstructor
public class ConfFilterServiceImpl implements ConfFilterService {

    private final FilterRepository filterRepository;
    private final FilterRelationRepository filterRelationRepository;

    @Override
    public Mono<FilterVo> findFilterById(String filterId) {
        return filterRepository.findById(filterId)
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到过滤配置信息")))
                .flatMap(entity -> {
                    FilterVo filterVo = FilterMapper.INSTANCE.toVO(entity);
                    return filterRelationRepository.findByFilterId(filterId)
                            .collectList()
                            .map(relationEntities -> {
                                filterVo.setRelations(FilterRelationMapper.INSTANCE.toVOList(relationEntities));
                                return filterVo;
                            });
                });
    }

    @Override
    public Mono<PagedModel<FilterVo>> findFilterAndPager(FilterPageSearch search) {
        return filterRepository.pagedFilter(search)
                .flatMap(filterPage -> {
                    List<FilterEntity> entities = filterPage.getContent();
                    if (entities.isEmpty()) {
                        return Mono.just(PageHelper.of(Collections.emptyList(),
                                search.getNumber(),
                                search.getSize(),
                                filterPage.getMetadata().totalElements()));
                    }
                    List<String> filterIds = entities.stream()
                            .map(FilterEntity::getFilterId)
                            .toList();
                    return filterRelationRepository.findByFilterIdIn(filterIds)
                            .collectList()
                            .map(allRelations -> {
                                Map<String, List<FilterRelationEntity>> relationGroup = allRelations.stream()
                                        .collect(Collectors.groupingBy(FilterRelationEntity::getFilterId));
                                List<FilterVo> voList = entities.stream().map(entity -> {
                                    FilterVo vo = FilterMapper.INSTANCE.toVO(entity);
                                    List<FilterRelationEntity> relations =
                                            relationGroup.getOrDefault(entity.getFilterId(), Collections.emptyList());
                                    vo.setRelations(FilterRelationMapper.INSTANCE.toVOList(relations));
                                    return vo;
                                }).toList();
                                return PageHelper.of(voList,
                                        search.getNumber(),
                                        search.getSize(),
                                        filterPage.getMetadata().totalElements());
                            });
                });
    }

    @Override
    @Transactional
    public Mono<FilterVo> addFilter(FilterVo filterVo) throws CommonBadRequestException {
        return filterRepository.existsByOrgIdAndFilterType(filterVo.getOrgId(), filterVo.getFilterType())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonBadRequestException("该机构和类型的过滤配置已存在"));
                    }
                    String filterId = UuidUtil.get32UUID();
                    filterVo.setFilterId(filterId);
                    if (!StringUtils.hasText(filterVo.getEnable())) {
                        filterVo.setEnable("1");
                    }
                    FilterEntity filterEntity = FilterMapper.INSTANCE.toEntity(filterVo);
                    filterEntity.setCreateTime(LocalDateTime.now());

                    List<FilterRelationVo> relations = filterVo.getRelations();
                    List<FilterRelationEntity> relationEntities = new ArrayList<>();
                    if (relations != null && !relations.isEmpty()) {
                        for (FilterRelationVo relationVo : relations) {
                            relationVo.setFilterRelationId(UuidUtil.get32UUID());
                            relationVo.setFilterId(filterId);
                            relationEntities.add(FilterRelationMapper.INSTANCE.toEntity(relationVo));
                        }
                    }

                    return filterRepository.insert(filterEntity)
                            .then(relationEntities.isEmpty()
                                    ? Mono.empty()
                                    : filterRelationRepository.saveAll(relationEntities).then())
                            .thenReturn(filterVo);
                });
    }

    @Override
    @Transactional
    public Mono<Void> updateOrgFilterRelation(FilterRelationOrgVo relations) throws CommonBadRequestException {
        return filterRepository.findByOrgIdAndFilterType(relations.getOrgId(), relations.getFilterType())
                .switchIfEmpty(Mono.defer(() -> {
                    FilterEntity newFilter = FilterEntity.builder()
                            .filterId(UuidUtil.get32UUID())
                            .orgId(relations.getOrgId())
                            .filterType(relations.getFilterType())
                            .enable("1")
                            .createTime(LocalDateTime.now())
                            .build();
                    return filterRepository.insert(newFilter);
                }))
                .flatMap(filterEntity -> {
                    String filterId = filterEntity.getFilterId();
                    return filterRelationRepository.deleteByFilterId(filterId)
                            .then(Mono.defer(() -> {
                                List<String> relationIds = relations.getRelationIds();
                                if (relationIds == null || relationIds.isEmpty()) {
                                    return Mono.empty();
                                }
                                List<FilterRelationEntity> relationEntities = relationIds.stream()
                                        .map(relationId -> FilterRelationEntity.builder()
                                                .filterRelationId(UuidUtil.get32UUID())
                                                .filterId(filterId)
                                                .relationId(relationId)
                                                .build())
                                        .toList();
                                return filterRelationRepository.saveAll(relationEntities).then();
                            }));
                });
    }

    @Override
    @Transactional
    public Mono<FilterVo> saveFilter(FilterVo filterVo) throws CommonBadRequestException {
        return filterRepository.findById(filterVo.getFilterId())
                .switchIfEmpty(Mono.error(new CommonBadRequestException("未找到该过滤配置")))
                .flatMap(entity -> filterRepository.existsByOrgIdAndFilterTypeAndFilterIdNot(
                        filterVo.getOrgId(),
                        filterVo.getFilterType(),
                        filterVo.getFilterId()
                ).flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonBadRequestException("该机构和类型的过滤配置已存在"));
                    }
                    FilterMapper.INSTANCE.updateEntity(filterVo, entity);
                    entity.setUpdateTime(LocalDateTime.now());

                    List<FilterRelationVo> relationVos = filterVo.getRelations();
                    List<FilterRelationEntity> newRelationEntities = new ArrayList<>();
                    if (relationVos != null && !relationVos.isEmpty()) {
                        for (FilterRelationVo rVo : relationVos) {
                            if (!StringUtils.hasText(rVo.getFilterRelationId())) {
                                rVo.setFilterRelationId(UuidUtil.get32UUID());
                            }
                            rVo.setFilterId(entity.getFilterId());
                            newRelationEntities.add(FilterRelationMapper.INSTANCE.toEntity(rVo));
                        }
                    }

                    return filterRepository.save(entity)
                            .then(filterRelationRepository.deleteByFilterId(entity.getFilterId()))
                            .then(newRelationEntities.isEmpty()
                                    ? Mono.empty()
                                    : filterRelationRepository.saveAll(newRelationEntities).then())
                            .thenReturn(filterVo);
                }));
    }

    @Override
    @Transactional
    public Mono<Void> deleteFilter(String filterId) {
        return filterRelationRepository.deleteByFilterId(filterId)
                .then(filterRepository.deleteById(filterId));
    }

    @Override
    @Transactional
    public Mono<FilterVo> updateFilterEnable(String filterId, String enable) {
        if (!StringUtils.hasText(enable) || !List.of("0", "1").contains(enable)) {
            return Mono.error(new CommonBadRequestException("enable参数错误"));
        }
        return filterRepository.findById(filterId)
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到该过滤配置")))
                .flatMap(entity -> {
                    entity.setEnable(enable);
                    entity.setUpdateTime(LocalDateTime.now());
                    return filterRepository.save(entity)
                            .flatMap(__ -> findFilterById(filterId));
                });
    }

    @Override
    public Mono<List<FilterRelationVo>> findRelationsByFilterId(String filterId) {
        return filterRelationRepository.findByFilterId(filterId)
                .collectList()
                .map(FilterRelationMapper.INSTANCE::toVOList);
    }

    @Override
    @Transactional
    public Mono<FilterRelationVo> addFilterRelation(String filterId, FilterRelationVo relationVo) throws CommonBadRequestException {
        if (!StringUtils.hasText(relationVo.getRelationId())) {
            return Mono.error(new CommonBadRequestException("关联ID不能为空"));
        }
        return filterRepository.findById(filterId)
                .switchIfEmpty(Mono.error(new CommonBadRequestException("未找到对应的过滤配置")))
                .flatMap(filterEntity -> filterRelationRepository.existsByFilterIdAndRelationId(filterId, relationVo.getRelationId())
                        .flatMap(exists -> {
                            if (exists) {
                                return Mono.error(new CommonBadRequestException("该关联ID已存在"));
                            }
                            relationVo.setFilterRelationId(UuidUtil.get32UUID());
                            relationVo.setFilterId(filterId);
                            FilterRelationEntity entity = FilterRelationMapper.INSTANCE.toEntity(relationVo);
                            return filterRelationRepository.save(entity)
                                    .map(FilterRelationMapper.INSTANCE::toVO);
                        }));
    }

    @Override
    @Transactional
    public Mono<Void> updateFilterRelation(String relationId, FilterRelationVo relationVo) throws CommonBadRequestException {
        if (!StringUtils.hasText(relationVo.getRelationId())) {
            return Mono.error(new CommonBadRequestException("关联ID不能为空"));
        }
        return filterRelationRepository.findById(relationId)
                .switchIfEmpty(Mono.error(new CommonBadRequestException("未找到该关联信息")))
                .flatMap(entity -> filterRelationRepository.existsByFilterIdAndRelationIdAndFilterRelationIdNot(
                        entity.getFilterId(), relationVo.getRelationId(), relationId
                ).flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonBadRequestException("该关联ID已存在"));
                    }
                    FilterRelationMapper.INSTANCE.updateEntity(relationVo, entity);
                    return filterRelationRepository.save(entity).then();
                }));
    }

    @Override
    @Transactional
    public Mono<Void> deleteFilterRelation(String relationId) {
        return filterRelationRepository.deleteById(relationId);
    }
}


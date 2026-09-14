package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.common.exception.CommonBadRequestException;
import com.github.ryuunami.momo.common.exception.CommonResourceNotFoundException;
import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.common.utils.UuidUtil;
import com.github.ryuunami.momo.gateway.entity.ConvertRelationEntity;
import com.github.ryuunami.momo.gateway.mapper.ConvertRelationMapper;
import com.github.ryuunami.momo.gateway.repository.ConvertRelationRepository;
import com.github.ryuunami.momo.gateway.service.ConfConvertRelationService;
import com.github.ryuunami.momo.gateway.vo.ConvertRelationVo;
import com.github.ryuunami.momo.gateway.vo.search.ConvertRelationPageSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 转换关系服务实现类
 *
 * @author ryuunami
 */
@Service
@RequiredArgsConstructor
public class ConfConvertRelationServiceImpl implements ConfConvertRelationService {

    private final ConvertRelationRepository convertRelationRepository;

    @Override
    public Mono<ConvertRelationVo> findConvertRelationById(String convertRelationId) {
        return convertRelationRepository.findById(convertRelationId)
                .flatMap(relation -> Mono.just(ConvertRelationMapper.INSTANCE.toVO(relation)))
                .switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到转换关联信息")));
    }

    @Override
    public Mono<PagedModel<ConvertRelationVo>> findConvertRelationAndPager(ConvertRelationPageSearch search) {
        return convertRelationRepository.pagedConvertRelation(search)
                .map(relationPage -> {
                    List<ConvertRelationVo> relationVos =
                            ConvertRelationMapper.INSTANCE.toVOList(relationPage.getContent());
                    return PageHelper.of(relationVos,
                            search.getNumber(),
                            search.getSize(), relationPage.getMetadata().totalElements());
                });
    }

    @Override
    public Mono<ConvertRelationVo> addConvertRelation(ConvertRelationVo convertRelationVo) throws CommonBadRequestException {
        return convertRelationRepository.existsByConvertTypeAndSourceId(
                        convertRelationVo.getConvertType(), convertRelationVo.getSourceId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new CommonBadRequestException("该转换关系已存在"));
                    } else {
                        convertRelationVo.setConvertRelationId(UuidUtil.get32UUID());
                        ConvertRelationEntity relation = ConvertRelationMapper.INSTANCE.toEntity(convertRelationVo);
                        relation.setCreateTime(LocalDateTime.now());
                        return convertRelationRepository.insert(relation).then(Mono.just(convertRelationVo));
                    }
                });
    }

    @Override
    public Mono<ConvertRelationVo> saveConvertRelation(ConvertRelationVo convertRelationVo) throws CommonBadRequestException {
        return convertRelationRepository.findById(convertRelationVo.getConvertRelationId())
                .flatMap(relation ->
                        convertRelationRepository
                                .existsByConvertTypeAndSourceIdAndConvertRelationIdNot(
                                        convertRelationVo.getConvertType(),
                                        convertRelationVo.getSourceId(),
                                        convertRelationVo.getConvertRelationId()
                                ).flatMap(exists -> {
                                    if (exists) {
                                        return Mono.error(new CommonBadRequestException("该转换关系已存在"));
                                    } else {
                                        ConvertRelationMapper.INSTANCE.updateEntity(convertRelationVo, relation);
                                        return convertRelationRepository.save(relation).flatMap(
                                                __ -> Mono.just(convertRelationVo));
                                    }
                                })
                ).switchIfEmpty(Mono.error(new CommonBadRequestException("未找到该转换关系")));
    }

    @Override
    public Mono<Void> deleteConvertRelation(String convertRelationId) {
        return convertRelationRepository.deleteById(convertRelationId);
    }

    @Override
    public Mono<ConvertRelationVo> updateConvertRelationEnable(String convertRelationId, String enable) {
        if (!StringUtils.hasText(enable) || !List.of("0", "1").contains(enable)) {
            throw new CommonBadRequestException("enable参数错误");
        }
        return convertRelationRepository.findById(convertRelationId)
                .flatMap(relation -> {
                    relation.setEnable(enable);
                    ConvertRelationVo relationVo = ConvertRelationMapper.INSTANCE.toVO(relation);
                    return convertRelationRepository.save(relation).flatMap(
                            __ -> Mono.just(relationVo));
                }).switchIfEmpty(Mono.error(new CommonResourceNotFoundException("未找到该转换关系")));
    }
}

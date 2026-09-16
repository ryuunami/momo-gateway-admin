package com.github.ryuunami.momo.gateway.service.impl;

import com.alibaba.fastjson2.JSON;
import com.github.ryuunami.momo.common.exception.CommonConflictException;
import com.github.ryuunami.momo.gateway.entity.ConvertRelationEntity;
import com.github.ryuunami.momo.gateway.entity.FilterEntity;
import com.github.ryuunami.momo.gateway.entity.FilterRelationEntity;
import com.github.ryuunami.momo.gateway.repository.ConvertRelationRepository;
import com.github.ryuunami.momo.gateway.repository.FilterRelationRepository;
import com.github.ryuunami.momo.gateway.repository.FilterRepository;
import com.github.ryuunami.momo.gateway.service.GatewayCacheService;
import com.github.ryuunami.momo.gateway.utils.RedisCacheTimeUtils;
import com.github.ryuunami.momo.gateway.utils.RedisKeyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 缓存操作初始化及更新类
 *
 * @author ryuunami
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GatewayCacheServiceImpl implements GatewayCacheService {

    private static final int WRITE_CONCURRENCY = 16;
    private static final int DELETE_BATCH_SIZE = 100;

    private final ConvertRelationRepository convertRelationRepository;
    private final FilterRepository filterRepository;
    private final FilterRelationRepository filterRelationRepository;
    private final ReactiveStringRedisTemplate reactiveStringRedisTemplate;

    @Override
    public Mono<Void> addConvertCache() {
        Mono<List<ConvertRelationEntity>> convertMono = convertRelationRepository.findByEnable("1").collectList();
        return convertMono.flatMap(
                convertList -> {
                    Map<String, String> map = convertList.stream().collect(Collectors.toMap(
                            convert -> RedisKeyUtils.REL_CONVERT.val()
                                    + convert.getConvertType() + ":" + convert.getSourceId(),
                            ConvertRelationEntity::getTargetId,
                            (k1, _) -> k1
                    ));
                    return redisConvertSave(RedisKeyUtils.REL_CONVERT.val(), map);
                }
        );
    }

    @Override
    public Mono<Void> addFilterCache() {
        return filterRepository.findByEnable("1")
                .collectList()
                .flatMap(filterList -> {
                    if (filterList.isEmpty()) {
                        return redisFilterSave(RedisKeyUtils.REL_FILTER.val(), Collections.emptyMap());
                    }
                    List<String> filterIds = filterList.stream()
                            .map(FilterEntity::getFilterId)
                            .toList();
                    Map<String, FilterEntity> filterEntityMap = filterList.stream()
                            .collect(Collectors.toMap(FilterEntity::getFilterId, f -> f, (f1, _) -> f1));

                    return filterRelationRepository.findByFilterIdIn(filterIds)
                            .collectList()
                            .flatMap(relationList -> {
                                Map<String, Set<String>> filterMap = filterList.stream()
                                        .collect(Collectors.toMap(
                                                f -> RedisKeyUtils.REL_FILTER.val() + f.getFilterType() + ":" + f.getOrgId(),
                                                _ -> new HashSet<>(),
                                                (s1, s2) -> {
                                                    s1.addAll(s2);
                                                    return s1;
                                                }
                                        ));
                                for (FilterRelationEntity relation : relationList) {
                                    FilterEntity filter = filterEntityMap.get(relation.getFilterId());
                                    if (filter != null) {
                                        String key = RedisKeyUtils.REL_FILTER.val() + filter.getFilterType() + ":" + filter.getOrgId();
                                        filterMap.computeIfAbsent(key, _ -> new HashSet<>()).add(relation.getRelationId());
                                    }
                                }
                                return redisFilterSave(RedisKeyUtils.REL_FILTER.val(), filterMap);
                            });
                });
    }

    @Override
    public Mono<Void> removeServiceTokenCache(String serviceId) {
        if (serviceId == null || serviceId.isBlank()) {
            return Mono.empty();
        }
        String redisKey = RedisKeyUtils.TOKENS.val() + serviceId;
        return reactiveStringRedisTemplate.opsForValue().delete(redisKey).then();
    }

    @Override
    public Mono<String> getConvertFromCache(String convertType, String originValue) {
        String redisKey = RedisKeyUtils.REL_CONVERT.val() + convertType + ":" + originValue;
        return reactiveStringRedisTemplate.opsForValue().get(redisKey);
    }

    @Override
    public Mono<Set<String>> getFilterFromCache(String filterType, String orgId) {
        String redisKey = RedisKeyUtils.REL_FILTER.val() + filterType + ":" + orgId;
        return reactiveStringRedisTemplate.opsForValue().get(redisKey)
                .flatMap(val -> Mono.just((Set<String>) new HashSet<>(JSON.parseArray(val, String.class))))
                .defaultIfEmpty(Collections.emptySet());
    }

    private Mono<Void> redisConvertSave(String key, Map<String, String> map) {
        String limitKey = RedisKeyUtils.REL_CONVERT_LOCK.val() + "update_limit";
        return reactiveStringRedisTemplate.opsForValue()
                .setIfAbsent(limitKey, "1", Duration.ofMinutes(1))
                .flatMap(acquired -> {
                    if (!acquired) {
                        return Mono.error(new CommonConflictException("更新缓存过于频繁，请1分钟后再试"));
                    }
                    ScanOptions scanOptions = ScanOptions.scanOptions()
                            .match(key + "*")
                            .build();
                    return modifyRedis(scanOptions, map);
                });
    }

    private Mono<Void> modifyRedis(ScanOptions scanOptions, Map<String, String> map) {
        Duration ttl = Duration.of(RedisCacheTimeUtils.DATA_CACHE_HOUR.val(), ChronoUnit.HOURS);

        // 分批流式删除废弃旧 key，避免一次性聚合大 List 和单次大 DEL 阻塞 Redis
        Mono<Void> cleanOldKeys = reactiveStringRedisTemplate.scan(scanOptions)
                .filter(key -> !map.containsKey(key))
                .buffer(DELETE_BATCH_SIZE)
                .flatMap(batchKeys -> reactiveStringRedisTemplate.delete(batchKeys.toArray(String[]::new)), 4)
                .then();

        Mono<Void> writeNewKeys = Flux.fromIterable(map.entrySet())
                .flatMap(entry -> reactiveStringRedisTemplate.opsForValue()
                        .set(entry.getKey(), entry.getValue(), ttl), WRITE_CONCURRENCY)
                .then();

        return cleanOldKeys.then(writeNewKeys);
    }

    private Mono<Void> redisFilterSave(String filterKey, Map<String, Set<String>> filterMap) {
        return Mono.defer(() -> {
            long startTime = System.currentTimeMillis();
            log.info("开始更新缓存 [{}], 开始时间: {}", filterKey, LocalDateTime.now());
            String limitKey = RedisKeyUtils.REL_FILTERLOCK.val() + "update_limit";
            return reactiveStringRedisTemplate.opsForValue()
                    .setIfAbsent(limitKey, "1", Duration.ofMinutes(1))
                    .flatMap(acquired -> {
                        if (!acquired) {
                            return Mono.error(new CommonConflictException("更新缓存过于频繁，请1分钟后再试"));
                        }
                        ScanOptions filterScanOptions = ScanOptions.scanOptions()
                                .match(filterKey + "*")
                                .build();

                        Duration ttl = Duration.of(RedisCacheTimeUtils.DATA_CACHE_HOUR.val(), ChronoUnit.HOURS);

                        // 差量比对 + 分批流式删除 失效旧 key，避免全量 delete 造成的无缓存窗口与 Redis 阻塞
                        Mono<Void> cleanOldKeys = reactiveStringRedisTemplate.scan(filterScanOptions)
                                .filter(key -> !filterMap.containsKey(key))
                                .buffer(DELETE_BATCH_SIZE)
                                .flatMap(batchKeys -> reactiveStringRedisTemplate.delete(batchKeys.toArray(String[]::new)), 4)
                                .then();

                        // 覆盖写入新 key，并通过 WRITE_CONCURRENCY 限制瞬时并发
                        Mono<Void> writeNewKeys = Flux.fromIterable(filterMap.entrySet())
                                .flatMap(entry -> reactiveStringRedisTemplate.opsForValue()
                                        .set(entry.getKey(), JSON.toJSONString(entry.getValue()), ttl), WRITE_CONCURRENCY)
                                .then();

                        return cleanOldKeys.then(writeNewKeys);
                    })
                    .doFinally(_ -> {
                        long endTime = System.currentTimeMillis();
                        log.info("结束更新缓存 [{}], 结束时间: {}, 总耗时: {} ms", filterKey, LocalDateTime.now(), (endTime - startTime));
                    });
        });
    }

}

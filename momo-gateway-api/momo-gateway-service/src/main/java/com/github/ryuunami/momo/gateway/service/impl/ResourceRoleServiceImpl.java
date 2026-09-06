package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.gateway.model.RoleResourceModel;
import com.github.ryuunami.momo.gateway.model.UrlMethodPair;
import com.github.ryuunami.momo.gateway.repository.RoleResourceRepository;
import com.github.ryuunami.momo.gateway.service.ResourceRoleService;
import com.github.ryuunami.momo.gateway.utils.RedisKeyUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 资源权限服务实现类
 * 负责从数据库加载权限配置并组织成Hash结构存入Redis
 *
 * @author bo.liu
 * @since 2026/1/28 15:24
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceRoleServiceImpl implements ResourceRoleService {

    private final RoleResourceRepository roleResourceRepository;

    private final ReactiveStringRedisTemplate reactiveStringRedisTemplate;

    /**
     * 所有支持的HTTP方法
     */
    private static final List<String> ALL_HTTP_METHODS = Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE");

    /**
     * 并发写入Redis Key的限制数
     */
    private static final int WRITE_CONCURRENCY = 8;

    @Override
    public Mono<Void> addUrlAndRoleToRedis() {
        log.info("开始从数据库加载权限配置并写入Redis...");

        return roleResourceRepository.getResourceAndRole()
                // 1. 过滤有效的URL和权限（忽略大小写，保留至少3层路径判定）
                .filter(v -> {
                    if (StringUtils.isBlank(v.getUrl()) || StringUtils.isBlank(v.getRole())) {
                        return false;
                    }
                    String url = v.getUrl().trim();
                    String upperUrl = url.toUpperCase();
                    boolean hasValidPrefix = url.startsWith("/")
                            || upperUrl.startsWith("{GET}/")
                            || upperUrl.startsWith("{POST}/")
                            || upperUrl.startsWith("{PUT}/")
                            || upperUrl.startsWith("{PATCH}/")
                            || upperUrl.startsWith("{DELETE}/");
                    return hasValidPrefix && url.split("/").length >= 3;
                })
                // 2. 收集所有数据到内存，用于角色合并
                .collectList()
                .flatMap(modelList -> {
                    if (modelList.isEmpty()) {
                        log.warn("从数据库未获取到任何有效的角色权限配置，跳过写入与清理，防止缓存误清空！");
                        return Mono.empty();
                    }

                    log.info("从数据库获取到 {} 条角色配置", modelList.size());

                    // 组织数据结构: Map<RedisKey, Map<PathField, Set<Auth>>>
                    // 例如: {"EX:AUTH:GET:/sys" -> {"/sys/user" -> ["AUTH_USER", "AUTH_ADMIN"]}}
                    Map<String, Map<String, Set<String>>> redisDataStructure = new HashMap<>();

                    for (RoleResourceModel model : modelList) {
                        String url = model.getUrl().trim();
                        String auth = model.getRole().trim();

                        // 解析URL，提取HTTP方法和实际路径
                        List<UrlMethodPair> urlMethodPairs = parseUrlAndMethods(url);

                        for (UrlMethodPair pair : urlMethodPairs) {
                            String method = pair.getMethod();
                            String path = pair.getPath();

                            // 提取第一层路径（项目名）
                            String appBasicPath = extractAppBasicPath(path);
                            if (StringUtils.isBlank(appBasicPath)) {
                                log.warn("无法提取基础路径，跳过: {}", path);
                                continue;
                            }

                            // 构建Redis Key: EX:AUTH:GET:/sys
                            String redisKey = RedisKeyUtils.JWT_AUTH.val() + method + ":" + appBasicPath;

                            // 将权限添加到对应的路径集合中
                            redisDataStructure
                                    .computeIfAbsent(redisKey, k -> new HashMap<>())
                                    .computeIfAbsent(path, k -> new HashSet<>())
                                    .add(auth);

                            log.debug("添加权限映射: Key={}, Field={}, Auth={}", redisKey, path, auth);
                        }
                    }

                    log.info("权限数据组织完成，共生成 {} 个Redis Hash Key", redisDataStructure.size());

                    // 3. 先获取Redis中所有现有的权限Key，用于后续清理
                    return getExistingAuthKeys()
                            .flatMap(existingKeys -> {
                                log.info("Redis中现有 {} 个权限配置Key", existingKeys.size());

                                // 4. 批量写入Redis（采用差量维护Field，避免Key删除带来的越权放行窗口）
                                return writeToRedis(redisDataStructure)
                                        // 5. 批量清理已在数据库中彻底删除的过期Hash Key
                                        .then(cleanupDeletedKeys(existingKeys, redisDataStructure.keySet()));
                            });
                })
                .doOnSuccess(v -> log.info("权限配置成功写入Redis，并清理了过期数据"))
                .doOnError(error -> log.error("权限配置写入Redis失败", error));
    }

    /**
     * 解析URL，返回HTTP方法和实际路径的配对列表
     *
     * @param url 原始URL，如 "/sys/user" 或 "{GET}/sys/user"
     * @return HTTP方法和路径的配对列表
     */
    private List<UrlMethodPair> parseUrlAndMethods(String url) {
        List<UrlMethodPair> result = new ArrayList<>();

        // 检查是否有HTTP方法前缀
        if (url.startsWith("{")) {
            // 格式: {GET}/sys/user
            int endIndex = url.indexOf("}");
            if (endIndex > 0) {
                String method = url.substring(1, endIndex).trim().toUpperCase();
                String path = url.substring(endIndex + 1).trim();

                result.add(new UrlMethodPair(method, path));
                log.debug("解析URL (带方法): {} -> 方法={}, 路径={}", url, method, path);
            }
        } else {
            // 格式: /sys/user (无HTTP方法前缀)
            // 需要为所有HTTP方法都创建记录
            for (String method : ALL_HTTP_METHODS) {
                result.add(new UrlMethodPair(method, url));
            }
            log.debug("解析URL (无方法): {} -> 为所有方法创建记录", url);
        }

        return result;
    }

    /**
     * 提取URL的第一层路径（项目名）
     *
     * @param path URL路径，如 "/sys/user/info"
     * @return 第一层路径，如 "/sys"
     */
    private String extractAppBasicPath(String path) {
        if (StringUtils.isBlank(path) || !path.startsWith("/")) {
            return "";
        }

        String[] pathParts = path.split("/");
        if (pathParts.length >= 2) {
            return "/" + pathParts[1];
        }

        return "";
    }

    /**
     * 获取Redis中所有现有的权限配置Key
     *
     * @return Mono<Set<String>> 现有的Key集合
     */
    private Mono<Set<String>> getExistingAuthKeys() {
        String keyPattern = RedisKeyUtils.JWT_AUTH.val() + "*";

        return reactiveStringRedisTemplate.scan(
                org.springframework.data.redis.core.ScanOptions.scanOptions()
                        .match(keyPattern)
                        .count(100)
                        .build()
        )
        .collect(Collectors.toSet())
        .doOnSuccess(keys -> log.debug("扫描到Redis中现有的权限Key: {}", keys));
    }

    /**
     * 清理已删除的权限配置Key
     * 对比数据库中的配置和Redis中的Key，批量删除已经不存在的Key
     *
     * @param existingKeys Redis中现有的Key集合
     * @param newKeys 从数据库生成的新Key集合
     * @return Mono<Void>
     */
    private Mono<Void> cleanupDeletedKeys(Set<String> existingKeys, Set<String> newKeys) {
        // 找出需要删除的Key（在Redis中存在，但数据库中已经没有了）
        Set<String> keysToDelete = existingKeys.stream()
                .filter(key -> !newKeys.contains(key))
                .collect(Collectors.toSet());

        if (keysToDelete.isEmpty()) {
            log.info("没有需要清理的过期Key");
            return Mono.empty();
        }

        log.info("发现 {} 个过期的权限配置Key，执行批量清理: {}", keysToDelete.size(), keysToDelete);

        // 原生批量删除过期的Key
        return reactiveStringRedisTemplate.delete(keysToDelete.toArray(String[]::new))
                .doOnSuccess(count -> log.info("成功清理 {} 个过期的权限配置Key", count))
                .doOnError(error -> log.error("批量清理过期权限Key失败", error))
                .then();
    }

    /**
     * 批量写入Redis Hash结构（差量清理失效Field + 覆盖更新，消除删除Key导致的权限真空期）
     *
     * @param redisDataStructure 组织好的数据结构
     * @return Mono<Void>
     */
    private Mono<Void> writeToRedis(Map<String, Map<String, Set<String>>> redisDataStructure) {
        if (redisDataStructure.isEmpty()) {
            log.warn("没有需要写入Redis的数据");
            return Mono.empty();
        }

        // 使用Flux并行写入多个Hash Key并控制并发度
        return Flux.fromIterable(redisDataStructure.entrySet())
                .flatMap(entry -> {
                    String redisKey = entry.getKey();
                    Map<String, Set<String>> pathAuthMap = entry.getValue();

                    // 将 Set<String> 转换为逗号分隔的字符串
                    Map<String, String> hashData = pathAuthMap.entrySet().stream()
                            .collect(Collectors.toMap(
                                    Map.Entry::getKey,
                                    e -> String.join(",", e.getValue())
                            ));

                    log.info("写入Redis Hash: Key={}, 包含 {} 个路径配置", redisKey, hashData.size());

                    // 1. 查找当前 Hash 中已被删除的废弃字段并清理
                    Mono<Void> cleanOldFields = reactiveStringRedisTemplate.opsForHash().keys(redisKey)
                            .map(Object::toString)
                            .filter(field -> !hashData.containsKey(field))
                            .collectList()
                            .flatMap(removedFields -> {
                                if (!removedFields.isEmpty()) {
                                    return reactiveStringRedisTemplate.opsForHash()
                                            .remove(redisKey, removedFields.toArray())
                                            .then();
                                }
                                return Mono.empty();
                            });

                    // 2. 覆盖写入最新数据（保证该 Key 始终存在，网关请求绝不会出现无配置的放行空隙）
                    Mono<Void> writeNewFields = reactiveStringRedisTemplate.opsForHash().putAll(redisKey, hashData)
                            .doOnSuccess(success -> {
                                if (Boolean.TRUE.equals(success)) {
                                    log.info("成功写入Redis Hash: Key={}", redisKey);
                                } else {
                                    log.warn("写入Redis Hash可能失败: Key={}", redisKey);
                                }
                            })
                            .doOnError(error -> log.error("写入Redis Hash失败: Key={}, 错误: {}",
                                    redisKey, error.getMessage(), error))
                            .then();

                    return cleanOldFields.then(writeNewFields);
                }, WRITE_CONCURRENCY)
                .then()
                .doOnSuccess(v -> log.info("所有权限配置已成功写入Redis"));
    }

}


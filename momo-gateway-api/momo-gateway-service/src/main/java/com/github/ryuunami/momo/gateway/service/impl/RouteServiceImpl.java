package com.github.ryuunami.momo.gateway.service.impl;

import com.github.ryuunami.momo.common.utils.LocalDateTimeUtil;
import com.github.ryuunami.momo.gateway.entity.*;
import com.github.ryuunami.momo.gateway.filter.limit.RateLimiterConfig;
import com.github.ryuunami.momo.gateway.message.MessageProducer;
import com.github.ryuunami.momo.gateway.model.RouteModel;
import com.github.ryuunami.momo.gateway.repository.*;
import com.github.ryuunami.momo.gateway.service.RouteService;
import com.github.ryuunami.momo.gateway.utils.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.cloud.gateway.filter.FilterDefinition;
import org.springframework.cloud.gateway.handler.predicate.PredicateDefinition;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.function.Tuple7;
import reactor.util.function.Tuple8;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 路由操作相关服务
 *
 * @author ryuunami
 */
@Service
@RequiredArgsConstructor
public class RouteServiceImpl implements RouteService, ApplicationEventPublisherAware {

    private final RouteDefinitionRepository routeDefinitionRepository;

    private final ServiceRouteRepository serviceRouteRepository;
    private final ServiceRouteHeaderRepository serviceRouteHeaderRepository;
    private final ServiceRouteParamRepository serviceRouteParamRepository;
    private final ServiceRoutePathRepository serviceRoutePathRepository;
    private final ServiceRouteRequestRepository serviceRouteRequestRepository;
    private final ServiceRouteResponseRepository serviceRouteResponseRepository;
    protected ApplicationEventPublisher publisher;
    private final ServiceRouteFilterRepository serviceRouteFilterRepository;
    private final MessageProducer messageProducer;
    @Value("${spring.data.redis.stream.name:testStream}")
    private String redisStreamName;
    @Value("${spring.data.redis.stream.group:myGroup}")
    private String consumerGroup;

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public Mono<String> reloadRoute() {// 路由提取
        Mono<List<RouteModel>> interFaceModels = getRouteModels(null, null);
        RouteDefinition df = new RouteDefinition();
        // 原路由
        Mono<List<RouteDefinition>> originRouteFlux = routeDefinitionRepository.getRouteDefinitions().collectList().switchIfEmpty(Mono.just(
                List.of(df)
        ));
        // 记录新增或更新的路由ID
        Set<String> updateRoute = new HashSet<>();
        Set<String> allRoute = new HashSet<>();
        // 原路由ID
        return Mono.zip(
                interFaceModels,
                originRouteFlux
        ).flatMap(v -> {
            List<RouteModel> interfaceModels = v.getT1();
            Map<String, RouteDefinition> originRouteMap = v.getT2().stream().collect(Collectors.toMap(RouteDefinition::getId, Function.identity(), (k1, k2) -> k1));
            interfaceModels.forEach(route -> {
                // 路由生成
                List<RouteDefinition> routeDefinition = convertRoute(route);
                allRoute.addAll(routeDefinition.stream().map(RouteDefinition::getId).collect(Collectors.toSet()));
                // 未变化的不进行更新
                // 这里用了get(0)，List中第一条是主路由，相当于主路由及子路由配置有变动，就做整体更新，这里如果影响性能，以后在做优化
                if (!(originRouteMap.containsKey(route.getServiceRouteId())
                        && routeDefinition.getFirst().getMetadata().get("md5").equals(originRouteMap.get(route.getServiceRouteId()).getMetadata().getOrDefault("md5", "EMPTY")))) {
                    routeDefinition.forEach(r -> routeDefinitionRepository.save(Mono.just(r)).subscribe());
                    updateRoute.add(route.getServiceRouteId());
                }
            });
            // 删除已去除的路由
            // 这里需要删除子路由,因为子路由ID是区划+下划线+主路由ID，这里用endsWith来做
            originRouteMap.keySet().forEach(originId -> {
                if (!allRoute.contains(originId)) {
                    routeDefinitionRepository.delete(Mono.just(originId)).subscribe();
                }
            });
            return Mono.just(String.join(",", updateRoute));
        });
    }

    @Override
    public Mono<String> reloadRoute(String businessId, String serviceRouteId) {
        Mono<List<RouteModel>> routeModels = getRouteModels(businessId, serviceRouteId);
        RouteDefinition df = new RouteDefinition();
        // 原路由
        Mono<List<RouteDefinition>> originRouteFlux = routeDefinitionRepository.getRouteDefinitions()
                .filter(r -> r.getId().endsWith(serviceRouteId))
                .collectList().switchIfEmpty(Mono.just(
                        List.of(df)
                ));
        // 记录新增或更新的路由ID
        Set<String> updateRoute = new HashSet<>();
        // 原路由ID
        return Mono.zip(
                routeModels,
                originRouteFlux
        ).flatMap(v -> {
            List<RouteModel> interfaceModels = v.getT1();
            if (CollectionUtils.isEmpty(interfaceModels)) {
                updateRoute.add(serviceRouteId);
                return routeDefinitionRepository.delete(Mono.just(serviceRouteId))
                        .thenReturn(String.join(",", updateRoute));
            }
            Map<String, RouteDefinition> originRouteMap = v.getT2().stream().collect(Collectors.toMap(RouteDefinition::getId, Function.identity(), (k1, k2) -> k1));
            interfaceModels.forEach(route -> {
                // 路由生成
                List<RouteDefinition> routeDefinition = convertRoute(route);
                // 未变化的不进行更新
                // 这里用了get(0)，List中第一条是主路由，相当于主路由及子路由配置有变动，就做整体更新，这里如果影响性能，以后在做优化
                if (!(originRouteMap.containsKey(route.getServiceRouteId())
                        && routeDefinition.getFirst().getMetadata().get("md5").equals(originRouteMap.get(route.getServiceRouteId()).getMetadata().getOrDefault("md5", "EMPTY")))) {
                    routeDefinition.forEach(r -> routeDefinitionRepository.save(Mono.just(r)).subscribe());
                    updateRoute.add(route.getServiceRouteId());
                }
            });
            return Mono.just(String.join(",", updateRoute));
        });
    }

    public Mono<List<RouteModel>> getRouteModels(String serviceId, String serviceRouteId) {
        Mono<List<RouteModel>> routeMono;
        Mono<List<ServiceRouteHeaderEntity>> routeHeadereMono;
        Mono<List<ServiceRouteParamEntity>> routeParameMono;
        Mono<List<ServiceRoutePathEntity>> routePatheMono;
        Mono<List<ServiceRouteRequestEntity>> routeRequesteMono;
        Mono<List<ServiceRouteResponseEntity>> routeResponseMono;
        Mono<List<ServiceRouteFilterEntity>> routeFilterMono;
        if (StringUtils.hasText(serviceRouteId) && StringUtils.hasText(serviceId)) { // 单个路由提取
            routeMono = serviceRouteRepository.getRoutes().collectList();
            routeHeadereMono = serviceRouteHeaderRepository.findByServiceRouteIdAndEnable(serviceRouteId, "1").collectList();
            routeParameMono = serviceRouteParamRepository.findByServiceRouteIdAndEnable(serviceRouteId, "1").collectList();
            routePatheMono = serviceRoutePathRepository.findByServiceRouteIdAndEnable(serviceRouteId, "1").collectList();
            routeRequesteMono = serviceRouteRequestRepository.findByServiceRouteIdAndEnable(serviceRouteId, "1").collectList();
            routeResponseMono = serviceRouteResponseRepository.findByServiceRouteIdAndEnable(serviceRouteId, "1").collectList();
            routeFilterMono = serviceRouteFilterRepository.findByServiceRouteIdAndEnable(serviceRouteId, "1").collectList();
        } else { // 全部路由提取
            routeMono = serviceRouteRepository.getRoutes().collectList();
            routeHeadereMono = serviceRouteHeaderRepository.findByEnable("1").collectList();
            routeParameMono = serviceRouteParamRepository.findByEnable("1").collectList();
            routePatheMono = serviceRoutePathRepository.findByEnable("1").collectList();
            routeRequesteMono = serviceRouteRequestRepository.findByEnable("1").collectList();
            routeResponseMono = serviceRouteResponseRepository.findByEnable("1").collectList();
            routeFilterMono = serviceRouteFilterRepository.findByEnable("1").collectList();
        }
        Mono<Tuple7<List<RouteModel>,
                List<ServiceRouteHeaderEntity>,
                List<ServiceRouteParamEntity>,
                List<ServiceRoutePathEntity>,
                List<ServiceRouteRequestEntity>,
                List<ServiceRouteResponseEntity>,
                List<ServiceRouteFilterEntity>>> monoTuple7
                = Mono.zip(routeMono,
                routeHeadereMono,
                routeParameMono,
                routePatheMono,
                routeRequesteMono,
                routeResponseMono,
                routeFilterMono);
        return monoTuple7.flatMap(t7 -> {
            List<RouteModel> interfaceModels = t7.getT1();
            Map<String, List<ServiceRouteHeaderEntity>> headerMap = t7.getT2().stream().collect(Collectors.groupingBy(ServiceRouteHeaderEntity::getServiceRouteId));
            Map<String, List<ServiceRouteParamEntity>> paramMap = t7.getT3().stream().collect(Collectors.groupingBy(ServiceRouteParamEntity::getServiceRouteId));
            Map<String, List<ServiceRoutePathEntity>> pathMap = t7.getT4().stream().collect(Collectors.groupingBy(ServiceRoutePathEntity::getServiceRouteId));
            Map<String, List<ServiceRouteRequestEntity>> requestMap = t7.getT5().stream().collect(Collectors.groupingBy(ServiceRouteRequestEntity::getServiceRouteId));
            Map<String, List<ServiceRouteResponseEntity>> responseMap = t7.getT6().stream().collect(Collectors.groupingBy(ServiceRouteResponseEntity::getServiceRouteId));
            Map<String, List<ServiceRouteFilterEntity>> filterMap = t7.getT7().stream().collect(Collectors.groupingBy(ServiceRouteFilterEntity::getServiceRouteId));

            interfaceModels.forEach(route -> {
                List<ServiceRouteHeaderEntity> headers = headerMap.get(route.getServiceRouteId());
                List<ServiceRouteParamEntity> params = paramMap.get(route.getServiceRouteId());
                List<ServiceRoutePathEntity> paths = pathMap.get(route.getServiceRouteId());
                List<ServiceRouteRequestEntity> requests = requestMap.get(route.getServiceRouteId());
                List<ServiceRouteResponseEntity> responses = responseMap.get(route.getServiceRouteId());
                List<ServiceRouteFilterEntity> filters = filterMap.get(route.getServiceRouteId());
                // 转成route对象进行处理，方便与redis读取数据进行统一逻辑处理
                RouteUtil.initRouteInfo(
                        route,
                        headers,
                        params,
                        paths,
                        requests,
                        responses,
                        filters
                );
            });
            return Mono.just(interfaceModels);
        });
    }

    @Override
    public Mono<String> deleteAllAndLoadRoute() {
        return routeDefinitionRepository.getRouteDefinitions().flatMap(
                        route -> routeDefinitionRepository.delete(Mono.just(route.getId()))
                ).collectList()
                .flatMap(__ -> reloadRoute());
    }

    public List<RouteDefinition> convertRoute(RouteModel route) {
        // 元数据信息
        // 1、路由及权限信息：business.getClientId()/business.getBaseUrl()/route.getRequestPath()/route.getRequestMethod()/route.getStripPrefix()/route.getOrderNum()
        // 2、权限信息     : business.getConvertMode()/business.getBusinessId()/business.getBusinessAccessUserId()/business.getFixedValue()
        // 3、请求头信息   : header.getHeaderKey()/header.getHeaderValue()
        // 4、请求参数信息 ：param.getConvertType()/param.getParamName()
        // 5、请求路径信息 ：path.getConvertType()/path.getPathPosition()
        // 6、请求体处理   ： request.getConvertType()/request.getConvertPath()
        // 7、响应体信息   ：response.getConvertType()/response.getConvertPath()
        // 8、子路由信息   ：子路由需要重用子路由信息，生成一连串子路由
        // 存在子路由，需要生成
        // 1、主路由
        // 2、子路由
        // 3、主路由的子路由版本，用户兜底，防止条件判定时找不到子路由，导致转向错误

        // 创建路由
        RouteDefinition mainRouteDefinition = new RouteDefinition();
        mainRouteDefinition.setId(route.getServiceRouteId());
        mainRouteDefinition.setUri(URI.create(route.getBaseUrl()));
        List<PredicateDefinition> predicateDefinitions = addPredicateDefinitions(route);
        mainRouteDefinition.setPredicates(predicateDefinitions);
        // 过滤器Filter
        List<FilterDefinition> filters = new ArrayList<>(addFilterDefinitions(route));
        mainRouteDefinition.setFilters(filters);

        // 路由md5
        String metaMd5 = RouteUtil.md5Info(route);
        mainRouteDefinition.setOrder(route.getOrderNum());
        String limitClients = null;
        if (StringUtils.hasText(route.getLimiterResolver()) && RateLimiterConfig.RESOLVER_SET.contains(route.getLimiterResolver())
                && route.getLimiterReplenishRate() != null && route.getLimiterReplenishRate() > 0
                && route.getLimiterBurstCapacity() != null && route.getLimiterBurstCapacity() > 0
                && route.getLimiterRequestedTokens() != null && route.getLimiterRequestedTokens() > 0
                && route.getLimiterBurstCapacity() > route.getLimiterReplenishRate()
                && route.getLimiterBurstCapacity() > route.getLimiterRequestedTokens()
        ) {
            if (StringUtils.hasText(route.getLimiterClients())) {
                limitClients = route.getLimiterClients();
            } else {
                limitClients = "*";
            }
        }
        if (limitClients == null) {
            mainRouteDefinition.setMetadata(Map.of("name", route.getRouteName(), "md5", metaMd5, "ts", LocalDateTimeUtil.parseTimestamp(LocalDateTime.now())));
        } else {
            mainRouteDefinition.setMetadata(Map.of("name", route.getRouteName(), "md5", metaMd5, "ts", LocalDateTimeUtil.parseTimestamp(LocalDateTime.now()), "rate-limit-clients", limitClients));
        }

        return List.of(mainRouteDefinition);
    }


    @Override
    public Mono<String> reloadAndRefreshRoute() {
        return reloadRoute()
                .subscribeOn(Schedulers.parallel())
                .flatMap(
                        v -> {
                            publishRefreshEvent(Collections.emptyList());
                            // 发送redis消息队列
                            return messageProducer.sendMessage(redisStreamName,
                                    Map.of("ts", String.valueOf(LocalDateTimeUtil.parseSecond(LocalDateTime.now())), "groupId", consumerGroup)
                            ).flatMap(
                                    recordId -> Mono.just(v));
                        }
                );
    }

    @Override
    public Mono<String> reloadAndRefreshSingleRoute(String businessId, String serviceRouteId) {
        return reloadRoute(businessId, serviceRouteId)
                .subscribeOn(Schedulers.parallel())
                .flatMap(
                        v -> {
                            publishRefreshEvent(Collections.emptyList());
                            // 发送redis消息队列
                            return messageProducer.sendMessage(redisStreamName,
                                    Map.of("ts", String.valueOf(LocalDateTimeUtil.parseSecond(LocalDateTime.now())), "groupId", consumerGroup)
                            ).flatMap(
                                    recordId -> Mono.just(
                                            "写入更新队列成功， recordId：" + recordId));
                        }
                );
    }

    @Override
    public Mono<String> deleteAndLoadRoute() {
        return deleteAllAndLoadRoute().subscribeOn(Schedulers.parallel())
                .flatMap(
                        v -> {
                            publishRefreshEvent(Collections.emptyList());
                            return messageProducer.sendMessage(redisStreamName,
                                    Map.of("ts", String.valueOf(LocalDateTimeUtil.parseSecond(LocalDateTime.now())), "groupId", consumerGroup)
                            ).flatMap(
                                    recordId -> Mono.just(v));
                        }
                );
    }

    @Override
    public Mono<Void> refresh(List<String> byMetadata) {
        publishRefreshEvent(byMetadata);
        return Mono.empty();
    }

    private void publishRefreshEvent(List<String> byMetadata) {
        RefreshRoutesEvent event;
        if (!CollectionUtils.isEmpty(byMetadata)) {
            event = new RefreshRoutesEvent(this, convertToMap(byMetadata));
        } else {
            event = new RefreshRoutesEvent(this);
        }
        this.publisher.publishEvent(event);
    }

    private Map<String, Object> convertToMap(List<String> byMetadata) {
        return byMetadata.stream().map(keyValueStr -> keyValueStr.split(":"))
                .collect(Collectors.toMap(kv -> kv[0], kv -> kv.length > 1 ? kv[1] : null));
    }

    private List<PredicateDefinition> addPredicateDefinitions(RouteModel route) {
        List<PredicateDefinition> predicateDefinitions = new ArrayList<>();
        PredicateDefinition pathPredicateDefinition = new PredicateDefinition();
        pathPredicateDefinition.setName("Path");
        pathPredicateDefinition.addArg("pattern", route.getRequestPath());
        predicateDefinitions.add(pathPredicateDefinition);
        if (StringUtils.hasText(route.getRequestMethod())) {
            PredicateDefinition methodPredicateDefinition = new PredicateDefinition();
            methodPredicateDefinition.setName("Method");
            methodPredicateDefinition.addArg("method", route.getRequestMethod());
            predicateDefinitions.add(methodPredicateDefinition);
        }
        if (StringUtils.hasText(route.getRequestHeader())) {
            String[] headers = route.getRequestHeader().split("\\|");
            PredicateDefinition headerPredicateDefinition;
            for (String header : headers) {
                headerPredicateDefinition = new PredicateDefinition();
                headerPredicateDefinition.setName("Header");
                Map<String, String> predicateHeaderArg = new HashMap<>();
                if (header.contains(",")) {
                    predicateHeaderArg.put("header", header.split(",")[0]);
                    predicateHeaderArg.put("regexp", header.split(",")[1]);
                } else {
                    predicateHeaderArg.put("header", header.split(",")[0]);
                }
                headerPredicateDefinition.setArgs(predicateHeaderArg);
                predicateDefinitions.add(headerPredicateDefinition);
            }
        }
        return predicateDefinitions;
    }

    private List<FilterDefinition> addFilterDefinitions(RouteModel route) {
        List<FilterDefinition> filters = new ArrayList<>();
        Map<String, String> filterParam;
        FilterDefinition filterDefinition;
        // 有子路由主路由需要增加SetPath Filter，且有子路由的情况下，主路由的Strip不起作用
        // Strip路径重写
        if (route.getStripPrefix() != null && route.getStripPrefix() > 0) {
            filterDefinition = new FilterDefinition();
            filterDefinition.addArg("parts", route.getStripPrefix().toString());
            filterDefinition.setName(RouteKeyUtils.STRIP_PREFIX.val());
            filters.add(filterDefinition);
        }
        if (StringUtils.hasText(route.getRewriteUrl()) && route.getRewriteUrl().contains(",")) {
            filterDefinition = new FilterDefinition();
            filterDefinition.addArg("regexp", route.getRewriteUrl().split(",")[0]);
            filterDefinition.addArg("replacement", route.getRewriteUrl().split(",")[1]);
            filterDefinition.setName(RouteKeyUtils.REWRITE_URL.val());
            filters.add(filterDefinition);
        }
        // 限流
        if (StringUtils.hasText(route.getLimiterResolver()) && RateLimiterConfig.RESOLVER_SET.contains(route.getLimiterResolver())
                && route.getLimiterReplenishRate() != null && route.getLimiterReplenishRate() > 0
                && route.getLimiterBurstCapacity() != null && route.getLimiterBurstCapacity() > 0
                && route.getLimiterRequestedTokens() != null && route.getLimiterRequestedTokens() > 0
                && route.getLimiterBurstCapacity() > route.getLimiterReplenishRate()
                && route.getLimiterBurstCapacity() > route.getLimiterRequestedTokens()
        ) {
            filterDefinition = new FilterDefinition();
            // 修复参数名：keyResolver -> key-resolver
            filterDefinition.addArg("keyResolver", "#{@" + route.getLimiterResolver() + "}");
//            filterDefinition.addArg("asdfesolver", route.getLimiterResolver());
            filterDefinition.addArg("redis-rate-limiter.replenishRate", route.getLimiterReplenishRate().toString());
            filterDefinition.addArg("redis-rate-limiter.burstCapacity", route.getLimiterBurstCapacity().toString());
            filterDefinition.addArg("redis-rate-limiter.requestedTokens", route.getLimiterRequestedTokens().toString());
            filterDefinition.setName(RouteKeyUtils.REQUEST_RATE_LIMITER.val());
            filters.add(filterDefinition);
        }
        // 权限处理
        if (StringUtils.hasText(route.getPermissionMode())) {
            filterDefinition = new FilterDefinition();
            filterParam = new LinkedHashMap<>();
            filterParam.put(RouteKeyUtils.GA1.val(), "mode:" + route.getPermissionMode());
            filterParam.put(RouteKeyUtils.GA2.val(), "serviceId:" + route.getServiceId());
            filterParam.put(RouteKeyUtils.GA3.val(), "token:" + route.getPermissionFix());
            filterParam.put(RouteKeyUtils.GA4.val(), "unauthorized:" + (StringUtils.hasText(route.getAllowUnauthorized()) ? route.getAllowUnauthorized() : "0"));
            filterDefinition.setArgs(filterParam);
            filterDefinition.setName(RouteKeyUtils.MODIFY_AUTHORIZATION.val());
            filters.add(filterDefinition);
        }
        // 请求头处理
        if (route.getHeaders() != null && !route.getHeaders().isEmpty()) {
            filterDefinition = new FilterDefinition();
            filterParam = new LinkedHashMap<>();
            for (int i = 1; i <= route.getHeaders().size(); i++) {
                HeaderModel header = route.getHeaders().get(i - 1);
                filterParam.put(RouteKeyUtils.GA.val() + i, header.getHeaderKey() + ":" + header.getHeaderValue());
            }
            filterDefinition.setArgs(filterParam);
            filterDefinition.setName(RouteKeyUtils.MODIFY_REQUEST_HEADER.val());
            filters.add(filterDefinition);
        }
        // 请求参数处理
        if (route.getParams() != null && !route.getParams().isEmpty()) {
            filterDefinition = new FilterDefinition();
            filterParam = new LinkedHashMap<>();
            for (int i = 1; i <= route.getParams().size(); i++) {
                ParamModel param = route.getParams().get(i - 1);
                filterParam.put(RouteKeyUtils.GA.val() + i, param.getConvertType() + ":" + route.getServiceId() + ":" + param.getParamName());
            }
            filterDefinition.setArgs(filterParam);
            filterDefinition.setName(RouteKeyUtils.MODIFY_REQUEST_PARAMETER.val());
            filters.add(filterDefinition);
        }
        // 请求路径处理
        if (route.getPaths() != null && !route.getPaths().isEmpty()) {
            filterDefinition = new FilterDefinition();
            filterParam = new LinkedHashMap<>();
            for (int i = 1; i <= route.getPaths().size(); i++) {
                PathModel path = route.getPaths().get(i - 1);
                filterParam.put(RouteKeyUtils.GA.val() + i, path.getConvertType() + ":" + route.getServiceId() + ":" + path.getPathPosition());
            }
            filterDefinition.setArgs(filterParam);
            filterDefinition.setName(RouteKeyUtils.REWRITE_PATH.val());
            filters.add(filterDefinition);
        }
        // 请求体处理
        if (route.getRequests() != null && !route.getRequests().isEmpty()) {
            filterDefinition = new FilterDefinition();
            filterParam = new LinkedHashMap<>();
            for (int i = 1; i <= route.getRequests().size(); i++) {
                RequestModel request = route.getRequests().get(i - 1);
                filterParam.put(RouteKeyUtils.GA.val() + i, request.getConvertType() + ":" + route.getServiceId() + ":" + request.getConvertPath());
            }
            filterDefinition.setArgs(filterParam);
            filterDefinition.setName(RouteKeyUtils.MODIFY_REQUEST_BODY.val());
            filters.add(filterDefinition);

        }
        // 响应体处理
        if (route.getResponses() != null && !route.getResponses().isEmpty()) {
            filterDefinition = new FilterDefinition();
            filterParam = new LinkedHashMap<>();
            for (int i = 1; i <= route.getResponses().size(); i++) {
                ResponseModel response = route.getResponses().get(i - 1);
                filterParam.put(RouteKeyUtils.GA.val() + i, response.getConvertType() + ":" + route.getServiceId() + ":" + response.getConvertPath());
            }
            filterDefinition.setArgs(filterParam);
            filterDefinition.setName(RouteKeyUtils.MODIFY_RESPONSE_BODY.val());
            filters.add(filterDefinition);
        }
        // 过滤处理
        if (route.getFilters() != null && !route.getFilters().isEmpty()) {
            Map<String, List<FilterModel>> filterMap = route.getFilters().stream().filter(
                    v -> v.getFilterPosition() != null
                            && ("request".equals(v.getFilterPosition()) || "response".equals(v.getFilterPosition()))
                            && v.getFilterType() != null
                            && v.getFilterHeader() != null
                            && v.getFilterPath() != null
                            && v.getOrderNum() != null
            ).collect(Collectors.groupingBy(FilterModel::getFilterPosition));
            if (filterMap.containsKey("request")) {
                List<FilterModel> request = filterMap.get("request");
                request.sort(Comparator.comparing(FilterModel::getOrderNum));
                filterDefinition = new FilterDefinition();
                filterParam = new LinkedHashMap<>();
                for (int i = 1; i <= request.size(); i++) {
                    FilterModel f = request.get(i - 1);
                    filterParam.put(RouteKeyUtils.GA.val() + i, f.getFilterHeader() + ":" + f.getFilterType() + ":" + f.getFilterPath());
                }
                filterDefinition.setArgs(filterParam);
                filterDefinition.setName(RouteKeyUtils.FILTER_REQUEST_PARAM.val());
                filters.add(filterDefinition);
            }

            if (filterMap.containsKey("response")) {
                List<FilterModel> response = filterMap.get("response");
                response.sort(Comparator.comparing(FilterModel::getOrderNum));
                filterDefinition = new FilterDefinition();
                filterParam = new LinkedHashMap<>();
                for (int i = 1; i <= response.size(); i++) {
                    FilterModel f = response.get(i - 1);
                    filterParam.put(RouteKeyUtils.GA.val() + i, f.getFilterHeader() + ":" + f.getFilterType() + ":" + f.getFilterPath());
                }
                filterDefinition.setArgs(filterParam);
                filterDefinition.setName(RouteKeyUtils.FILTER_RESPONSE_BODY.val());
                filters.add(filterDefinition);
            }
        }
        return filters;
    }
}

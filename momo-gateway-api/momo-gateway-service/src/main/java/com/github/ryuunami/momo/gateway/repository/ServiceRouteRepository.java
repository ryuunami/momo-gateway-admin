package com.github.ryuunami.momo.gateway.repository;


import com.github.ryuunami.momo.gateway.entity.ServiceRouteEntity;
import com.github.ryuunami.momo.gateway.model.ServiceModel;
import com.github.ryuunami.momo.gateway.repository.executor.ServiceRouteExecutor;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 角色资源关联 Repository
 *
 * @author ryuunami
 */
public interface ServiceRouteRepository
        extends ReactiveCrudRepository<ServiceRouteEntity, String>
        , ServiceRouteExecutor {

    Flux<ServiceRouteEntity> findByEnable(String enable);

    Flux<ServiceRouteEntity> findByServiceId(String serviceId);

    Mono<Boolean> existsByServiceId(String serviceId);

    @Query(value = """
            select 
            t1.service_route_id,
            t1.service_id,
            t1.route_name,
            t1.request_method,
            t1.request_host,
            t1.request_path,
            t1.request_header,
            t1.allow_unauthorized,
            t1.strip_prefix,
            t1.rewrite_url,
            t1.limiter_resolver,
            t1.limiter_replenish_rate,
            t1.limiter_burst_capacity,
            t1.limiter_requested_tokens,
            t1.limiter_clients,
            t1.order_num,
            t2.base_url,
            t2.permission_mode
            from mo_service_route t1,mo_service t2
            where t1.service_id = t2.service_id
            and t1.enable = '1'
            and t2.enable = '1'
            """)
    Flux<ServiceModel> getInterfaces();



    @Query(value = """
            select 
            t1.service_route_id,
            t1.service_id,
            t1.route_name,
            t1.request_method,
            t1.request_host,
            t1.request_path,
            t1.request_header,
            t1.allow_unauthorized,
            t1.strip_prefix,
            t1.rewrite_url,
            t1.limiter_resolver,
            t1.limiter_replenish_rate,
            t1.limiter_burst_capacity,
            t1.limiter_requested_tokens,
            t1.limiter_clients,
            t1.order_num,
            t2.base_url,
            t2.permission_mode
            from mo_service_route t1,mo_service t2
            where t1.service_route_id = :serviceRouteId
            and t1.service_id = t2.service_id
            """)
    Mono<ServiceModel> getInterfaceById(String serviceRouteId);

}

package com.github.ryuunami.momo.gateway.repository.executor;

import com.github.ryuunami.momo.gateway.entity.ServiceEntity;
import com.github.ryuunami.momo.gateway.vo.ServiceVo;
import com.github.ryuunami.momo.gateway.vo.search.ServicePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceSearch;
import org.springframework.data.web.PagedModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 业务系统服务信息 Executor 接口类
 */
public interface ServiceExecutor extends BaseExecutor<ServiceEntity> {

    /**
     * 分页查询服务信息
     *
     * @param search 服务分页查询条件
     * @return 服务分页数据
     */
    Mono<PagedModel<ServiceEntity>> queryServicePage(ServicePageSearch search);

    /**
     * 查询服务列表
     *
     * @param enable 服务启用状态
     * @return 服务列表
     */
    Flux<ServiceEntity> queryServices(String enable);
}

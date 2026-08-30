package com.github.ryuunami.momo.gateway.repository.executor.impl;

import com.github.ryuunami.momo.gateway.repository.executor.ServiceExecutor;
import com.github.ryuunami.momo.gateway.vo.ServiceVo;
import com.github.ryuunami.momo.gateway.vo.search.ServicePageSearch;
import com.github.ryuunami.momo.gateway.vo.search.ServiceSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 业务系统服务信息 Executor 实现类
 */
@Repository
@RequiredArgsConstructor
public class ServiceExecutorImpl implements ServiceExecutor {


    @Override
    public PagedModel<ServiceVo> queryServicePage(ServicePageSearch search) {
        return null;
    }

    @Override
    public List<ServiceVo> queryServices(ServiceSearch search) {
        return null;
    }
}

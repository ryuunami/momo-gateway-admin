package com.github.ryuunami.momo.auth.service;

import com.github.ryuunami.momo.model.vo.ServiceRouteVo;
import com.github.ryuunami.momo.model.vo.search.ServiceRoutePageSearch;
import com.github.ryuunami.momo.model.vo.search.ServiceRouteSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 服务路由管理服务接口
 *
 * @author ryuunami
 */
public interface ServiceRouteService {

    /**
     * 根据服务路由ID获取路由信息
     *
     * @param id 服务路由ID
     * @return 服务路由详情 VO
     */
    ServiceRouteVo getServiceRouteById(String id);

    /**
     * 获取服务路由分页列表
     *
     * @param search 服务路由分页查询条件
     * @return 服务路由分页数据模型
     */
    PagedModel<ServiceRouteVo> getServiceRoutePage(ServiceRoutePageSearch search);

    /**
     * 根据条件获取服务路由列表
     *
     * @param search 服务路由查询条件
     * @return 服务路由列表
     */
    List<ServiceRouteVo> getServiceRoutes(ServiceRouteSearch search);

    /**
     * 新增服务路由
     *
     * @param route 待新增的服务路由信息 VO
     * @return 新增成功后的服务路由信息 VO
     */
    ServiceRouteVo addServiceRoute(ServiceRouteVo route);

    /**
     * 更新/保存服务路由信息
     *
     * @param route 待更新的服务路由信息 VO
     */
    void saveServiceRoute(ServiceRouteVo route);

    /**
     * 根据服务路由ID删除路由
     *
     * @param id 待删除的服务路由ID
     */
    void deleteServiceRoute(String id);

}

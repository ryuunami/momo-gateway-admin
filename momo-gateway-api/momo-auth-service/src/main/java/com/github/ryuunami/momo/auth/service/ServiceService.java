package com.github.ryuunami.momo.auth.service;

import com.github.ryuunami.momo.model.vo.ServiceVo;
import com.github.ryuunami.momo.model.vo.search.ServicePageSearch;
import com.github.ryuunami.momo.model.vo.search.ServiceSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 服务管理服务接口
 *
 * @author ryuunami
 */
public interface ServiceService {

    /**
     * 根据服务ID获取服务信息
     *
     * @param id 服务ID
     * @return 服务详情 VO
     */
    ServiceVo getServiceById(String id);

    /**
     * 获取服务分页列表
     *
     * @param search 服务分页查询条件
     * @return 服务分页数据模型
     */
    PagedModel<ServiceVo> getServicePage(ServicePageSearch search);

    /**
     * 根据条件获取服务列表
     *
     * @param search 服务查询条件
     * @return 服务列表
     */
    List<ServiceVo> getServices(ServiceSearch search);

    /**
     * 新增服务
     *
     * @param service 待新增的服务信息 VO
     * @return 新增成功后的服务信息 VO
     */
    ServiceVo addService(ServiceVo service);

    /**
     * 更新/保存服务信息
     *
     * @param service 待更新的服务信息 VO
     */
    void saveService(ServiceVo service);

    /**
     * 根据服务ID删除服务
     *
     * @param id 待删除的服务ID
     */
    void deleteService(String id);

}

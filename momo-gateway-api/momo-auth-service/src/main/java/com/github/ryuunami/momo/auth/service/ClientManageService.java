package com.github.ryuunami.momo.auth.service;

import com.github.ryuunami.momo.model.vo.ClientManageVo;
import com.github.ryuunami.momo.model.vo.ClientTidyVo;
import com.github.ryuunami.momo.model.vo.search.ClientManagePageSearch;
import com.github.ryuunami.momo.model.vo.search.ClientManageSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 客户端管理服务接口
 *
 * @author ryuunami
 */
public interface ClientManageService {

    /**
     * 根据客户端管理ID获取客户端信息
     *
     * @param id 客户端管理ID
     * @return 客户端详情 VO
     */
    ClientManageVo getClientManageById(String id);

    /**
     * 获取客户端分页列表
     *
     * @param search 客户端分页查询条件
     * @return 客户端分页数据模型
     */
    PagedModel<ClientManageVo> getClientManagePage(ClientManagePageSearch search);

    /**
     * 根据条件获取客户端列表
     *
     * @param search 客户端查询条件
     * @return 客户端列表
     */
    List<ClientManageVo> getClientManages(ClientManageSearch search);

    /**
     * 根据条件获取客户端列表(选择用)
     *
     * @return 客户端列表
     */
    List<ClientTidyVo> getClientForChoose();

    /**
     * 新增客户端
     *
     * @param client 待新增的客户端信息 VO
     * @return 新增成功后的客户端信息 VO
     */
    ClientManageVo addClientManage(ClientManageVo client);

    /**
     * 更新/保存客户端信息
     *
     * @param client 待更新的客户端信息 VO
     */
    void saveClientManage(ClientManageVo client);

    /**
     * 根据客户端管理ID删除客户端
     *
     * @param id 待删除的客户端管理ID
     */
    void deleteClientManage(String id);

    /**
     * 发布客户端到 OAuth2.1 (注册到 oauth2_registered_client 表)
     *
     * @param clientManageId 客户端管理ID
     */
    void publishClient(String clientManageId);

    /**
     * 取消发布客户端 (从 oauth2_registered_client 表注销/移除)
     *
     * @param clientManageId 客户端管理ID
     */
    void cancelPublishClient(String clientManageId);

    /**
     * 变更客户端发布注册状态
     *
     * @param clientManageId 客户端管理ID
     * @param enable         1: 注册发布, 0: 取消注册
     */
    void changePublishStatus(String clientManageId, Integer enable);

}

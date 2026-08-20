package com.github.ryuunami.momo.model.repository.executor;

import com.github.ryuunami.momo.model.vo.AsyncTreeVo;
import com.github.ryuunami.momo.model.vo.OrganizationVo;
import com.github.ryuunami.momo.model.vo.TreeListVo;
import com.github.ryuunami.momo.model.vo.search.OrganizationPageSearch;
import com.github.ryuunami.momo.model.vo.search.OrganizationSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 机构 Executor 接口类
 */
public interface OrganizationExecutor {

    /**
     * 分页查询机构信息
     * @param search
     * @return
     */
    PagedModel<OrganizationVo> queryOrganPage(OrganizationPageSearch search);

    /**
     * 查询机构列表
     * @param search
     * @return
     */
    List<OrganizationVo> queryOrgans(OrganizationSearch search);

    /**
     * 机构树形列表
     * @return
     */
    List<TreeListVo> queryOrganTree();

    /**
     * 机构树，异步
     * @param id
     * @return
     */
    List<AsyncTreeVo> queryOrganTreeAsync(String id);
}

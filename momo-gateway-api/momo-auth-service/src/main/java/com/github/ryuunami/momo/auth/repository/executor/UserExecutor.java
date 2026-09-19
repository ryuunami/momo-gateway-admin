package com.github.ryuunami.momo.auth.repository.executor;

import com.github.ryuunami.momo.auth.vo.UserVo;
import com.github.ryuunami.momo.auth.vo.search.UserPageSearch;
import com.github.ryuunami.momo.auth.vo.search.UserSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 用户 Executor 接口类
 */
public interface UserExecutor {

    /**
     * 分页查询用户信息
     *
     * @param search 用户分页查询条件
     * @return 用户分页数据
     */
    PagedModel<UserVo> queryUserPage(UserPageSearch search);

    /**
     * 查询用户列表
     *
     * @param search 用户查询条件
     * @return 用户列表
     */
    List<UserVo> queryUsers(UserSearch search);
}

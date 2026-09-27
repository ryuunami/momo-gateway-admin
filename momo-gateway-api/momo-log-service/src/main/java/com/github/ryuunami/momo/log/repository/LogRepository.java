package com.github.ryuunami.momo.log.repository;



import com.github.ryuunami.momo.log.vo.AccessLogVo;
import com.github.ryuunami.momo.log.vo.KafkaMessage;
import com.github.ryuunami.momo.log.vo.LoginLogVo;
import com.github.ryuunami.momo.log.vo.search.AccessLogSearch;
import com.github.ryuunami.momo.log.vo.search.LoginLogSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 日志数据数据读写类接口
 *
 * @author ryuunami
 */
public interface LogRepository {

    /**
     * 写入访问日志
     */
    int addAccessLogs(List<KafkaMessage> kafkaMessages);

    /**
     * 写入登录日志
     */
    int addLoginLogs(List<KafkaMessage> kafkaMessages);

    /**
     * 查询访问日志（分页）
     */
    PagedModel<AccessLogVo> queryAccessPagesLogs(AccessLogSearch search);

    /**
     * 查询登录日志（分页）
     */
    PagedModel<LoginLogVo> queryLoginPagesLogs(LoginLogSearch queryModel);


}

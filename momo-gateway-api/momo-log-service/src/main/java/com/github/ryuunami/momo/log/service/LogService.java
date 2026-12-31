package com.github.ryuunami.momo.log.service;

import com.github.ryuunami.momo.log.vo.AccessLogVo;
import com.github.ryuunami.momo.log.vo.KafkaMessage;
import com.github.ryuunami.momo.log.vo.LoginLogVo;
import com.github.ryuunami.momo.log.vo.search.AccessLogSearch;
import com.github.ryuunami.momo.log.vo.search.LoginLogSearch;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 日志业务服务接口
 *
 * @author ryuunami
 */
public interface LogService {

    /**
     * 批量处理原始 Kafka JSON 消息并持久化入库（自动按登录日志/访问日志分流）
     *
     * @param rawMessages 原始 JSON 日志消息列表
     */
    void processLogMessages(List<String> rawMessages);

    /**
     * 批量写入访问日志
     *
     * @param accessLogs 访问日志消息列表
     * @return 成功写入的记录条数
     */
    int saveAccessLogs(List<KafkaMessage> accessLogs);

    /**
     * 批量写入登录日志
     *
     * @param loginLogs 登录日志消息列表
     * @return 成功写入的记录条数
     */
    int saveLoginLogs(List<KafkaMessage> loginLogs);

    /**
     * 分页查询访问日志
     *
     * @param search 查询条件参数
     * @return 分页访问日志模型
     */
    PagedModel<AccessLogVo> queryAccessPagesLogs(AccessLogSearch search);

    /**
     * 分页查询登录日志
     *
     * @param queryModel 查询条件参数
     * @return 分页登录日志模型
     */
    PagedModel<LoginLogVo> queryLoginPagesLogs(LoginLogSearch queryModel);
}

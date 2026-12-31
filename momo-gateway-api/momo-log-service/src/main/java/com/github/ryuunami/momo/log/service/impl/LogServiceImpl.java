package com.github.ryuunami.momo.log.service.impl;

import com.alibaba.fastjson2.JSON;
import com.github.ryuunami.momo.log.repository.LogRepository;
import com.github.ryuunami.momo.log.service.LogService;
import com.github.ryuunami.momo.log.vo.AccessLogVo;
import com.github.ryuunami.momo.log.vo.KafkaMessage;
import com.github.ryuunami.momo.log.vo.LoginLogVo;
import com.github.ryuunami.momo.log.vo.search.AccessLogSearch;
import com.github.ryuunami.momo.log.vo.search.LoginLogSearch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 日志业务服务实现类
 *
 * @author ryuunami
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogServiceImpl implements LogService {

    private final LogRepository logRepository;

    @Override
    public void processLogMessages(List<String> rawMessages) {
        if (rawMessages == null || rawMessages.isEmpty()) {
            return;
        }

        List<KafkaMessage> accessLogs = new ArrayList<>();
        List<KafkaMessage> loginLogs = new ArrayList<>();

        for (String rawMsg : rawMessages) {
            if (!StringUtils.hasText(rawMsg)) {
                continue;
            }
            try {
                KafkaMessage kafkaMessage = JSON.parseObject(rawMsg, KafkaMessage.class);
                if (kafkaMessage != null) {
                    if (Boolean.TRUE.equals(kafkaMessage.getIsLogin())) {
                        loginLogs.add(kafkaMessage);
                    } else {
                        accessLogs.add(kafkaMessage);
                    }
                }
            } catch (Exception e) {
                log.warn("解析网关 Kafka 日志消息失败，丢弃该条非法消息: {}, 原因: {}", rawMsg, e.getMessage());
            }
        }

        if (!accessLogs.isEmpty()) {
            int inserted = logRepository.addAccessLogs(accessLogs);
            log.debug("成功批量入库访问日志 {} 条", inserted);
        }

        if (!loginLogs.isEmpty()) {
            int inserted = logRepository.addLoginLogs(loginLogs);
            log.debug("成功批量入库登录日志 {} 条", inserted);
        }
    }

    @Override
    public int saveAccessLogs(List<KafkaMessage> accessLogs) {
        if (accessLogs == null || accessLogs.isEmpty()) {
            return 0;
        }
        return logRepository.addAccessLogs(accessLogs);
    }

    @Override
    public int saveLoginLogs(List<KafkaMessage> loginLogs) {
        if (loginLogs == null || loginLogs.isEmpty()) {
            return 0;
        }
        return logRepository.addLoginLogs(loginLogs);
    }

    @Override
    public PagedModel<AccessLogVo> queryAccessPagesLogs(AccessLogSearch search) {
        return logRepository.queryAccessPagesLogs(search);
    }

    @Override
    public PagedModel<LoginLogVo> queryLoginPagesLogs(LoginLogSearch queryModel) {
        return logRepository.queryLoginPagesLogs(queryModel);
    }
}

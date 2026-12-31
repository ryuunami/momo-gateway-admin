package com.github.ryuunami.momo.log.consumer;

import com.github.ryuunami.momo.log.service.LogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 网关访问与登录日志 Kafka 批量消费者
 *
 * @author ryuunami
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogKafkaConsumer {

    private final LogService logService;

    /**
     * 批量监听并消费网关日志
     * 配置对应 application.yml:
     * - listener.type: batch
     * - listener.ack-mode: manual_immediate
     *
     * @param records 批量拉取到的 Kafka 消息记录
     * @param ack 手动提交偏移量凭证
     */
    @KafkaListener(topics = "${log-config.kafka.topic}", groupId = "${log-config.kafka.group-id}")
    public void onBatchMessage(List<ConsumerRecord<String, String>> records, Acknowledgment ack) {
        if (records == null || records.isEmpty()) {
            if (ack != null) {
                ack.acknowledge();
            }
            return;
        }

        long startTime = System.currentTimeMillis();
        int recordCount = records.size();
        log.debug("从 Kafka 接收到日志消息批次，准备消费处理，消息条数: {}", recordCount);

        try {
            List<String> rawMessages = records.stream()
                    .map(ConsumerRecord::value)
                    .filter(StringUtils::hasText)
                    .toList();

            if (!rawMessages.isEmpty()) {
                logService.processLogMessages(rawMessages);
            }
        } catch (Exception e) {
            log.error("消费网关日志消息发生异常，当前批次数量: {}, 耗时: {}ms", recordCount, (System.currentTimeMillis() - startTime), e);
        } finally {
            // 手动立即确认 offset，防止阻塞批次拉取或重复消费死循环
            if (ack != null) {
                ack.acknowledge();
            }
            log.debug("网关日志批次处理完毕并提交 Offset，条数: {}, 耗时: {}ms", recordCount, (System.currentTimeMillis() - startTime));
        }
    }
}

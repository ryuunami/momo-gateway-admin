package com.github.ryuunami.momo.gateway.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * 网关访问日志 Kafka 异步生产者
 *
 * @author ryuunami
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "gateway.access-log-kafka", name = "enabled", havingValue = "true")
public class AccessLogKafkaProducer {

    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${gateway.access-log-kafka.topic:momo-gateway-access-log}")
    private String topic;

    /**
     * 异步发送日志至 Kafka
     * 采用非阻塞异步回调与熔断降级策略，即使 Kafka 宕机或网络中断，也绝不影响网关主流程
     *
     * @param logJson 访问日志 JSON 字符串
     */
    public void sendAccessLogAsync(String logJson) {
        try {
            // send() 本身是异步非阻塞的，将数据放入本地内存缓冲区即返回 CompletableFuture
            kafkaTemplate.send(topic, logJson).whenComplete((result, ex) -> {
                if (ex != null) {
                    // 异步 ACK 失败，仅打印告警日志或进行丢弃处理，绝不抛出异常
                    log.warn("[KafkaLog] 访问日志异步发送失败: {}", ex.getMessage());
                }
            });
        } catch (Exception e) {
            // 当本地缓冲区满且超过 max.block.ms 时，底层会抛出 TimeoutException
            // 此时直接在此处捕获并记录日志（触发背压丢弃），保护网关 Netty 线程不被阻塞
            log.warn("[KafkaLog] 访问日志入队失败(触发丢弃保护): {}", e.getMessage());
        }
    }
}

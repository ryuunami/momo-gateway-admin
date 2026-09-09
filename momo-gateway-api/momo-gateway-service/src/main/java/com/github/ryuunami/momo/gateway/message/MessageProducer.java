package com.github.ryuunami.momo.gateway.message;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamRecords;
import org.springframework.data.redis.connection.stream.StringRecord;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/10/18 14:32
 */
@Component
@RequiredArgsConstructor
public class MessageProducer {

    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;

    public Mono<RecordId> sendMessage(String streamKey, Map<String, String> message){
        StringRecord record = StreamRecords.newRecord().ofStrings(message).withStreamKey(streamKey);
        return reactiveRedisTemplate.opsForStream().add(record);
    }
}

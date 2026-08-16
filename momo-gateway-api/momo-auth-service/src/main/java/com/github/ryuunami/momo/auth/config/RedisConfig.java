/**
 * @author authorNameX
 * @see
 * @since 1.0.0
 */
package com.github.ryuunami.momo.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisClusterConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.util.Arrays;
import java.util.List;

@Configuration
public class RedisConfig {

    @Value("${auth.redis.server}")
    private String redisServer;
    @Value("${auth.redis.password}")
    private String redisPassword;
    @Value("${auth.redis.database:0}")
    private int redisDatabase;

    @Bean
    public RedisConnectionFactory lettuceConnectionFactory() {
        if(redisServer.contains(",")){
            return getRedisClusterConnectionFactory();
        }else{
            return getRedisConnectionFactory();
        }
    }

    private RedisConnectionFactory getRedisConnectionFactory() {
        String redisHost;
        int redisPort;
        if(redisServer.contains(":")){
            redisHost = redisServer.split(":")[0];
            redisPort = Integer.parseInt(redisServer.split(":")[1]);
        }else{
            redisHost = redisServer;
            redisPort = 6379;
        }
        RedisStandaloneConfiguration server = new RedisStandaloneConfiguration(redisHost, redisPort);
        server.setPassword(redisPassword);
        server.setDatabase(redisDatabase);
        return new LettuceConnectionFactory(server);
    }

    private RedisConnectionFactory getRedisClusterConnectionFactory() {
       List<String> nodes = Arrays.asList(redisServer.split(","));
        RedisClusterConfiguration redisClusterConfiguration = new RedisClusterConfiguration(nodes);
        redisClusterConfiguration.setPassword(redisPassword);
        return new LettuceConnectionFactory(redisClusterConfiguration);
    }

    /**
     * 覆盖redis默认序列化器
     *
     * @param redisConnectionFactory
     * @author ryuunami
     * @return org.springframework.data.redis.core.RedisTemplate<java.lang.Object,java.lang.Object>
     */
    @Bean
    public RedisTemplate<Object, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory){
        RedisTemplate<Object, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(RedisSerializer.string());
        template.setHashKeySerializer(RedisSerializer.string());
        template.setValueSerializer(RedisSerializer.json());
        template.setHashValueSerializer(RedisSerializer.json());
        template.afterPropertiesSet();
        return template;
    }
}

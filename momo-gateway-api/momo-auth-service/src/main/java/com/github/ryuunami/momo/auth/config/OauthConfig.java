package com.github.ryuunami.momo.auth.config;

import com.github.ryuunami.momo.common.exception.ControllerExceptionHandler;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * <TODO description class purpose>
 *
 * @author ryuunami
 */
@Configuration
public class OauthConfig {

    @Bean
    public ControllerExceptionHandler controllerExceptionHandler(){
        return new ControllerExceptionHandler();
    }

    /**
     * querydsl QueryFactory
     *
     * @param entityManager
     * @author ryuunami
     */
    @Bean
    public JPAQueryFactory jpaQueryFactory(EntityManager entityManager) {
        return new JPAQueryFactory(entityManager);
    }


}

package com.github.ryuunami.momo.gateway.service;

import reactor.core.publisher.Mono;

public interface ResourceRoleService {

    /**
     * 增加访问地址和角色的关系到redis中
     * redis key: EX:AUTH:(GET\POST\DELETE\PUT\PATCH):(第一层路径，一般是项目名，润:/sys)
     * redis value，hash类型：Field: /sys/api/user/info    -> Value: AUTH_USER,AUTH_ADMIN
     * @return
     */
    Mono<Void> addUrlAndRoleToRedis();

}

package com.github.ryuunami.momo.gateway.service;

import com.github.ryuunami.momo.gateway.vo.ConfCodeVo;
import reactor.core.publisher.Mono;

import java.util.List;


/**
 * 配置代码表服务接口
 *
 * @author ryuunami
 */
public interface ConfCodeService {

    /**
     * 查找代码表数据
     *
     * @param codeType 代码表名称，枚举类CodeType中定义
     * @return java.util.List<cn.com.eui.exchange.gateway.vo.ConfCodeVo>
     */
    Mono<List<ConfCodeVo>> getCodeData(String codeType);

}

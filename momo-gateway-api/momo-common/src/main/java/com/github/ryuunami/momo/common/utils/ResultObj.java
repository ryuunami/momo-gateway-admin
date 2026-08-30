package com.github.ryuunami.momo.common.utils;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

/**
 * @author ryuunami
 */
@Schema(description = "对象结构api返回结果")
public record ResultObj<T>(
        @Schema(description = "内容") T content,
        @Schema(description = "元数据") Map<String, String> meta) {

    public ResultObj(T content) {
        this(content, null);
    }
}

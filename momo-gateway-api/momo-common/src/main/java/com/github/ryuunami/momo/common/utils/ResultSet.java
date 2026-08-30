package com.github.ryuunami.momo.common.utils;


import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;

@Schema(description = "列表结构api返回结果")
public record ResultSet<T>(
        @Schema(description = "内容") List<T> content,
        @Schema(description = "元数据") Map<String, String> meta){
    public ResultSet(List<T> content) {
        this(content, null);
    }
}

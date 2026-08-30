package com.github.ryuunami.momo.common.utils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

public class PageParameter {
    @Schema(description = "页编号,从1开始", defaultValue = "1")
    @Setter
    private int number = 1;

    @Getter
    @Setter
    @Schema(description = "页大小,默认10", defaultValue = "10")
    private int size = 10;

    public int getNumber() {
        return number < 1 ? 1 : number;
    }

    @JsonIgnore
    public int getOffset() {
        return number < 1 ? 0 : (number - 1) * size;
    }

}

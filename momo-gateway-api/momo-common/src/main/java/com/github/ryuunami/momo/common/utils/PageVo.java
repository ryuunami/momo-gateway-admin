package com.github.ryuunami.momo.common.utils;

import lombok.*;

import java.util.List;

/**
 * @author ryuunami
 */

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PageVo<T> {
    private PageInfoVo page;
    private List<T> content;
}

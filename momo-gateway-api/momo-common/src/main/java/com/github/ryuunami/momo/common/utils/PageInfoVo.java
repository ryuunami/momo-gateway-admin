package com.github.ryuunami.momo.common.utils;

import lombok.*;

/**
 * @author ryuunami
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PageInfoVo {
    private int size;
    private int number;
    private long totalElements;
    private long totalPages;
}

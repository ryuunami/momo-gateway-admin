package com.github.ryuunami.momo.gateway.utils;

import lombok.*;

/**
 * <TODO description class purpose>
 *
 * @author ryuunami
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilterModel {

    private String filterHeader;
    private String filterPosition;
    private String filterType;
    private String filterPath;
    private Integer orderNum;

}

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
public class ResponseModel {
    private String convertPath;
    private String convertType;
    private String processMethodCode;
    private String processMethodFixedValue;
}

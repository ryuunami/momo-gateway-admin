package com.github.ryuunami.momo.gateway.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 *
 * @author ryuunami
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UrlMethodPair {
    private String method;
    private String path;
}

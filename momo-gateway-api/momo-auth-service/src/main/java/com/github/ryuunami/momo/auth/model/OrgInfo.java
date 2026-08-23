package com.github.ryuunami.momo.auth.model;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * token机构模型
 *
 * @author ryuunami
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public class OrgInfo implements Serializable {
    private String orgId;
    private String orgName;
    private String orgCode;
    private String orgKind;
}

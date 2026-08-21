package com.github.ryuunami.momo.model.vo.search;

import com.github.ryuunami.momo.model.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 客户端管理查询条件
 */
@Getter
@Setter
@Schema(description = "客户端管理查询条件")
public class ClientManagePageSearch extends PageParameter {

    private static final long serialVersionUID = 1L;

    @Schema(description = "客户端ID")
    private String clientId;

    @Schema(description = "客户端名称(对应oauth2_registered_client.client_name)")
    private String clientName;

}

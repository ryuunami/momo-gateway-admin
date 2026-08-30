package com.github.ryuunami.momo.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 客户端管理 VO
 */
@Getter
@Setter
@Schema(description = "客户端管理简化 VO")
public class ClientTidyVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "客户端ID")
    private String clientId;

    @Schema(description = "客户端名称(对应oauth2_registered_client.client_name)")
    private String clientName;

}

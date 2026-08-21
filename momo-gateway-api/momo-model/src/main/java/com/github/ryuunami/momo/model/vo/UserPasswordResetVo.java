package com.github.ryuunami.momo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 用户重置密码 VO
 *
 * @author ryuunami
 */
@Getter
@Setter
@Schema(description = "用户重置密码 VO")
public class UserPasswordResetVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID（路径传参时可不传）")
    private String userId;

    @NotBlank(message = "新密码不能为空")
    @Schema(description = "新密码")
    private String newPassword;
}

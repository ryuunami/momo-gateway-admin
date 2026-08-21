package com.github.ryuunami.momo.model.vo.search;

import com.github.ryuunami.momo.model.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 用户查询条件
 */
@Getter
@Setter
@Schema(description = "用户分页查询条件")
public class UserPageSearch extends PageParameter {

    @Schema(description = "用户名称")
    private String userName;

    @Schema(description = "登录ID")
    private String loginId;

    @Schema(description = "机构ID")
    private String orgId;

    @Schema(description = "手机号")
    private String mobile;

}

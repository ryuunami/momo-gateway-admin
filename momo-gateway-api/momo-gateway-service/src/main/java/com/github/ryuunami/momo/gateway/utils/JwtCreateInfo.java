package com.github.ryuunami.momo.gateway.utils;

import lombok.*;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/11/2 14:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class JwtCreateInfo {
    /**
     * 用户ID(为空沿用原令牌信息)
     */
    private String userId;

    /**
     * 登录ID(为空沿用原令牌信息)
     */
    private String loginId;

    /**
     * 用户姓名(为空沿用原令牌信息)
     */
    private String userName;

    /**
     * 机构ID(为空沿用原令牌信息)
     */
    private String orgId;

    /**
     * 机构代码(为空沿用原令牌信息)
     */
    private String orgCode;

    /**
     * 机构名称(为空沿用原令牌信息)
     */
    private String orgName;

    /**
     * 角色(多个逗号分割，为空沿用原令牌信息)
     */
    private String roles;

    /**
     * 客户端ID(为空沿用原令牌信息)
     */
    private String clientId;

    /**
     * 访问范围(多个逗号分割，为空沿用原令牌信息)
     */
    private String scope;

}

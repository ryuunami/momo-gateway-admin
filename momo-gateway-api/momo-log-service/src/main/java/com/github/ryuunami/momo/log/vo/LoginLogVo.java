package com.github.ryuunami.momo.log.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2024/2/18 18:21
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginLogVo {
    @Schema(title = "登录日志id")
    private String loginLogId;
    @Schema(title = "请求时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime dataTime;
    @Schema(title = "用户ID")
    private String userId;
    @Schema(title = "用户姓名")
    private String userName;
    @Schema(title = "登录ID")
    private String loginId;
    @Schema(title = "机构ID")
    private String orgId;
    @Schema(title = "机构代码")
    private String orgCode;
    @Schema(title = "机构名称")
    private String orgName;
    @Schema(title = "角色")
    private String roles;
    @Schema(title = "客户端ID")
    private String clientId;
    @Schema(title = "服务地址")
    private String serverAddress;
    @Schema(title = "访问路径")
    private String path;
    @Schema(title = "请求方法")
    private String method;
    @Schema(title = "请求IP")
    private String ip;
    @Schema(title = "客户浏览器/设备")
    private String userAgent;
    @Schema(title = "令牌信息")
    private String token;
    @Schema(title = "响应代码")
    private Integer code;
    @Schema(title = "响应时长")
    private Integer time;
    @Schema(title = "请求日志接收时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime receiveTime;
}

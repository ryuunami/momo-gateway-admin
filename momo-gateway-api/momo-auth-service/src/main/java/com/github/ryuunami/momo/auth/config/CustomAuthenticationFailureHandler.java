package com.github.ryuunami.momo.auth.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.util.StringUtils;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;

/**
 * 认证失败处理器
 *
 * @author ryuunami
 */
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
        problemDetail.setTitle("权限认证错误");
        problemDetail.setDetail(getMessage(request, exception));
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("utf-8");
        response.setHeader("content-type", MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().println(objectMapper.writeValueAsString(problemDetail));
    }

    /**
     * 转换 AuthenticationException 中的异常到人性化的 ProblemDetail Message 中
     *
     * @param request   HTTP 请求对象，用于获取 grant_type 等上下文
     * @param exception 认证异常
     * @return 友好中文提示
     */
    private String getMessage(HttpServletRequest request, AuthenticationException exception) {
        if (exception instanceof OAuth2AuthenticationException oauth2Exception) {
            OAuth2Error error = oauth2Exception.getError();
            String description = error.getDescription();
            String errorCode = error.getErrorCode();

            // 如果已有明确自定义的业务描述（非默认模板格式），优先使用
            if (StringUtils.hasText(description) && !description.startsWith("[") && !description.equalsIgnoreCase(errorCode)) {
                return description;
            }

            String grantType = request.getParameter(OAuth2ParameterNames.GRANT_TYPE);

            return switch (errorCode) {
                case OAuth2ErrorCodes.INVALID_GRANT -> {
                    if ("authorization_code".equalsIgnoreCase(grantType)) {
                        yield "授权码已失效、已过期或已被使用(INVALID_GRANT)";
                    } else if ("password".equalsIgnoreCase(grantType)) {
                        yield "用户名或密码错误(INVALID_GRANT)";
                    } else if ("refresh_token".equalsIgnoreCase(grantType)) {
                        yield "刷新令牌无效或已过期(INVALID_GRANT)";
                    }
                    yield "无效的授权凭证(INVALID_GRANT)";
                }
                case OAuth2ErrorCodes.INVALID_CLIENT -> "客户端认证失败或客户端不存在(INVALID_CLIENT)";
                case OAuth2ErrorCodes.UNAUTHORIZED_CLIENT -> "该客户端未被授权使用当前授权模式(UNAUTHORIZED_CLIENT)";
                case OAuth2ErrorCodes.INVALID_REDIRECT_URI -> "重定向地址不匹配或未在客户端白名单中(INVALID_REDIRECT_URI)";
                case OAuth2ErrorCodes.INVALID_SCOPE -> "请求的作用域(Scope)无效或客户端未配置该权限(INVALID_SCOPE)";
                case OAuth2ErrorCodes.INSUFFICIENT_SCOPE -> "当前令牌作用域不足，无权访问该资源(INSUFFICIENT_SCOPE)";
                case OAuth2ErrorCodes.INVALID_TOKEN -> "访问令牌无效、签名错误或已过期(INVALID_TOKEN)";
                case OAuth2ErrorCodes.INVALID_REQUEST -> {
                    if (StringUtils.hasText(description)) {
                        yield "请求参数错误: " + description;
                    }
                    yield "无效的请求参数(INVALID_REQUEST)";
                }
                case OAuth2ErrorCodes.UNSUPPORTED_GRANT_TYPE -> "不支持的授权模式: " + (grantType != null ? grantType : "");
                case OAuth2ErrorCodes.UNSUPPORTED_RESPONSE_TYPE -> "不支持的响应类型(UNSUPPORTED_RESPONSE_TYPE)";
                case OAuth2ErrorCodes.UNSUPPORTED_TOKEN_TYPE -> "不支持的令牌类型(UNSUPPORTED_TOKEN_TYPE)";
                case OAuth2ErrorCodes.ACCESS_DENIED -> "访问被拒绝(ACCESS_DENIED)";
                case OAuth2ErrorCodes.SERVER_ERROR -> "认证服务器内部错误(SERVER_ERROR)";
                case OAuth2ErrorCodes.TEMPORARILY_UNAVAILABLE -> "认证服务暂时不可用(TEMPORARILY_UNAVAILABLE)";
                default -> StringUtils.hasText(description) ? description : errorCode;
            };
        }

        if (StringUtils.hasText(exception.getMessage())) {
            return exception.getMessage();
        }
        return "认证失败";
    }
}

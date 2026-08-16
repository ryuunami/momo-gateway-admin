package com.github.ryuunami.momo.auth.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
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

    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
        problemDetail.setTitle("权限认证错误");
        problemDetail.setDetail(getMessage(exception));
        problemDetail.setInstance(URI.create("/auth2/token"));
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("utf-8");
        response.setHeader("content-type", MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.getWriter().println(objectMapper.writeValueAsString(problemDetail));
    }

    /**
     * 转换AuthenticationException中的异常到ProblemDetail的Message中
     *
     * @param exception
     * @return java.lang.String
     * @author ryuunami
     */
    private String getMessage(AuthenticationException exception) {
        if (StringUtils.hasText(exception.getMessage())) {
            return exception.getMessage();
        }
        if (exception instanceof OAuth2AuthenticationException) {
            OAuth2AuthenticationException oauth2Exception = (OAuth2AuthenticationException) exception;
            return switch (oauth2Exception.getError().getErrorCode()) {
                case OAuth2ErrorCodes.INVALID_REQUEST -> "无效请求(INVALID_REQUEST)";
                case OAuth2ErrorCodes.UNAUTHORIZED_CLIENT -> "未授权客户端(UNAUTHORIZED_CLIENT)";
                case OAuth2ErrorCodes.ACCESS_DENIED -> "拒绝访问(ACCESS_DENIED)";
                case OAuth2ErrorCodes.UNSUPPORTED_RESPONSE_TYPE -> "不支持的响应类型(UNSUPPORTED_RESPONSE_TYPE)";
                case OAuth2ErrorCodes.INVALID_SCOPE -> "无效的作用域(INVALID_SCOPE)";
                case OAuth2ErrorCodes.INSUFFICIENT_SCOPE -> "作用域不足(INSUFFICIENT_SCOPE)";
                case OAuth2ErrorCodes.INVALID_TOKEN -> "无效的令牌(INVALID_TOKEN)";
                case OAuth2ErrorCodes.SERVER_ERROR -> "服务器错误(SERVER_ERROR)";
                case OAuth2ErrorCodes.TEMPORARILY_UNAVAILABLE -> "暂时不可用(TEMPORARILY_UNAVAILABLE)";
                case OAuth2ErrorCodes.INVALID_CLIENT -> "无效的客户端(INVALID_CLIENT)";
                case OAuth2ErrorCodes.INVALID_GRANT -> "无效的授权(INVALID_GRANT)";
                case OAuth2ErrorCodes.UNSUPPORTED_GRANT_TYPE -> "不支持的授权类型(UNSUPPORTED_GRANT_TYPE)";
                case OAuth2ErrorCodes.UNSUPPORTED_TOKEN_TYPE -> "不支持的令牌类型(UNSUPPORTED_TOKEN_TYPE)";
                case OAuth2ErrorCodes.INVALID_REDIRECT_URI -> "无效的重定向 URI(INVALID_REDIRECT_URI)";
                default -> "";
            };
        }
        return "";
    }
}

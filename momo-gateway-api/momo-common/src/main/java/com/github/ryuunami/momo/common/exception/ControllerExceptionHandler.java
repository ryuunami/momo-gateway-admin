package com.github.ryuunami.momo.common.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.support.WebExchangeBindException;

import java.net.URI;
import java.nio.file.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
public class ControllerExceptionHandler {

    @ExceptionHandler(CommonBadRequestException.class)
    public ProblemDetail badRequestExceptionException(CommonBadRequestException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("错误的请求");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/400"));
        return problemDetail;
    }

    @ExceptionHandler(CommonConflictException.class)
    public ProblemDetail conflictExceptionException(CommonConflictException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problemDetail.setTitle("服务器无法处理请求");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/409"));
        return problemDetail;
    }

    @ExceptionHandler(CommonUnprocessableEntityException.class)
    public ProblemDetail unprocessableEntityExceptionException(CommonUnprocessableEntityException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        problemDetail.setTitle("错误的请求");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/422"));
        return problemDetail;
    }

    @ExceptionHandler(CommonResourceNotFoundException.class)
    public ProblemDetail resourceNotFoundException(CommonResourceNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        problemDetail.setTitle("未找到资源");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/404"));
        return problemDetail;
    }

    @ExceptionHandler(BindException.class)
    public ProblemDetail bindExceptionHandler(BindException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        String collect = fieldErrors.stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining(","));
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("参数绑定异常");
        problemDetail.setDetail(ex.getMessage() + "," + collect);
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/400"));
        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        String collect = fieldErrors.stream()
                .map(e -> e.getField() + ":" + e.getDefaultMessage())
                .collect(Collectors.joining(","));
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("参数验证异常");
//        problemDetail.setDetail(ex.getMessage() + "," + collect);
        problemDetail.setDetail(collect);
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/400"));
        return problemDetail;
    }

    // 处理单个参数校验失败抛出的异常
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail constraintViolationExceptionHandler(ConstraintViolationException ex) {
        Set<ConstraintViolation<?>> constraintViolations = ex.getConstraintViolations();
        List<String> collect = constraintViolations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toList());
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("数据验证异常");
        problemDetail.setDetail(ex.getMessage() + "," + collect);
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/400"));
        return problemDetail;
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public ProblemDetail webExchangeBindExceptionHandler(WebExchangeBindException ex) {
        Object[] detailMessageArguments = ex.getDetailMessageArguments();
        StringBuilder sb = new StringBuilder();
        for (Object detailMessageArgument : detailMessageArguments) {
            for (String s : (ArrayList<String>) detailMessageArgument) {
                sb.append("  ").append(s);
            }
        }
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("数据验证异常");
        problemDetail.setDetail(sb.toString());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/400"));
        return problemDetail;
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail accessDeniedExceptionHandler(AccessDeniedException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        problemDetail.setTitle("拒绝访问");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/403"));
        return problemDetail;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail globalExceptionHandler(Exception ex) {
        // 添加这行代码打印完整错误堆栈
        log.error("系统运行发生未捕获异常: ", ex);
        Throwable root = ex;
        while (root != null) {
            if (root instanceof ConstraintViolationException cve) {
                return constraintViolationExceptionHandler(cve);
            }
            if (root.getCause() == root || root.getCause() == null) {
                break;
            }
            root = root.getCause();
        }
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        problemDetail.setTitle("服务异常");
        problemDetail.setDetail(root != null ? root.getMessage() : ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/500"));
        return problemDetail;
    }
}

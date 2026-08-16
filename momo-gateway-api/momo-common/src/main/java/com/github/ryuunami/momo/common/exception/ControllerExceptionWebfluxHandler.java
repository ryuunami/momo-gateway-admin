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
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.nio.file.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
public class ControllerExceptionWebfluxHandler {

    @ExceptionHandler(CommonBadRequestException.class)
    public Mono<ProblemDetail> badRequestExceptionException(CommonBadRequestException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("错误的请求");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/400"));
        return Mono.just(problemDetail);
    }

    @ExceptionHandler(CommonConflictException.class)
    public Mono<ProblemDetail> conflictExceptionException(CommonConflictException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problemDetail.setTitle("服务器无法处理请求");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/409"));
        return Mono.just(problemDetail);
    }

    @ExceptionHandler(CommonUnprocessableEntityException.class)
    public Mono<ProblemDetail> unprocessableEntityExceptionException(CommonUnprocessableEntityException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_CONTENT);
        problemDetail.setTitle("错误的请求");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/422"));
        return Mono.just(problemDetail);
    }

    @ExceptionHandler(CommonResourceNotFoundException.class)
    public Mono<ProblemDetail> resourceNotFoundException(CommonResourceNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        problemDetail.setTitle("未找到资源");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/404"));
        return Mono.just(problemDetail);
    }

    @ExceptionHandler(BindException.class)
    public Mono<ProblemDetail> bindExceptionHandler(BindException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        String collect = fieldErrors.stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining(","));
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("参数绑定异常");
        problemDetail.setDetail(ex.getMessage() + "," + collect);
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/400"));
        return Mono.just(problemDetail);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Mono<ProblemDetail> methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        String collect = fieldErrors.stream()
                .map(e -> e.getField() + ":" + e.getDefaultMessage())
                .collect(Collectors.joining(","));
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("参数验证异常");
        problemDetail.setDetail(ex.getMessage() + "," + collect);
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/400"));
        return Mono.just(problemDetail);
    }

    // 处理单个参数校验失败抛出的异常
    @ExceptionHandler(ConstraintViolationException.class)
    public Mono<ProblemDetail> constraintViolationExceptionHandler(ConstraintViolationException ex) {
        Set<ConstraintViolation<?>> constraintViolations = ex.getConstraintViolations();
        List<String> collect = constraintViolations.stream()
                .map(ConstraintViolation::getMessage)
                .toList();
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("数据验证异常");
        problemDetail.setDetail(ex.getMessage() + "," + collect);
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/400"));
        return Mono.just(problemDetail);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ProblemDetail> webExchangeBindExceptionHandler(WebExchangeBindException ex) {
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
        return Mono.just(problemDetail);
    }
    @ExceptionHandler(AccessDeniedException.class)
    public Mono<ProblemDetail> accessDeniedExceptionHandler(ConstraintViolationException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        problemDetail.setTitle("拒绝访问");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/403"));
        return Mono.just(problemDetail);
    }

    @ExceptionHandler(WebClientResponseException.ServiceUnavailable.class)
    public Mono<ProblemDetail> serviceUnavailableHandler(WebClientResponseException.ServiceUnavailable ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.SERVICE_UNAVAILABLE);
        problemDetail.setTitle("服务访问异常");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/503"));
        return Mono.just(problemDetail);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Mono<ProblemDetail> noResourceNotFoundException(NoResourceFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        problemDetail.setTitle("未找到地址资源");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/404"));
        return Mono.just(problemDetail);
    }

    @ExceptionHandler(Exception.class)
    public Mono<ProblemDetail> globalExceptionHandler(Exception ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        problemDetail.setTitle("服务异常");
        problemDetail.setDetail(ex.getMessage());
        problemDetail.setType(URI.create("https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status/500"));
        return Mono.just(problemDetail);
    }
}

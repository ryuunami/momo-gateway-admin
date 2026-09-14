package com.github.ryuunami.momo.common.utils;

import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 响应式响应体返回公共包装类
 *
 * @author ryuunami
 */
public class ResponseFlux {

    /**
     * 单个对象成功响应（包装为 ResultObj）
     *
     * @param body 单个对象 Mono
     * @param <T>  数据类型
     * @return Mono<ResponseEntity<ResultObj<T>>>
     */
    public static <T> Mono<ResponseEntity<ResultObj<T>>> ok(Mono<T> body) {
        return body.map(b -> ResponseEntity.ok(new ResultObj<>(b)));
    }

    /**
     * 单个对象成功响应并附带元数据（包装为 ResultObj）
     *
     * @param body 单个对象 Mono
     * @param meta 元数据
     * @param <T>  数据类型
     * @return Mono<ResponseEntity<ResultObj<T>>>
     */
    public static <T> Mono<ResponseEntity<ResultObj<T>>> ok(Mono<T> body, Map<String, String> meta) {
        return body.map(b -> ResponseEntity.ok(new ResultObj<>(b, meta)));
    }

    /**
     * 数据流成功响应（包装为 Flux<ResultObj<T>> 流式返回）
     *
     * @param body 数据流 Flux
     * @param <T>  数据类型
     * @return Flux<ResultObj<T>>
     */
    public static <T> Flux<ResultObj<T>> ok(Flux<T> body) {
        return body.map(ResultObj::new);
    }

    /**
     * 数据流成功响应并附带元数据（包装为 Flux<ResultObj<T>> 流式返回）
     *
     * @param body 数据流 Flux
     * @param meta 元数据
     * @param <T>  数据类型
     * @return Flux<ResultObj<T>>
     */
    public static <T> Flux<ResultObj<T>> ok(Flux<T> body, Map<String, String> meta) {
        return body.map(b -> new ResultObj<>(b, meta));
    }

    /**
     * 将 Flux 数据流收集为列表并包装为 ResultSet 响应
     *
     * @param body 数据流 Flux
     * @param <T>  元素类型
     * @return Mono<ResponseEntity<ResultSet<T>>>
     */
    public static <T> Mono<ResponseEntity<ResultSet<T>>> okList(Flux<T> body) {
        return body.collectList().map(list -> ResponseEntity.ok(new ResultSet<>(list)));
    }

    /**
     * 将 Flux 数据流收集为列表并附带元数据包装为 ResultSet 响应
     *
     * @param body 数据流 Flux
     * @param meta 元数据
     * @param <T>  元素类型
     * @return Mono<ResponseEntity<ResultSet<T>>>
     */
    public static <T> Mono<ResponseEntity<ResultSet<T>>> okList(Flux<T> body, Map<String, String> meta) {
        return body.collectList().map(list -> ResponseEntity.ok(new ResultSet<>(list, meta)));
    }

    /**
     * 列表对象 Mono 包装为 ResultSet 响应
     *
     * @param body 列表 Mono
     * @param <T>  元素类型
     * @return Mono<ResponseEntity<ResultSet<T>>>
     */
    public static <T> Mono<ResponseEntity<ResultSet<T>>> okList(Mono<List<T>> body) {
        return body.map(list -> ResponseEntity.ok(new ResultSet<>(list)));
    }

    /**
     * 列表对象 Mono 并附带元数据包装为 ResultSet 响应
     *
     * @param body 列表 Mono
     * @param meta 元数据
     * @param <T>  元素类型
     * @return Mono<ResponseEntity<ResultSet<T>>>
     */
    public static <T> Mono<ResponseEntity<ResultSet<T>>> okList(Mono<List<T>> body, Map<String, String> meta) {
        return body.map(list -> ResponseEntity.ok(new ResultSet<>(list, meta)));
    }

    /**
     * 分页对象 Mono 成功响应
     *
     * @param body 分页对象 Mono
     * @param <T>  元素类型
     * @return Mono<ResponseEntity<PagedModel<T>>>
     */
    public static <T> Mono<ResponseEntity<PagedModel<T>>> okPage(Mono<PagedModel<T>> body) {
        return body.map(ResponseEntity::ok);
    }

    /**
     * 204 No Content 空响应
     *
     * @return Mono<ResponseEntity<Void>>
     */
    public static Mono<ResponseEntity<Void>> noContent() {
        return Mono.just(ResponseEntity.noContent().build());
    }

    /**
     * 操作完成后返回 204 No Content 空响应
     *
     * @param trigger 前置操作 Mono
     * @return Mono<ResponseEntity<Void>>
     */
    public static Mono<ResponseEntity<Void>> noContent(Mono<?> trigger) {
        return trigger.then(Mono.defer(() -> Mono.just(ResponseEntity.noContent().build())));
    }

    /**
     * 201 Created 响应（带自定义 Header，包装为 ResultObj）
     *
     * @param body    单个对象 Mono
     * @param headers 响应头
     * @param <T>     数据类型
     * @return Mono<ResponseEntity<ResultObj<T>>>
     */
    public static <T> Mono<ResponseEntity<ResultObj<T>>> created(Mono<T> body, HttpHeaders headers) {
        return body.map(b -> new ResponseEntity<>(new ResultObj<>(b), headers, HttpStatus.CREATED));
    }

    /**
     * 201 Created 响应（根据 URI path 和固定 id 生成 Location 头）
     *
     * @param body 单个对象 Mono
     * @param path URI 模板路径
     * @param id   资源 ID
     * @param <T>  数据类型
     * @return Mono<ResponseEntity<ResultObj<T>>>
     */
    public static <T> Mono<ResponseEntity<ResultObj<T>>> created(Mono<T> body, String path, String id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(UriComponentsBuilder.newInstance().path(path)
                .buildAndExpand(id).toUri());
        return created(body, headers);
    }

    /**
     * 201 Created 响应（从 body 异步提取 ID 生成 Location 头）
     *
     * @param body        单个对象 Mono
     * @param path        URI 模板路径（如 "/api/user/{id}"）
     * @param idExtractor 从实体对象提取 ID 的函数
     * @param <T>         数据类型
     * @return Mono<ResponseEntity<ResultObj<T>>>
     */
    public static <T> Mono<ResponseEntity<ResultObj<T>>> created(Mono<T> body, String path, Function<T, ?> idExtractor) {
        return body.map(b -> {
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(UriComponentsBuilder.newInstance().path(path)
                    .buildAndExpand(idExtractor.apply(b)).toUri());
            return new ResponseEntity<>(new ResultObj<>(b), headers, HttpStatus.CREATED);
        });
    }

}

package com.github.ryuunami.momo.common.utils;

import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

/**
 * 响应体返回公共包装类
 *
 * @author ryuunami
 */

public class ResponseInfo {

    public static <T> ResponseEntity<ResultObj<T>> ok(T body) {
        return ResponseEntity.ok(new ResultObj<>(body));
    }

    public static <T> ResponseEntity<ResultSet<T>> ok(List<T> body) {
        return ResponseEntity.ok(new ResultSet<>(body));
    }

    public static <T> ResponseEntity<ResultObj<T>> ok(T body, Map<String, String> meta) {
        return ResponseEntity.ok(new ResultObj<>(body, meta));
    }

    public static <T> ResponseEntity<ResultSet<T>> ok(List<T> body, Map<String, String> meta) {
        return ResponseEntity.ok(new ResultSet<>(body, meta));
    }

    public static <T> ResponseEntity<PagedModel<T>> ok(PagedModel<T> body) {
        return ResponseEntity.ok(body);
    }

    public static ResponseEntity<Void> noContent() {
        return ResponseEntity.noContent().build();
    }

    public static <T> ResponseEntity<ResultObj<T>> created(T body, HttpHeaders headers) {
        return new ResponseEntity<>(new ResultObj<>(body), headers, HttpStatus.CREATED);
    }

    public static <T> ResponseEntity<ResultObj<T>> created(T body, String path, String id) {
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(UriComponentsBuilder.newInstance().path(path)
                .buildAndExpand(id).toUri());
        return new ResponseEntity<>(new ResultObj<>(body), headers, HttpStatus.CREATED);
    }

}

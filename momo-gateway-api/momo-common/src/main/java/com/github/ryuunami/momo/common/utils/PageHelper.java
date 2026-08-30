package com.github.ryuunami.momo.common.utils;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;

import java.util.List;

/**
 * 分页辅助类
 *
 * @author ryuunami
 */
public class PageHelper {
    public static <T> PagedModel<T> of(List<T> content, int number, int size, long totalElements) {
        return new PagedModel<>(new PageImpl<>(
                content,
                PageRequest.of(number - 1, size),
                totalElements
        ));
    }

    public static <T> PageVo<T> ofVo(List<T> content, int number, int size, long totalElements) {
        PageVo<T> pageVo = new PageVo<>();
        pageVo.setContent(content);
        pageVo.setPage(PageInfoVo.builder()
                .number(number)
                .totalPages(size == 0 ? 1 : (int) Math.ceil((double) totalElements / (double) size))
                .totalElements(totalElements)
                .size(size)
                .build());
        return pageVo;
    }
}

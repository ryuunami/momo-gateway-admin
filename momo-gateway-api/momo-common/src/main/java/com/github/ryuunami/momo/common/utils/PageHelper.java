package com.github.ryuunami.momo.common.utils;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * 分页辅助类
 *
 * @author ryuunami
 * @version 1.0
 */
public class PageHelper<T> extends PageImpl<T> {

    @JsonCreator
    public PageHelper(@JsonProperty("content") List<T> content,
                      int number,
                      @JsonProperty("size") int size,
                      @JsonProperty("totalElements") Long totalElements) {
        super(content, PageRequest.of(number, size), totalElements);
    }


    @JsonIgnore
    public Pageable pageable;

    @JsonIgnore
    public Sort sort;

    @JsonIgnore
    public int number;

    @JsonProperty("index")
    public int index;


    public int getIndex(){
        return super.getNumber() + 1;
    }
}

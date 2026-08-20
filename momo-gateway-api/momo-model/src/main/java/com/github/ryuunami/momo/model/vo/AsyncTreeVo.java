package com.github.ryuunami.momo.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;

/**
 * 树形数据模型
 *
 * @author ryuunami
 */
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(title = "异步树返回结构")
public class AsyncTreeVo implements Serializable {
    private String id;
    private String label;
    private Boolean isLeaf;
    private Boolean children;
}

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
@Schema(title = "静态树形数据vo")
public class TreeListVo implements Serializable {
    private String id;
    private String pid;
    private String label;
}

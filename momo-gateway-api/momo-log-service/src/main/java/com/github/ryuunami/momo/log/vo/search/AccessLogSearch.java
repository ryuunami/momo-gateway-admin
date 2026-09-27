package com.github.ryuunami.momo.log.vo.search;

import com.github.ryuunami.momo.common.utils.PageParameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;

/**
 * access log search
 *
 * @author ryuunami
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Tag(name = "日志查询Vo")
public class AccessLogSearch extends PageParameter {
    @Schema(title = "客户端ID")
    private String clientId;
    @Schema(title = "地址")
    private String path;
    @Schema(title = "登录名称")
    private String loginId;
    @Schema(title = "机构名称")
    private String orgCode;
    @Schema(title = "请求方式")
    private String method;
    @Schema(title = "开始时间，yyyy-MM-dd HH:mm:ss形式")
    private String start;
    @Schema(title = "结束时间，yyyy-MM-dd HH:mm:ss形式")
    private String end;
}

package com.github.ryuunami.momo.gateway.utils;

/**
 * 定义路由中传值
 * @author ryuunami
 */
public enum RouteKeyUtils {

    GA("_genkey_A", "路由中K-V中默认前缀"),
    GA1("_genkey_A1", "路由中K-V中默认前缀1"),
    GA2("_genkey_A2", "路由中K-V中默认前缀2"),
    GA3("_genkey_A3", "路由中K-V中默认前缀3"),
    GA4("_genkey_A4", "路由中K-V中默认前缀4"),
    GA5("_genkey_A5", "路由中K-V中默认前缀5"),
    GA6("_genkey_A6", "路由中K-V中默认前缀6"),
    GA7("_genkey_A7", "路由中K-V中默认前缀7"),
    GA8("_genkey_A8", "路由中K-V中默认前缀8"),
    GA9("_genkey_A9", "路由中K-V中默认前缀9"),
    STRIP_PREFIX("StripPrefix", "去除路径前缀过滤器"),
    REWRITE_URL("RewritePath", "重写路径过滤器"),
    REQUEST_RATE_LIMITER("RequestRateLimiter", "请求限流过滤器"),
    SUB_ROUTE("CustomSubRouteGatewayFilter", "子路由重写过滤器"),
    ROUTE_NAVIGATION("CustomRouteNavigationGatewayFilter", "路由导航过滤器"),
    MODIFY_AUTHORIZATION("CustomModifyAuthorizationGatewayFilter", "修改授权信息(令牌替换)过滤器"),
    MODIFY_REQUEST_HEADER("CustomModifyRequestHeaderGatewayFilter", "修改请求头信息过滤器"),
    MODIFY_REQUEST_PARAMETER("CustomModifyRequestParameterGatewayFilter", "修改请求参数信息过滤器"),
    REWRITE_PATH("CustomRewritePathGatewayFilter", "路径参数转换过滤器"),
    MODIFY_REQUEST_BODY("CustomModifyRequestBodyFilter", "修改请求体过滤器"),
    MODIFY_RESPONSE_BODY("CustomModifyResponseBodyFilter", "修改响应体过滤器"),
    FILTER_RESPONSE_BODY("CustomFilterResponseBodyFilter", "过滤响应体过滤器"),
    FILTER_REQUEST_PARAM("CustomFilterRequestParamFilter", "过滤请求参数过滤器");



    private final String key;
    private final String desc;

    RouteKeyUtils(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }

    public String key() {
        return this.key;
    }

    public String desc() {
        return this.desc;
    }

    public String val() {
        return this.key;
    }

    public String toString() {
        return this.key + " " + this.desc;
    }

    public boolean eq(String str) {
        return this.key.equals(str);
    }
}

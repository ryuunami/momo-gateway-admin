package com.github.ryuunami.momo.gateway.utils;

import cn.com.eui.exchange.gateway.entity.*;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * <TODO description class purpose>
 *
 * @author bo.liu
 * @version 1.0
 * @since 2023/10/19 13:57
 */
public class RouteUtil {
    public static String md5Info(InterfaceModel route) {
        List<BusinessSubModel> subs = route.getBusinessSubs();
        List<HeaderModel> headers = route.getHeaders();
        List<ParamModel> params = route.getParams();
        List<PathModel> paths = route.getPaths();
        List<RequestModel> requests = route.getRequests();
        List<ResponseModel> responses = route.getResponses();
        List<FilterModel> filters = route.getFilters();
        StringBuilder md5Build = new StringBuilder(route.getBusinessId());
        md5Build.append(",").append(route.getBaseUrl())
                .append(",").append(route.getRegionCode() == null ? "" : route.getRegionCode())
                .append(",").append(route.getSubRouteType() == null ? "" : route.getSubRouteType())
                .append(",").append(route.getRequestPath())
                .append(",").append(route.getRequestHeader() == null ? "" : route.getRequestHeader())
                .append(",").append(route.getAllowUnauthorized() == null ? "" : route.getAllowUnauthorized())
                .append(",").append(route.getRequestMethod() == null ? "" : route.getRequestMethod())
                .append(",").append(route.getOrderNum() == null ? "" : route.getOrderNum());
        if (checkIntegerNull(route.getStripPrefix())) {
            md5Build.append(",").append(route.getStripPrefix().toString());
        }
        if (checkStringNull(route.getRewriteUrl())) {
            md5Build.append(",").append(route.getRewriteUrl());
        }
        if (checkStringNull(route.getLimiterResolver())) {
            md5Build.append(",").append(route.getLimiterResolver().toString());
        }
        if (checkIntegerNull(route.getLimiterReplenishRate())) {
            md5Build.append(",").append(route.getLimiterReplenishRate().toString());
        }
        if (checkIntegerNull(route.getLimiterBurstCapacity())) {
            md5Build.append(",").append(route.getLimiterBurstCapacity().toString());
        }
        if (checkIntegerNull(route.getLimiterRequestedTokens())) {
            md5Build.append(",").append(route.getLimiterRequestedTokens().toString());
        }
        if (checkStringNull(route.getLimiterClients())) {
            md5Build.append(",").append(route.getLimiterClients().toString());
        }

        if (StringUtils.hasText(route.getAuthorityConvertMode())) {
            md5Build.append(",").append(route.getAuthorityConvertMode())
                    .append(",").append(route.getBusinessId() == null ? "" : route.getBusinessId())
                    .append(",").append(route.getAuthorityFixedValue() == null ? "" : route.getAuthorityFixedValue());
        }
        if (checkListNull(subs)) {
            subs.forEach(sub -> md5Build.append(",").append(sub.getBusinessSubName() == null ? "" : sub.getBusinessSubName())
                    .append(",").append(sub.getBaseUrl() == null ? "" : sub.getBaseUrl())
                    .append(",").append(sub.getRegionCode() == null ? "" : sub.getRegionCode()));

        }
        if (checkListNull(headers)) {
            headers.forEach(header -> md5Build.append(",").append(header.getHeaderKey() == null ? "" : header.getHeaderKey())
                    .append(",").append(header.getHeaderValue() == null ? "" : header.getHeaderValue()));
        }
        if (checkListNull(params)) {
            params.forEach(param -> md5Build.append(",").append(param.getConvertType() == null ? "" : param.getConvertType())
                    .append(",").append(param.getParamName() == null ? "" : param.getParamName())
                    .append(",").append(param.getProcessMethodCode() == null ? "" : param.getProcessMethodCode())
                    .append(",").append(param.getProcessMethodFixedValue() == null ? "" : param.getProcessMethodFixedValue()));
        }
        if (checkListNull(paths)) {
            paths.forEach(path -> md5Build.append(",").append(path.getConvertType() == null ? "" : path.getConvertType())
                    .append(",").append(path.getPathPosition() == null ? "" : path.getPathPosition())
                    .append(",").append(path.getProcessMethodCode() == null ? "" : path.getProcessMethodCode())
                    .append(",").append(path.getProcessMethodFixedValue() == null ? "" : path.getProcessMethodFixedValue()));
        }
        if (checkListNull(requests)) {
            requests.forEach(request -> md5Build.append(",").append(request.getConvertType() == null ? "" : request.getConvertType())
                    .append(",").append(request.getConvertPath() == null ? "" : request.getConvertPath())
                    .append(",").append(request.getProcessMethodCode() == null ? "" : request.getProcessMethodCode())
                    .append(",").append(request.getProcessMethodFixedValue() == null ? "" : request.getProcessMethodFixedValue()));
        }
        if (checkListNull(responses)) {
            responses.forEach(response -> md5Build.append(",").append(response.getConvertType() == null ? "" : response.getConvertType())
                    .append(",").append(response.getConvertPath() == null ? "" : response.getConvertPath())
                    .append(",").append(response.getProcessMethodCode() == null ? "" : response.getProcessMethodCode())
                    .append(",").append(response.getProcessMethodFixedValue() == null ? "" : response.getProcessMethodFixedValue()));
        }
        if (checkListNull(filters)) {
            filters.forEach(
                    filter -> md5Build.append(",").append(filter.getFilterType() == null ? "" : filter.getFilterType())
                            .append(",").append(filter.getFilterHeader() == null ? "" : filter.getFilterHeader())
                            .append(",").append(filter.getFilterPath() == null ? "" : filter.getFilterPath())
                            .append(",").append(filter.getFilterPosition() == null ? "" : filter.getFilterPosition())
                            .append(",").append(filter.getOrderNum() == null ? "" : filter.getOrderNum().toString())
            );
        }
        return generateMD5(md5Build.toString());
    }

    public static String generateMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes());
            BigInteger no = new BigInteger(1, messageDigest);
            String hashText = no.toString(16);
            while (hashText.length() < 32) {
                hashText = "0" + hashText;
            }
            return hashText;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean checkStringNull(String value) {
        return StringUtils.hasText(value);
    }

    private static boolean checkIntegerNull(Integer value) {
        return value != null && value > 0;
    }

    private static <T> boolean checkListNull(List<T> value) {
        return value != null && !value.isEmpty();
    }

    /**
     * 用于在header中寻找匹配的条件
     *
     * @param headers
     * @param keyValues 格式为：
     *                  key: header_key,header_value:filterType
     *                  value: filterPath
     * @return
     */
    public static Tuple2<String, String> checkHeaderRtnFilter(HttpHeaders headers, CustomKeyValue[] keyValues) {
        String needHeaderKv;
        String needHeader;
        String filterType;
        String jsonPath;
        for (CustomKeyValue keyValue : keyValues) {
            if (!keyValue.getKey().contains(":")) {
                continue;
            }
            // 设置的需要的请求信息（key,value形成），如：DataFilter,portId
            needHeaderKv = keyValue.getKey().split(":")[0];
            filterType = keyValue.getKey().split(":")[1];
            jsonPath = keyValue.getValue();
            if (!needHeaderKv.contains(",")) {
                continue;
            }
            if(!StringUtils.hasText(jsonPath)){
                continue;
            }
            // 设置的需要的请头，如：DataFilter
            needHeader = needHeaderKv.split(",")[0];
            // 设置的需要的请头的值，如：portId
            final String needHeaderValue = needHeaderKv.split(",")[1];
            // 如果用户没传这个请求头，则跳过
            if (!StringUtils.hasText(needHeaderValue) || !headers.containsHeader(needHeader)) {
                continue;
            }
            // 用户传递的这个请求头的值
            List<String> userHeaderValues = headers.get(needHeader);
            if (userHeaderValues == null || userHeaderValues.isEmpty()) {
                continue;
            }
            // 如果value是大括号括起来的，说明需要的是一个变量，否者需要比对userHeaderValue和needHeaderValue是否相等
            if (needHeaderValue.startsWith("{") && needHeaderValue.endsWith("}") && jsonPath.contains(needHeaderValue)) {
                return Tuples.of(filterType, jsonPath.replace(needHeaderValue, userHeaderValues.getFirst()).replace("refId", "id"));
            } else {
                boolean b = userHeaderValues.stream().anyMatch(value -> StringUtils.hasText(value) && value.equals(needHeaderValue));
                if (b) {
                    return Tuples.of(filterType, jsonPath.replace("refId", "id"));
                }
            }
        }
        return null;
    }

    public static void initRouteInfo(
            InterfaceModel route,
            List<DeBusinessSub> subs,
            List<DeBusinessInterfaceHeader> headers,
            List<DeBusinessInterfaceParam> params,
            List<DeBusinessInterfacePath> paths,
            List<DeBusinessInterfaceRequest> requests,
            List<DeBusinessInterfaceResponse> responses,
            List<DeBusinessInterfaceFilter> filters
    ) {
        if (subs != null && !subs.isEmpty()) {
            route.setBusinessSubs(new ArrayList<>());
            subs.forEach(sub -> route.getBusinessSubs().add(
                    BusinessSubModel.builder()
                            .businessSubName(sub.getBusinessSubName())
                            .baseUrl(sub.getBaseUrl())
                            .regionCode(sub.getRegionCode())
                            .build()
            ));
        }
        if (headers != null && !headers.isEmpty()) {
            route.setHeaders(new ArrayList<>());
            headers.forEach(header -> route.getHeaders().add(HeaderModel.builder()
                    .headerKey(header.getHeaderKey())
                    .headerValue(header.getHeaderValue())
                    .build()));
        }
        if (params != null && !params.isEmpty()) {
            route.setParams(new ArrayList<>());
            params.forEach(param -> route.getParams().add(ParamModel.builder()
                    .paramName(param.getParamName())
                    .convertType(param.getConvertType())
                    .processMethodCode(param.getProcessMethodCode())
                    .processMethodFixedValue(param.getProcessMethodFixedValue())
                    .build()));
        }
        if (paths != null && !paths.isEmpty()) {
            route.setPaths(new ArrayList<>());
            paths.forEach(path -> route.getPaths().add(PathModel.builder()
                    .pathPosition(path.getPathPosition())
                    .convertType(path.getConvertType())
                    .processMethodCode(path.getProcessMethodCode())
                    .processMethodFixedValue(path.getProcessMethodFixedValue())
                    .build()));
        }
        if (requests != null && !requests.isEmpty()) {
            route.setRequests(new ArrayList<>());
            requests.forEach(request -> route.getRequests().add(RequestModel.builder()
                    .convertPath(request.getConvertPath())
                    .convertType(request.getConvertType())
                    .processMethodCode(request.getProcessMethodCode())
                    .processMethodFixedValue(request.getProcessMethodFixedValue())
                    .build()));
        }
        if (responses != null && !responses.isEmpty()) {
            route.setResponses(new ArrayList<>());
            responses.forEach(response -> route.getResponses().add(ResponseModel.builder()
                    .convertPath(response.getConvertPath())
                    .convertType(response.getConvertType())
                    .processMethodCode(response.getProcessMethodCode())
                    .processMethodFixedValue(response.getProcessMethodFixedValue())
                    .build()));
        }
        if (filters != null && !filters.isEmpty()) {
            route.setFilters(new ArrayList<>());
            filters.forEach(filter -> route.getFilters().add(FilterModel.builder()
                    .filterHeader(filter.getFilterHeader())
                    .filterPosition(filter.getFilterPosition())
                    .filterType(filter.getFilterType())
                    .filterPath(filter.getFilterPath())
                    .orderNum(filter.getOrderNum())
                    .build()));
        }
    }
}

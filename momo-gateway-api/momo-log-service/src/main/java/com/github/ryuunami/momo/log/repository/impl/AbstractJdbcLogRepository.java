package com.github.ryuunami.momo.log.repository.impl;

import com.github.ryuunami.momo.common.utils.PageHelper;
import com.github.ryuunami.momo.common.utils.PageParameter;
import com.github.ryuunami.momo.log.repository.LogRepository;
import com.github.ryuunami.momo.log.vo.AccessLogVo;
import com.github.ryuunami.momo.log.vo.KafkaMessage;
import com.github.ryuunami.momo.log.vo.LoginLogVo;
import com.github.ryuunami.momo.log.vo.search.AccessLogSearch;
import com.github.ryuunami.momo.log.vo.search.LoginLogSearch;
import org.springframework.data.web.PagedModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.util.StringUtils;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * 抽象 JDBC 日志操作基类，封装通用 SQL、批量写入与动态分页查询逻辑
 *
 * @author ryuunami
 */
public abstract class AbstractJdbcLogRepository implements LogRepository {

    protected final JdbcTemplate jdbcTemplate;

    public AbstractJdbcLogRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 访问日志行映射器
     */
    protected final RowMapper<AccessLogVo> accessLogRowMapper = (rs, rowNum) -> {
        Timestamp dataTimeTs = rs.getTimestamp("data_time");
        Timestamp receiveTimeTs = rs.getTimestamp("receive_time");
        return AccessLogVo.builder()
                .accessLogId(rs.getString("access_log_id"))
                .dataTime(dataTimeTs != null ? dataTimeTs.toLocalDateTime() : null)
                .userId(rs.getString("user_id"))
                .userName(rs.getString("user_name"))
                .loginId(rs.getString("login_id"))
                .orgId(rs.getString("org_id"))
                .orgCode(rs.getString("org_code"))
                .orgName(rs.getString("org_name"))
                .roles(rs.getString("roles"))
                .clientId(rs.getString("client_id"))
                .serverAddress(rs.getString("server_address"))
                .path(rs.getString("path"))
                .method(rs.getString("method"))
                .ip(rs.getString("ip"))
                .userAgent(rs.getString("user_agent"))
                .token(rs.getString("token"))
                .code(rs.getInt("code"))
                .time(rs.getInt("time"))
                .params(rs.getString("params"))
                .rtnLength(rs.getInt("rtn_length"))
                .rtnBody(rs.getString("rtn_body"))
                .body(rs.getString("body"))
                .tokenReplace(rs.getString("token_replace"))
                .headerModify(rs.getString("header_modify"))
                .pathModify(rs.getString("path_modify"))
                .paramModify(rs.getString("param_modify"))
                .bodyModify(rs.getString("body_modify"))
                .receiveTime(receiveTimeTs != null ? receiveTimeTs.toLocalDateTime() : null)
                .build();
    };

    /**
     * 登录日志行映射器
     */
    protected final RowMapper<LoginLogVo> loginLogRowMapper = (rs, rowNum) -> {
        Timestamp dataTimeTs = rs.getTimestamp("data_time");
        Timestamp receiveTimeTs = rs.getTimestamp("receive_time");
        return LoginLogVo.builder()
                .loginLogId(rs.getString("login_log_id"))
                .dataTime(dataTimeTs != null ? dataTimeTs.toLocalDateTime() : null)
                .userId(rs.getString("user_id"))
                .userName(rs.getString("user_name"))
                .loginId(rs.getString("login_id"))
                .orgId(rs.getString("org_id"))
                .orgCode(rs.getString("org_code"))
                .orgName(rs.getString("org_name"))
                .roles(rs.getString("roles"))
                .clientId(rs.getString("client_id"))
                .serverAddress(rs.getString("server_address"))
                .path(rs.getString("path"))
                .method(rs.getString("method"))
                .ip(rs.getString("ip"))
                .userAgent(rs.getString("user_agent"))
                .token(rs.getString("token"))
                .code(rs.getInt("code"))
                .time(rs.getInt("time"))
                .receiveTime(receiveTimeTs != null ? receiveTimeTs.toLocalDateTime() : null)
                .build();
    };

    @Override
    public int addAccessLogs(List<KafkaMessage> kafkaMessages) {
        if (kafkaMessages == null || kafkaMessages.isEmpty()) {
            return 0;
        }
        int[][] batchResults = jdbcTemplate.batchUpdate(
                getInsertAccessLogSql(),
                kafkaMessages,
                kafkaMessages.size(),
                (ps, msg) -> {
                    ps.setString(1, StringUtils.hasText(msg.getAccessLogId()) ? msg.getAccessLogId() : UUID.randomUUID().toString());
                    ps.setTimestamp(2, msg.getDataTime() != null ? new Timestamp(msg.getDataTime()) : new Timestamp(System.currentTimeMillis()));
                    ps.setString(3, defaultString(msg.getUserId()));
                    ps.setString(4, defaultString(msg.getUserName()));
                    ps.setString(5, defaultString(msg.getLoginId()));
                    ps.setString(6, defaultString(msg.getOrgId()));
                    ps.setString(7, defaultString(msg.getOrgCode()));
                    ps.setString(8, defaultString(msg.getOrgName()));
                    ps.setString(9, defaultString(msg.getRoles()));
                    ps.setString(10, defaultString(msg.getClientId()));
                    ps.setString(11, defaultString(msg.getServerAddress()));
                    ps.setString(12, defaultString(msg.getPath()));
                    ps.setString(13, defaultString(msg.getMethod()));
                    ps.setString(14, defaultString(msg.getIp()));
                    ps.setString(15, defaultString(msg.getUserAgent()));
                    ps.setString(16, defaultString(msg.getToken()));
                    ps.setInt(17, msg.getCode() != null ? msg.getCode() : 0);
                    ps.setInt(18, msg.getTime() != null ? msg.getTime() : 0);
                    ps.setString(19, defaultString(msg.getParams()));
                    ps.setInt(20, msg.getRtnLength() != null ? msg.getRtnLength() : 0);
                    ps.setString(21, defaultString(msg.getRtnBody()));
                    ps.setString(22, defaultString(msg.getBody()));
                    ps.setString(23, defaultString(msg.getTokenReplace()));
                    ps.setString(24, defaultString(msg.getHeaderModify()));
                    ps.setString(25, defaultString(msg.getPathModify()));
                    ps.setString(26, defaultString(msg.getParamModify()));
                    ps.setString(27, defaultString(msg.getBodyModify()));
                    ps.setTimestamp(28, new Timestamp(System.currentTimeMillis()));
                }
        );
        return calculateBatchCount(batchResults, kafkaMessages.size());
    }

    @Override
    public int addLoginLogs(List<KafkaMessage> kafkaMessages) {
        if (kafkaMessages == null || kafkaMessages.isEmpty()) {
            return 0;
        }
        int[][] batchResults = jdbcTemplate.batchUpdate(
                getInsertLoginLogSql(),
                kafkaMessages,
                kafkaMessages.size(),
                (ps, msg) -> {
                    ps.setString(1, StringUtils.hasText(msg.getAccessLogId()) ? msg.getAccessLogId() : UUID.randomUUID().toString());
                    ps.setTimestamp(2, msg.getDataTime() != null ? new Timestamp(msg.getDataTime()) : new Timestamp(System.currentTimeMillis()));
                    ps.setString(3, defaultString(msg.getUserId()));
                    ps.setString(4, defaultString(msg.getUserName()));
                    ps.setString(5, defaultString(msg.getLoginId()));
                    ps.setString(6, defaultString(msg.getOrgId()));
                    ps.setString(7, defaultString(msg.getOrgCode()));
                    ps.setString(8, defaultString(msg.getOrgName()));
                    ps.setString(9, defaultString(msg.getRoles()));
                    ps.setString(10, defaultString(msg.getClientId()));
                    ps.setString(11, defaultString(msg.getServerAddress()));
                    ps.setString(12, defaultString(msg.getPath()));
                    ps.setString(13, defaultString(msg.getMethod()));
                    ps.setString(14, defaultString(msg.getIp()));
                    ps.setString(15, defaultString(msg.getUserAgent()));
                    ps.setString(16, defaultString(msg.getToken()));
                    ps.setInt(17, msg.getCode() != null ? msg.getCode() : 0);
                    ps.setInt(18, msg.getTime() != null ? msg.getTime() : 0);
                    ps.setTimestamp(19, new Timestamp(System.currentTimeMillis()));
                }
        );
        return calculateBatchCount(batchResults, kafkaMessages.size());
    }

    @Override
    public PagedModel<AccessLogVo> queryAccessPagesLogs(AccessLogSearch search) {
        StringBuilder whereClause = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (StringUtils.hasText(search.getClientId())) {
            whereClause.append(" AND client_id = ? ");
            params.add(search.getClientId().trim());
        }
        if (StringUtils.hasText(search.getPath())) {
            whereClause.append(" AND path LIKE ? ");
            params.add("%" + search.getPath().trim() + "%");
        }
        if (StringUtils.hasText(search.getLoginId())) {
            whereClause.append(" AND login_id = ? ");
            params.add(search.getLoginId().trim());
        }
        if (StringUtils.hasText(search.getOrgCode())) {
            whereClause.append(" AND org_code = ? ");
            params.add(search.getOrgCode().trim());
        }
        if (StringUtils.hasText(search.getMethod())) {
            whereClause.append(" AND method = ? ");
            params.add(search.getMethod().trim().toUpperCase());
        }
        if (StringUtils.hasText(search.getStart())) {
            whereClause.append(" AND data_time >= ? ");
            params.add(search.getStart().trim());
        }
        if (StringUtils.hasText(search.getEnd())) {
            whereClause.append(" AND data_time <= ? ");
            params.add(search.getEnd().trim());
        }

        String countSql = "SELECT COUNT(*) FROM log_access " + whereClause;
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());
        long totalElements = (total != null) ? total : 0L;
        if (totalElements == 0) {
            return PageHelper.of(Collections.emptyList(), search.getNumber(), search.getSize(), 0);
        }

        List<Object> queryParams = new ArrayList<>(params);
        String querySql = buildQueryAccessPageSql(whereClause.toString(), search, queryParams);
        List<AccessLogVo> list = jdbcTemplate.query(querySql, accessLogRowMapper, queryParams.toArray());
        return PageHelper.of(list, search.getNumber(), search.getSize(), totalElements);
    }

    @Override
    public PagedModel<LoginLogVo> queryLoginPagesLogs(LoginLogSearch queryModel) {
        StringBuilder whereClause = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (StringUtils.hasText(queryModel.getClientId())) {
            whereClause.append(" AND client_id = ? ");
            params.add(queryModel.getClientId().trim());
        }
        if (StringUtils.hasText(queryModel.getLoginId())) {
            whereClause.append(" AND login_id = ? ");
            params.add(queryModel.getLoginId().trim());
        }
        if (StringUtils.hasText(queryModel.getOrgCode())) {
            whereClause.append(" AND org_code = ? ");
            params.add(queryModel.getOrgCode().trim());
        }
        if (StringUtils.hasText(queryModel.getStart())) {
            whereClause.append(" AND data_time >= ? ");
            params.add(queryModel.getStart().trim());
        }
        if (StringUtils.hasText(queryModel.getEnd())) {
            whereClause.append(" AND data_time <= ? ");
            params.add(queryModel.getEnd().trim());
        }

        String countSql = "SELECT COUNT(*) FROM log_login " + whereClause;
        Long total = jdbcTemplate.queryForObject(countSql, Long.class, params.toArray());
        long totalElements = (total != null) ? total : 0L;
        if (totalElements == 0) {
            return PageHelper.of(Collections.emptyList(), queryModel.getNumber(), queryModel.getSize(), 0);
        }

        List<Object> queryParams = new ArrayList<>(params);
        String querySql = buildQueryLoginPageSql(whereClause.toString(), queryModel, queryParams);
        List<LoginLogVo> list = jdbcTemplate.query(querySql, loginLogRowMapper, queryParams.toArray());
        return PageHelper.of(list, queryModel.getNumber(), queryModel.getSize(), totalElements);
    }

    protected String getInsertAccessLogSql() {
        return "INSERT INTO log_access (" +
                "access_log_id, data_time, user_id, user_name, login_id, org_id, org_code, org_name, " +
                "roles, client_id, server_address, path, method, ip, user_agent, token, code, time, " +
                "params, rtn_length, rtn_body, body, token_replace, header_modify, path_modify, " +
                "param_modify, body_modify, receive_time" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    protected String getInsertLoginLogSql() {
        return "INSERT INTO log_login (" +
                "login_log_id, data_time, user_id, user_name, login_id, org_id, org_code, org_name, " +
                "roles, client_id, server_address, path, method, ip, user_agent, token, code, time, receive_time" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    protected String buildQueryAccessPageSql(String whereClause, AccessLogSearch search, List<Object> queryParams) {
        String baseSql = "SELECT access_log_id, data_time, user_id, user_name, login_id, org_id, org_code, org_name, " +
                "roles, client_id, server_address, path, method, ip, user_agent, token, code, time, params, rtn_length, " +
                "rtn_body, body, token_replace, header_modify, path_modify, param_modify, body_modify, receive_time " +
                "FROM log_access " + whereClause + " ORDER BY data_time DESC";
        return appendLimitOffset(baseSql, search, queryParams);
    }

    protected String buildQueryLoginPageSql(String whereClause, LoginLogSearch queryModel, List<Object> queryParams) {
        String baseSql = "SELECT login_log_id, data_time, user_id, user_name, login_id, org_id, org_code, org_name, " +
                "roles, client_id, server_address, path, method, ip, user_agent, token, code, time, receive_time " +
                "FROM log_login " + whereClause + " ORDER BY data_time DESC";
        return appendLimitOffset(baseSql, queryModel, queryParams);
    }

    protected String appendLimitOffset(String baseSql, PageParameter pageParam, List<Object> queryParams) {
        queryParams.add(pageParam.getSize());
        queryParams.add(pageParam.getOffset());
        return baseSql + " LIMIT ? OFFSET ?";
    }

    protected String defaultString(String str) {
        return str != null ? str : "";
    }

    protected int calculateBatchCount(int[][] batchResults, int fallbackSize) {
        int totalUpdated = 0;
        for (int[] counts : batchResults) {
            for (int count : counts) {
                if (count >= 0) {
                    totalUpdated += count;
                } else if (count == -2) { // Statement.SUCCESS_NO_INFO
                    totalUpdated += 1;
                }
            }
        }
        return totalUpdated > 0 ? totalUpdated : fallbackSize;
    }
}

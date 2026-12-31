package com.github.ryuunami.momo.task.job;

import com.github.kagkarlsson.scheduler.task.helper.RecurringTaskWithPersistentSchedule;
import com.github.ryuunami.momo.task.service.SparkSubmitService;
import io.github.ryuunami.schedule.core.annotation.TaskMeta;
import io.github.ryuunami.schedule.core.task.DynamicTaskData;
import io.github.ryuunami.schedule.core.task.ScheduleAdminTasks;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ETL Spark 定时任务蓝图配置（基于 schedule-admin 动态调度）
 */
@Configuration
@Slf4j
@RequiredArgsConstructor
public class ScheduledEtlTask {

    private final SparkSubmitService sparkSubmitService;

    private static final JsonMapper JSON_MAPPER = new JsonMapper();

    public static final String ENV_READ_TASK_NAME = "envReadTask";
    public static final String DATA_SQL_ETL_TASK_NAME = "dataSqlEtlTask";

    private static final String ENV_READ_MAIN_CLASS = "com.github.ryuunami.momo.spark.EnvRead";
    private static final String CONVERT_SQL_MAIN_CLASS = "com.github.ryuunami.momo.spark.ConvertSqlJob";

    /**
     * 环境变量读取任务，测试 Spark 任务提交及运行环境用
     */
    @Bean
    @TaskMeta(
            displayName = "Spark 环境变量读取",
            group = "etl",
            description = "测试 Spark 任务提交与配置读取，可选传入 args 字符串数组（也兼容空格分隔纯文本）",
            paramExample = "{\"args\":[\"2026-01-01\",\"2026-01-02\"]}"
    )
    public RecurringTaskWithPersistentSchedule<DynamicTaskData> envReadTask() {
        return ScheduleAdminTasks.dynamicTask(ENV_READ_TASK_NAME)
                .execute((taskInstance, executionContext) -> {
                    DynamicTaskData data = taskInstance.getData();
                    String params = data != null ? data.getParams() : null;
                    String instanceId = taskInstance.getId();
                    String[] args = parseArgs(params);
                    String submitTaskName = ENV_READ_TASK_NAME + "_" + instanceId;

                    log.info("[{}] 开始执行实例 [{}], 参数: {}", ENV_READ_TASK_NAME, instanceId, params);
                    try {
                        sparkSubmitService.sparkSubmit(ENV_READ_MAIN_CLASS, submitTaskName, args);
                        log.info("[{}] 实例 [{}] 执行完成", ENV_READ_TASK_NAME, instanceId);
                    } catch (Exception e) {
                        log.error("[{}] 实例 [{}] 执行失败: ", ENV_READ_TASK_NAME, instanceId, e);
                        throw new RuntimeException("Spark 任务 [" + submitTaskName + "] 执行失败", e);
                    }
                });
    }

    /**
     * 数据抽取任务（基于 SQL）
     * 依赖数据库表：
     * 1. 数据库注册信息：scheduled_etl_db
     * 2. 转换库、表、SQL 信息：scheduled_etl_sql
     * 参数：
     * 1. groupId：同步分组 ID（int 类型，留空或 0 表示执行全部分组）
     */
    @Bean
    @TaskMeta(
            displayName = "SQL 数据转换 ETL",
            group = "etl",
            description = "提交 Spark ConvertSqlJob 执行 SQL 数据抽取与同步；支持传 {\"groupId\":1}、{\"args\":[\"1\"]} 或纯文本分组 ID",
            paramExample = "{\"groupId\":1}"
    )
    public RecurringTaskWithPersistentSchedule<DynamicTaskData> dataSqlConvertTask() {
        return ScheduleAdminTasks.dynamicTask(DATA_SQL_ETL_TASK_NAME)
                .execute((taskInstance, executionContext) -> {
                    DynamicTaskData data = taskInstance.getData();
                    String params = data != null ? data.getParams() : null;
                    String instanceId = taskInstance.getId();
                    String[] args = parseConvertSqlArgs(params);
                    String submitTaskName = DATA_SQL_ETL_TASK_NAME + "_" + instanceId;

                    log.info("[{}] 开始执行实例 [{}], 参数: {}", DATA_SQL_ETL_TASK_NAME, instanceId, params);
                    try {
                        sparkSubmitService.sparkSubmit(CONVERT_SQL_MAIN_CLASS, submitTaskName, args);
                        log.info("[{}] 实例 [{}] 执行完成", DATA_SQL_ETL_TASK_NAME, instanceId);
                    } catch (Exception e) {
                        log.error("[{}] 实例 [{}] 执行失败: ", DATA_SQL_ETL_TASK_NAME, instanceId, e);
                        throw new RuntimeException("Spark 任务 [" + submitTaskName + "] 执行失败", e);
                    }
                });
    }

    /**
     * 解析通用命令行参数：优先支持 JSON {"args":[...]}，非 JSON 时回退为空白分隔字符串
     */
    private static String[] parseArgs(String params) {
        if (StringUtils.isBlank(params)) {
            return new String[0];
        }
        String trimmed = params.trim();
        if (trimmed.startsWith("{")) {
            JsonNode root = parseJson(trimmed);
            return readArgsNode(root.path("args"));
        }
        return splitPlainArgs(trimmed);
    }

    /**
     * 解析 ConvertSqlJob 参数：支持 JSON {"groupId":1}、{"args":["1"]} 或纯文本分组 ID
     */
    private static String[] parseConvertSqlArgs(String params) {
        if (StringUtils.isBlank(params)) {
            return new String[0];
        }
        String trimmed = params.trim();
        if (trimmed.startsWith("{")) {
            JsonNode root = parseJson(trimmed);
            JsonNode groupIdNode = root.path("groupId");
            if (!groupIdNode.isMissingNode() && !groupIdNode.isNull()) {
                String groupId = groupIdNode.asString().trim();
                if (!groupId.isEmpty()) {
                    return new String[]{validateGroupId(groupId)};
                }
            }
            String[] args = readArgsNode(root.path("args"));
            if (args.length > 0) {
                args[0] = validateGroupId(args[0]);
            }
            return args;
        }
        String[] args = splitPlainArgs(trimmed);
        if (args.length > 0) {
            args[0] = validateGroupId(args[0]);
        }
        return args;
    }

    private static JsonNode parseJson(String json) {
        try {
            return JSON_MAPPER.readTree(json);
        } catch (Exception e) {
            throw new IllegalArgumentException("任务参数 JSON 格式不合法: " + json, e);
        }
    }

    private static String[] readArgsNode(JsonNode argsNode) {
        if (!argsNode.isArray() || argsNode.isEmpty()) {
            return new String[0];
        }
        List<String> args = new ArrayList<>(argsNode.size());
        for (JsonNode item : argsNode) {
            if (!item.isNull()) {
                String val = item.asString();
                if (StringUtils.isNotBlank(val)) {
                    args.add(val.trim());
                }
            }
        }
        return args.toArray(String[]::new);
    }

    private static String[] splitPlainArgs(String text) {
        return Arrays.stream(text.split("\\s+"))
                .filter(StringUtils::isNotBlank)
                .toArray(String[]::new);
    }

    private static String validateGroupId(String raw) {
        try {
            return String.valueOf(Integer.parseInt(raw));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("groupId 必须为整数，当前值: " + raw, e);
        }
    }
}

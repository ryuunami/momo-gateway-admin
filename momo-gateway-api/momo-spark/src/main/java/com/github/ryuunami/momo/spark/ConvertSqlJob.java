package com.github.ryuunami.momo.spark;

import com.github.ryuunami.momo.spark.model.SqlJobTable;
import com.github.ryuunami.momo.spark.util.MyPropsUtils;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.function.ForeachPartitionFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SaveMode;
import org.apache.spark.sql.SparkSession;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 数据转换任务
 */
public class ConvertSqlJob {

    private static final String TABLE_DB = "scheduled_etl_db";
    private static final String TABLE_SQL = "scheduled_etl_sql";
    private static final int REPARTITION_COUNT = 10;
    private static final int DELETE_BATCH_SIZE = 1000;
    private static final int UPSERT_BATCH_SIZE = 2000;

    public static void main(String[] args) throws Exception {
        SparkConf conf = new SparkConf()
                .setAppName("DataConvertSql")
                .set("spark.cores.max", "8")
                .set("spark.default.parallelism", "20")
                .set("spark.sql.shuffle.partitions", "20")
                .set("spark.sql.ansi.enabled", "false");
        if (!conf.contains("spark.master")) {
            conf.setMaster("local[*]");
        }

        SparkSession spark = SparkSession.builder()
                .config(conf)
                .getOrCreate();
        try {
            spark.conf().set("spark.sql.decimalOperations.allowPrecision", 10);
            int groupId = args.length > 0 ? Integer.parseInt(args[0]) : 0;
            System.out.println("groupId:" + groupId);

            // 读取配置文件或环境变量
            String driver = MyPropsUtils.get("sp.jdbc.driver");
            String url = MyPropsUtils.get("sp.jdbc.url");
            String userName = MyPropsUtils.get("sp.jdbc.user");
            String password = MyPropsUtils.get("sp.jdbc.password");
            System.out.println("url:" + url);
            System.out.println("driver:" + driver);
            System.out.println("userName:" + userName);
            System.out.println("password:" + (password.isEmpty() ? "<empty>" : "******"));

            Map<String, String> jdbcMap = buildJdbcOptions(url, driver, userName, password);

            // 找出所有数据库信息
            Dataset<Row> dbFrame = spark.read()
                    .format("jdbc")
                    .options(jdbcMap)
                    .option("dbtable", "(select convert_db_id,db_url,db_driver,db_user,db_password from " + TABLE_DB + ") as " + TABLE_DB)
                    .load();
            Map<String, Map<String, String>> dbMap = new HashMap<>();
            for (Row row : dbFrame.collectAsList()) {
                dbMap.put(
                        row.getString(0),
                        buildJdbcOptions(row.getString(1), row.getString(2), row.getString(3), row.getString(4))
                );
            }

            // 读取每张转换表数据信息
            String tableSql = """
                    select
                     convert_sql_id convertSqlId,
                     source_db sourceDb,
                     source_sql sourceSql,
                     target_db targetDb,
                     target_table targetTable,
                     key_columns keyColumns,
                     target_columns targetColumns,
                     pre_sql preSql,
                     post_sql postSql,
                     write_mode writeMode
                    from %s where 1=1
                    """.formatted(TABLE_SQL);
            if (groupId != 0) {
                tableSql = tableSql + " and group_id = " + groupId;
            }

            List<SqlJobTable> tables = spark.read()
                    .format("jdbc")
                    .options(jdbcMap)
                    .option("dbtable", "(" + tableSql + ") as " + TABLE_SQL)
                    .load()
                    .as(Encoders.bean(SqlJobTable.class))
                    .collectAsList();

            for (SqlJobTable table : tables) {
                processTable(spark, dbMap, table);
            }
        } finally {
            spark.stop();
        }
    }

    private static void processTable(
            SparkSession spark,
            Map<String, Map<String, String>> dbMap,
            SqlJobTable table) throws Exception {
        Map<String, String> sourceDbInfo = requireDbInfo(dbMap, table.getSourceDb(), "源数据库", table.getConvertSqlId());
        Map<String, String> targetDbInfo = requireDbInfo(dbMap, table.getTargetDb(), "目标数据库", table.getConvertSqlId());

        // 取得源表数据
        spark.read()
                .format("jdbc")
                .options(sourceDbInfo)
                .option("dbtable", "(" + table.getSourceSql() + ") as source_data")
                .load()
                .createOrReplaceTempView("source_data");

        // 执行写入前的 SQL
        if (hasText(table.getPreSql())) {
            executeUpdateSql(targetDbInfo, table.getPreSql());
        }

        String targetDriver = targetDbInfo.get("driver");
        String targetUrl = targetDbInfo.get("url");
        String targetUser = targetDbInfo.get("user");
        String targetPassword = targetDbInfo.get("password");

        Properties writeProp = new Properties();
        writeProp.setProperty("user", targetUser);
        writeProp.setProperty("password", targetPassword);
        writeProp.setProperty("driver", targetDriver);

        String sourceSql = "select " + table.getTargetColumns() + " from source_data";
        String writeMode = table.getWriteMode();
        if ("append".equals(writeMode)) {
            spark.sql(sourceSql)
                    .write()
                    .mode(SaveMode.Append)
                    .jdbc(targetUrl, table.getTargetTable(), writeProp);
        } else if ("overwrite".equals(writeMode)) {
            spark.sql(sourceSql)
                    .write()
                    .mode(SaveMode.Overwrite)
                    .option("truncate", "true")
                    .jdbc(targetUrl, table.getTargetTable(), writeProp);
        } else {
            // upset（更新写入，key 冲突不会报错）/ delete_upset（删除不存在的，再更新写入）
            String[] keyCols = splitColumns(table.getKeyColumns());
            if ("delete_upset".equals(writeMode)) {
                spark.read()
                        .format("jdbc")
                        .options(targetDbInfo)
                        .option("dbtable", "(select " + String.join(",", keyCols) + " from " + table.getTargetTable() + ") as target_data")
                        .load()
                        .createOrReplaceTempView("target_data");

                String delDataSql = buildDeleteSelectSql(keyCols);
                String deleteSql = buildDeleteSql(table.getTargetTable(), keyCols);
                System.out.println(deleteSql);

                Dataset<Row> delDf = spark.sql(delDataSql).repartition(REPARTITION_COUNT);
                executeBatchInPartitions(delDf, targetDriver, targetUrl, targetUser, targetPassword, deleteSql, DELETE_BATCH_SIZE);
            }

            String[] targetCols = splitColumns(table.getTargetColumns());
            String insertSql = buildUpsertSql(table.getTargetTable(), targetCols, keyCols, targetDriver);
            System.out.println(insertSql);

            Dataset<Row> tableFrame = spark.sql(sourceSql).repartition(REPARTITION_COUNT);
            executeBatchInPartitions(tableFrame, targetDriver, targetUrl, targetUser, targetPassword, insertSql, UPSERT_BATCH_SIZE);
        }

        // 执行写入后的 SQL
        if (hasText(table.getPostSql())) {
            executeUpdateSql(targetDbInfo, table.getPostSql());
        }
    }

    private static Map<String, String> buildJdbcOptions(String url, String driver, String user, String password) {
        Map<String, String> options = new HashMap<>();
        options.put("url", url);
        options.put("driver", driver);
        options.put("user", user);
        options.put("password", password);
        options.put("numPartitions", "4");
        return options;
    }

    private static Map<String, String> requireDbInfo(
            Map<String, Map<String, String>> dbMap,
            String dbId,
            String label,
            String convertSqlId) {
        Map<String, String> info = dbMap.get(dbId);
        if (info == null) {
            throw new IllegalStateException("任务 [" + convertSqlId + "] 未找到" + label + "配置: " + dbId);
        }
        return info;
    }

    private static String[] splitColumns(String columns) {
        if (!hasText(columns)) {
            throw new IllegalArgumentException("字段配置不能为空");
        }
        return Arrays.stream(columns.split(","))
                .map(String::trim)
                .filter(col -> !col.isEmpty())
                .toArray(String[]::new);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String buildDeleteSelectSql(String[] keyCols) {
        String selectCols = Arrays.stream(keyCols)
                .map(col -> "t1." + col)
                .collect(Collectors.joining(", "));
        String joinCond = Arrays.stream(keyCols)
                .map(col -> "t1." + col + " = t2." + col)
                .collect(Collectors.joining(" and "));
        String whereNull = Arrays.stream(keyCols)
                .map(col -> "t2." + col + " is null")
                .collect(Collectors.joining(" and "));
        return "select " + selectCols + " from target_data t1 left join source_data t2 on " + joinCond + " where " + whereNull;
    }

    private static String buildDeleteSql(String targetTable, String[] keyCols) {
        String whereClause = Arrays.stream(keyCols)
                .map(col -> col + " = ?")
                .collect(Collectors.joining(" and "));
        return "delete from " + targetTable + " where " + whereClause;
    }

    private static String buildUpsertSql(String targetTable, String[] targetCols, String[] keyCols, String driver) {
        Set<String> keyColSet = Arrays.stream(keyCols).collect(Collectors.toSet());
        boolean isMySql = driver != null && driver.toLowerCase(Locale.ROOT).contains("mysql");

        String placeholders = Arrays.stream(targetCols)
                .map(col -> "?")
                .collect(Collectors.joining(","));
        String updateClause = Arrays.stream(targetCols)
                .filter(col -> !keyColSet.contains(col))
                .map(col -> isMySql ? col + " = VALUES(" + col + ")" : col + " = excluded." + col)
                .collect(Collectors.joining(","));

        StringBuilder insertBuilder = new StringBuilder()
                .append("insert into ")
                .append(targetTable)
                .append("(")
                .append(String.join(",", targetCols))
                .append(") values(")
                .append(placeholders)
                .append(")");

        if (isMySql) {
            String mysqlUpdate = updateClause.isEmpty()
                    ? targetCols[0] + " = VALUES(" + targetCols[0] + ")"
                    : updateClause;
            insertBuilder.append(" ON DUPLICATE KEY UPDATE ").append(mysqlUpdate);
        } else {
            String conflictKeys = String.join(",", keyCols);
            if (updateClause.isEmpty()) {
                insertBuilder.append(" ON CONFLICT (").append(conflictKeys).append(") DO NOTHING");
            } else {
                insertBuilder.append(" ON CONFLICT (").append(conflictKeys).append(") DO UPDATE SET ").append(updateClause);
            }
        }
        return insertBuilder.toString();
    }

    private static void executeUpdateSql(Map<String, String> dbInfo, String sql) throws Exception {
        Class.forName(dbInfo.get("driver"));
        try (Connection conn = DriverManager.getConnection(
                dbInfo.get("url"), dbInfo.get("user"), dbInfo.get("password"))) {
            conn.setAutoCommit(true);
            try (Statement statement = conn.createStatement()) {
                statement.executeUpdate(sql);
            }
        }
    }

    private static void executeBatchInPartitions(
            Dataset<Row> df,
            String driver,
            String url,
            String user,
            String password,
            String sql,
            int batchSize) {
        df.foreachPartition((ForeachPartitionFunction<Row>) iterator -> {
            if (!iterator.hasNext()) {
                return;
            }
            Class.forName(driver);
            try (Connection conn = DriverManager.getConnection(url, user, password)) {
                conn.setAutoCommit(true);
                try (PreparedStatement statement = conn.prepareStatement(sql)) {
                    int num = 0;
                    while (iterator.hasNext()) {
                        Row row = iterator.next();
                        for (int i = 0; i < row.size(); i++) {
                            statement.setObject(i + 1, row.get(i));
                        }
                        statement.addBatch();
                        num++;
                        if (num % batchSize == 0) {
                            statement.executeBatch();
                        }
                    }
                    if (num % batchSize != 0) {
                        statement.executeBatch();
                    }
                }
            }
        });
    }
}

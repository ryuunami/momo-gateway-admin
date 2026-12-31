package com.github.ryuunami.momo.spark.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * ETL SQL 转换任务配置模型（需符合 JavaBean 规范以适配 Spark Encoders.bean）
 */
public class SqlJobTable implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String convertSqlId;
    private String sourceDb;
    private String sourceSql;
    private String targetDb;
    private String targetTable;
    private String keyColumns;
    private String targetColumns;
    private String preSql;
    private String postSql;
    private String writeMode;

    public SqlJobTable() {
    }

    public String getConvertSqlId() {
        return convertSqlId;
    }

    public void setConvertSqlId(String convertSqlId) {
        this.convertSqlId = convertSqlId;
    }

    public String getSourceDb() {
        return sourceDb;
    }

    public void setSourceDb(String sourceDb) {
        this.sourceDb = sourceDb;
    }

    public String getSourceSql() {
        return sourceSql;
    }

    public void setSourceSql(String sourceSql) {
        this.sourceSql = sourceSql;
    }

    public String getTargetDb() {
        return targetDb;
    }

    public void setTargetDb(String targetDb) {
        this.targetDb = targetDb;
    }

    public String getTargetTable() {
        return targetTable;
    }

    public void setTargetTable(String targetTable) {
        this.targetTable = targetTable;
    }

    public String getKeyColumns() {
        return keyColumns;
    }

    public void setKeyColumns(String keyColumns) {
        this.keyColumns = keyColumns;
    }

    public String getTargetColumns() {
        return targetColumns;
    }

    public void setTargetColumns(String targetColumns) {
        this.targetColumns = targetColumns;
    }

    public String getPreSql() {
        return preSql;
    }

    public void setPreSql(String preSql) {
        this.preSql = preSql;
    }

    public String getPostSql() {
        return postSql;
    }

    public void setPostSql(String postSql) {
        this.postSql = postSql;
    }

    public String getWriteMode() {
        return writeMode;
    }

    public void setWriteMode(String writeMode) {
        this.writeMode = writeMode;
    }
}

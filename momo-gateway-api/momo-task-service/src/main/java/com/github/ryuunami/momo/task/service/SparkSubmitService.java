package com.github.ryuunami.momo.task.service;

public interface SparkSubmitService {

    void sparkSubmit(String mainClass, String taskName, String... args) throws Exception;

}

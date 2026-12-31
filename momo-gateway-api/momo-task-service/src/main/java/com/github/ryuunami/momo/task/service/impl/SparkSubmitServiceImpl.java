package com.github.ryuunami.momo.task.service.impl;

import com.github.ryuunami.momo.task.service.SparkSubmitService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.spark.launcher.SparkAppHandle;
import org.apache.spark.launcher.SparkLauncher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * <TODO description class purpose>
 *
 * @author ryuunami
 * @version 1.0
 */
@Service
@Slf4j
public class SparkSubmitServiceImpl implements SparkSubmitService {
    @Value("${spark.java-home}")
    private String javaHome;
    @Value("${spark.spark-home}")
    private String sparkHome;
    @Value("${spark.app-source}")
    private String appSource;
    @Value("${spark.main-class}")
    private String mainClass;
    @Value("${spark.master}")
    private String master;
    @Value("${spark.deploy-mode}")
    private String deployMode;
    @Value("${spark.driver.memory}")
    private String driverMemory;
    @Value("${spark.executor.memory}")
    private String executorMemory;
    @Value("${spark.executor.instances}")
    private String executorInstances;
    @Value("${spark.executor.cores}")
    private String executorCores;
    @Value("${spark.executor.parallelism}")
    private String executorParallelism;
    @Value("${spark.executor.shuffle-partitions}")
    private String shuffleParallelism;
    @Value("${spark.executor.allowMultipleContexts}")
    private String executorAllowMultipleContexts;
    @Value("${spark.app-name}")
    private String appName;

    @Override
    public void sparkSubmit(String mainClass, String taskName, String... args) throws Exception {
        Map<String, String> env = new HashMap<>();
        env.put("JAVA_HOME", javaHome);
        env.put("SPARK_HOME", sparkHome);

        String actualTaskName = StringUtils.isBlank(taskName) ? appName : taskName;

        SparkLauncher launcher = new SparkLauncher(env)
                .setSparkHome(sparkHome)
                .setAppResource(appSource)
                .setMainClass(mainClass)
                .setMaster(master)
                .setAppName(actualTaskName)
                .setConf("spark.driver.memory", driverMemory)
                .setConf("spark.executor.memory", executorMemory)
                .setConf("spark.executor.instances", executorInstances)
                .setConf("spark.executor.cores", executorCores)
                .setConf("spark.default.parallelism", executorParallelism)
                .setConf("spark.sql.shuffle.partitions", shuffleParallelism)
                .setConf("spark.driver.allowMultipleContexts", executorAllowMultipleContexts)
                .setVerbose(false);

        if (args != null && args.length > 0) {
            launcher.addAppArgs(args);
        }
        if (!master.toLowerCase().contains("local")) {
            launcher.setDeployMode(deployMode);
        }

        // 动态为每个任务指定独立日志文件
        File logFile = new File(String.format("/opt/logs/spark_driver_%s_%d.log",
                actualTaskName.replaceAll("[^a-zA-Z0-9_-]", "_"), System.currentTimeMillis()));
        if (logFile.getParentFile() != null && !logFile.getParentFile().exists()) {
            logFile.getParentFile().mkdirs();
        }
        launcher.redirectError(logFile).redirectOutput(logFile);

        CountDownLatch latch = new CountDownLatch(1);

        SparkAppHandle sparkAppHandle = launcher.startApplication(new SparkAppHandle.Listener() {
            @Override
            public void stateChanged(SparkAppHandle handle) {
                SparkAppHandle.State state = handle.getState();
                log.info("Spark Task [{}] state changed: {}, appId: {}", actualTaskName, state, handle.getAppId());
                switch (state) {
                    case SUBMITTED:
                        log.info("Spark task [{}] submitted, appId: {}", actualTaskName, handle.getAppId());
                        break;
                    case FINISHED:
                        log.info("Spark task [{}] finished", actualTaskName);
                        break;
                    case FAILED:
                        log.error("Spark task [{}] failed", actualTaskName);
                        break;
                    case KILLED:
                        log.error("Spark task [{}] killed", actualTaskName);
                        break;
                    case LOST:
                        log.error("Spark task [{}] lost", actualTaskName);
                        break;
                    default:
                        log.info("Spark task [{}] state: {}", actualTaskName, state);
                }

                if (state != null && state.isFinal()) {
                    latch.countDown();
                }
            }

            @Override
            public void infoChanged(SparkAppHandle handle) {
                log.info("Spark Task [{}] info changed: {}", actualTaskName, handle.getState());
            }
        });

        // 阻塞等待，最长 2 小时
        boolean completed = latch.await(2, TimeUnit.HOURS);
        if (!completed) {
            sparkAppHandle.kill();
            throw new RuntimeException("Spark job [" + actualTaskName + "] execution timed out (2 hours). Log path: " + logFile.getAbsolutePath());
        }

        SparkAppHandle.State finalState = sparkAppHandle.getState();
        log.info("Spark Task [{}] execution completed with final state: {}", actualTaskName, finalState);

        if (finalState != SparkAppHandle.State.FINISHED) {
            String errorMsg = String.format("Spark job [%s] failed with final state: %s. Log path: %s",
                    actualTaskName, finalState, logFile.getAbsolutePath());
            log.error(errorMsg);
            throw new RuntimeException(errorMsg);
        }
    }
}

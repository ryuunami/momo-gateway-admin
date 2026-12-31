package com.github.ryuunami.momo.spark;

import com.github.ryuunami.momo.spark.util.MyPropsUtils;
import com.github.ryuunami.momo.spark.utils.LocalDateTimeUtil;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.SparkSession;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

/**
 * 环境及配置读取测试类
 * 用于验证 Spark 在不同启动或调用方式下是否正常
 */
public class EnvRead {

    public static void main(String[] args) {
        SparkConf conf = new SparkConf()
                .setAppName("EnvRead")
                .set("spark.default.parallelism", "20")
                .set("spark.sql.shuffle.partitions", "20")
                .set("spark.testing.memory", "512000000");
        if (!conf.contains("spark.master")) {
            conf.setMaster("local[*]");
        }

        SparkSession spark = SparkSession.builder()
                .config(conf)
                .getOrCreate();
        try {
            LocalDateTime d1 = LocalDateTime.now();
            LocalDateTime d2 = LocalDateTime.now();
            if (args.length == 1) {
                System.out.println("取得1个参数：" + args[0]);
                d1 = LocalDateTimeUtil.parse(args[0] + " 00:00:00", LocalDateTimeUtil.YYYY_MM_DD_HH_MM_SS);
            } else if (args.length == 2) {
                System.out.println("取得2个参数第一个：" + args[0] + "，第二个：" + args[1]);
                d1 = LocalDateTimeUtil.parse(args[0] + " 00:00:00", LocalDateTimeUtil.YYYY_MM_DD_HH_MM_SS);
                d2 = LocalDateTimeUtil.parse(args[1] + " 00:00:00", LocalDateTimeUtil.YYYY_MM_DD_HH_MM_SS);
            }
            System.out.println("相差天数：" + LocalDateTimeUtil.betweenTwoTime(d1, d2, ChronoUnit.DAYS));

            String userDir = Objects.requireNonNullElse(System.getProperty("user.dir"), "");
            String envDriver = MyPropsUtils.get("sp.jdbc.driver");
            List<String> list = List.of("1111111", "222222", "33333", envDriver, userDir);

            JavaSparkContext jsc = JavaSparkContext.fromSparkContext(spark.sparkContext());
            // 注意：使用 lambda 而不是 System.out::println，避免 PrintStream 无法序列化
            jsc.parallelize(list).foreach(item -> System.out.println(item));

            String spUrl = MyPropsUtils.get("sp.jdbc.url");
            String spUser = MyPropsUtils.get("sp.jdbc.user");
            String spPassword = MyPropsUtils.get("sp.jdbc.password");
            System.out.println("=====环境变量打印开始=====");
            System.out.println(spUrl);
            System.out.println(spUser);
            System.out.println(spPassword.isEmpty() ? "<empty>" : "******");
            System.out.println("=====环境变量打印结束=====");
        } finally {
            spark.stop();
        }
    }
}

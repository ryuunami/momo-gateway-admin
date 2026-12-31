package com.github.ryuunami.momo.spark.utils;

import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.TemporalUnit;
import java.util.Date;

/**
 * LocalDateTime工具类
 *
 * @author ryuunami
 * @version 1.0
 * @date 2022/9/17 17:08
 */
public class LocalDateTimeUtil {
    /**
     * 时间格式
     */
    public static final String YYYY_MM_DD_HH_MM_SS_SSSSSS = "yyyy-MM-dd HH:mm:ss.SSSSSS";
    public static final String YYYY_MM_DD_HH_MM_SS_SSS = "yyyy-MM-dd HH:mm:ss.SSS";
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    public static final String YYYY_MM_DD_HH_MM_SS_TZ = "yyyy-MM-dd'T'HH:mm:ss'Z'";

    public static final String YYYY_MM_DD_HH_TZ = "yyyy-MM-dd'T'HH";

    public static final String YYYY_MM_DD_HH_MM = "yyyy-MM-dd HH:mm";
    public static final String YYYY_MM_DD_HH = "yyyy-MM-dd HH";
    public static final String YYYY_MM_DD = "yyyy-MM-dd";
    public static final String YYYY_MM = "yyyy-MM";
    public static final String YYYY = "yyyy";
    public static final String MM = "MM";
    public static final String DD = "dd";
    public static final String HH_MM_SS = "HH:mm:ss";


    public static final String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";
    public static final String YYYYMMDDHHMM = "yyyyMMddHHmm";
    public static final String YYYYMMDDHH = "yyyyMMddHH";
    public static final String YYYYMMDD = "yyyyMMdd";
    public static final String YYYYMM = "yyyyMM";

    /**
     * 获取时间类型
     * 1-包含开始和结束时间(默认)
     * 2-包含结束-不包含开始时间   // 开始时间+1天
     * 3-包含开始-不包含结束时间   // 结束时间-1天
     * 4-不包含开始和结束时间 // 开始时间+1天  or 结束时间-1天
     */
    private static final int BETWEEN_TYPE_ONE = 1;
    private static final int BETWEEN_TYPE_TWO = 2;
    private static final int BETWEEN_TYPE_THREE = 3;
    private static final int BETWEEN_TYPE_FOUR = 4;

    /*************************↓↓↓↓↓格式化↓↓↓↓↓***************************/
    /**
     * String 类型转成 LocalDateTime ,必须为完整时间,如：2020-01-20 00:00:00
     *
     * @param timeStr
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static LocalDateTime parse(String timeStr) {
        return parse(timeStr, YYYY_MM_DD_HH_MM_SS);
    }

    /**
     * 类型转成 LocalDateTime
     *
     * @param timeStr 时间
     * @param pattern 格式
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static LocalDateTime parse(String timeStr, String pattern) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern);
        return LocalDateTime.parse(timeStr, dtf);
    }

    /**
     * LocalDateTime 转完整 String 类型的时间 如：2020-01-20 00:00:00
     *
     * @param time
     * @return java.lang.String
     * @author ryuunami
     */
    public static String parse(LocalDateTime time) {
        return parse(time, YYYY_MM_DD_HH_MM_SS);
    }

    /**
     *  当前时间
     *
     * @author ryuunami
     * @return java.lang.String
     */
    public static String current() {
        return parse(LocalDateTime.now(), YYYY_MM_DD_HH_MM_SS);
    }

    /**
     *  当前时间（毫秒）
     *
     * @author ryuunami
     * @return java.lang.String
     */
    public static String currentMssc() {
        return parse(LocalDateTime.now(), YYYY_MM_DD_HH_MM_SS_SSS);
    }

    /**
     * LocalDateTime 转指定类型的字符串
     *
     * @param time
     * @param pattern
     * @return java.lang.String
     * @author ryuunami
     */
    public static String parse(LocalDateTime time, String pattern) {
        if (time == null) {
            return null;
        }
        DateTimeFormatter df = DateTimeFormatter.ofPattern(pattern);
        return df.format(time);
    }

    /**
     * Date 转指定格式的字符串
     *
     * @param time
     * @param pattern
     * @return java.lang.String
     * @author ryuunami
     */
    public static String parse(Date time, String pattern) {
        if (time == null) {
            return null;
        }
        SimpleDateFormat format = new SimpleDateFormat(pattern);
        return format.format(time);
    }


    /**
     * 转换成毫秒时间戳
     *
     * @param time
     * @return java.lang.Long
     * @author ryuunami
     */
    public static Long parseTimestamp(LocalDateTime time) {
        return time.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * 转换成毫秒时间戳
     *
     * @param time， yyyy-MM-dd HH:mm:ss 形式
     * @return java.lang.Long
     * @author ryuunami
     */
    public static Long parseTimestamp(String time) {
        return parse(time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    /**
     * 转换成秒时间戳
     *
     * @param time
     * @return java.lang.Long
     * @author ryuunami
     */
    public static Long parseSecond(LocalDateTime time) {
        return time.atZone(ZoneId.systemDefault()).toInstant().getEpochSecond();
    }

    /**
     * 将时间戳转 为 LocalDateTime
     *
     * @param timestamp
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static LocalDateTime parseTimestamp(Long timestamp) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
    }

    public static LocalDateTime parseTimestampSecond(Long timestamp) {
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneId.systemDefault());
    }

    public static String parseTime2String(Long timestamp) {
        return parse(LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault()), YYYY_MM_DD_HH_MM_SS);
    }

    public static String parseTime2StringSecond(Long timestamp) {
        return parse(LocalDateTime.ofInstant(Instant.ofEpochSecond(timestamp), ZoneId.systemDefault()), YYYY_MM_DD_HH_MM_SS);
    }

    public static String parseSsssss(Long timestamp) {
        return parse(LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault()), YYYY_MM_DD_HH_MM_SS_SSSSSS);
    }



    /**
     * Date 转 LocalDateTime
     *
     * @param date
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static LocalDateTime parseLdt(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    /**
     * LocalDateTime 转 Date
     *
     * @param time
     * @return java.util.Date
     * @author ryuunami
     */
    public static Date parseDate(LocalDateTime time) {
        return Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * LocalDateTime 转为 天 的字符串，如 1号返回 01
     */
    public static Integer parseDayInt(LocalDateTime time) {
        return Integer.parseInt(parse(time, DD));
    }

    /*************************↑↑↑↑↑格式化↑↑↑↑↑***************************/

    /*************************↓↓↓↓↓原方法↓↓↓↓↓***************************/
    /**
     * 判断时间 小于
     *
     * @param t1
     * @param t2
     * @return boolean
     * @author ryuunami
     */
    public static boolean isBefore(LocalDateTime t1, LocalDateTime t2) {
        return t1.isBefore(t2);
    }

    /**
     * 判断时间 大于
     *
     * @param t1
     * @param t2
     * @return boolean
     * @author ryuunami
     */
    public static boolean isAfter(LocalDateTime t1, LocalDateTime t2) {
        return t1.isAfter(t2);
    }

    /**
     * 自构建 LocalDateTime ==> 年，月，日，时，分
     *
     * @param year
     * @param month
     * @param dayOfMonth
     * @param hour
     * @param minute
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static LocalDateTime of(int year, int month, int dayOfMonth, int hour, int minute) {
        return LocalDateTime.of(year, month, dayOfMonth, hour, minute);
    }

    /**
     * 自构建 LocalDateTime ==> 年，月，日，时，分，秒，毫秒（精确到9位数）
     *
     * @param year
     * @param month
     * @param dayOfMonth
     * @param hour
     * @param minute
     * @param second
     * @param nanoOfSecond
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static LocalDateTime of(int year, int month, int dayOfMonth, int hour, int minute, int second, int nanoOfSecond) {
        return LocalDateTime.of(year, month, dayOfMonth, hour, minute, second, nanoOfSecond);
    }
    /*************************↑↑↑↑↑原方法↑↑↑↑↑***************************/

    /*************************↓↓↓↓↓计算↓↓↓↓↓***************************/

    /**
     * 获取指定某一天的开始时间 00:00:00
     *
     * @param time
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static LocalDateTime getDayStart(LocalDateTime time) {
        return time.withHour(0)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
    }

    /**
     * 获取指定某一天的结束时间  23:59:59.999999
     *
     * @param time
     * @return java.time.LocalDateTime
     * @author ryuunami
     * @date 2022/9/17 19:26
     */
    public static LocalDateTime getDayEnd(LocalDateTime time) {
        // 年 月  天 时 分 秒 毫秒（这里精确到6位数）
        return time.withHour(23)
                .withMinute(59)
                .withSecond(59)
                .withNano(999999);
    }

    /**
     * 获取指定时间是周几  1到7
     *
     * @param time
     * @return int
     * @author ryuunami
     */
    public static int week(LocalDateTime time) {
        return time.getDayOfWeek().getValue();
    }

    /**
     * 获取指定时间之后的日期
     *
     * @param time
     * @param number
     * @param field  <P>  根据field不同加不同值 , field为ChronoUnit.*
     *               秒   ChronoUnit.SECONDS
     *               分   ChronoUnit.MINUTES
     *               时   ChronoUnit.HOURS
     *               半天  ChronoUnit.HALF_DAYS
     *               天    ChronoUnit.DAYS
     *               月    ChronoUnit.MONTHS
     *               年    ChronoUnit.YEARS
     *               </P>
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static LocalDateTime plus(LocalDateTime time, long number, TemporalUnit field) {
        return time.plus(number, field);
    }

    /**
     * 获取指定时间之前的日期
     *
     * @param time
     * @param number
     * @param field  <P> 根据field不同减不同值, field 为 ChronoUnit.*
     *               秒   ChronoUnit.SECONDS
     *               分   ChronoUnit.MINUTES
     *               时   ChronoUnit.HOURS
     *               半天  ChronoUnit.HALF_DAYS
     *               天    ChronoUnit.DAYS
     *               月    ChronoUnit.MONTHS
     *               年    ChronoUnit.YEARS
     *               </P>
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static LocalDateTime subtract(LocalDateTime time, long number, TemporalUnit field) {
        return time.minus(number, field);
    }

    /**
     * 获取两个日期的时间差
     *
     * @param startTime 开始时间
     * @param endTime   计算时间
     * @param field     根据field不同减不同值 , field 为 ChronoUnit.*
     *                  <p>
     *                  秒    ChronoUnit.SECONDS
     *                  分    ChronoUnit.MINUTES
     *                  时    ChronoUnit.HOURS
     *                  半天  ChronoUnit.HALF_DAYS
     *                  天    ChronoUnit.DAYS
     *                  月    ChronoUnit.MONTHS
     *                  年    ChronoUnit.YEARS
     *                  </P>
     * @return java.time.LocalDateTime
     * @author ryuunami
     */
    public static long betweenTwoTime(LocalDateTime startTime, LocalDateTime endTime, ChronoUnit field) {
        Period period = Period.between(LocalDate.from(startTime), LocalDate.from(endTime));
        if (field == ChronoUnit.YEARS) {
            return period.getYears();
        }
        if (field == ChronoUnit.MONTHS) {
            return period.getYears() * 12L + period.getMonths();
        }
        return field.between(startTime, endTime);
    }

    /**
     * 获取指定时间 加或减N周的第一天 00:00:00
     *
     * @param time
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime weekFirstDay(LocalDateTime time, int num) {
        int week = week(LocalDateTime.now());
        LocalDateTime newTime = subtract(LocalDateTime.now(), week - 1L, ChronoUnit.DAYS);
        newTime = plus(newTime, num * 7L, ChronoUnit.DAYS);
        return getDayStart(newTime);
    }

    /**
     * 获取指定时间 加或减N周的最后一天  23:59:59:999999
     *
     * @param time
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime weekLastDay(LocalDateTime time, int num) {
        int week = week(LocalDateTime.now());
        LocalDateTime newTime = plus(LocalDateTime.now(), 7L - week, ChronoUnit.DAYS);
        newTime = plus(newTime, num * 7L, ChronoUnit.DAYS);
        return getDayEnd(newTime);
    }

    /**
     * 获取指定月 加或减N月的第一天 00:00:00
     *
     * @param time
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime monthFirstDay(LocalDateTime time, int num) {
        LocalDateTime newTime = plus(time, num, ChronoUnit.MONTHS);
        newTime = newTime.with(TemporalAdjusters.firstDayOfMonth());
        return getDayStart(newTime);
    }

    /**
     * 获取指定月 加或减N月的最后一天 23:59:59:999999
     *
     * @param time
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime monthLastDay(LocalDateTime time, int num) {
        LocalDateTime newTime = plus(time, num, ChronoUnit.MONTHS);
        newTime = newTime.with(TemporalAdjusters.lastDayOfMonth());
        return getDayEnd(newTime);
    }

    /**
     * 获取指定年 加或减N年的第一天 00:00:00
     *
     * @param time
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime yearFirstDay(LocalDateTime time, int num) {
        LocalDateTime newTime = plus(time, num, ChronoUnit.YEARS);
        int year = newTime.getYear();
        // 年 月  天 时 分 秒 毫秒（这里精确到9位数）
        return LocalDateTime.of(year, 1, 1, 0, 0, 0);
    }

    /**
     * 获取指定年 加或减N年最后一天  23:59:59:999999
     *
     * @param time
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime yearLastDay(LocalDateTime time, int num) {
        LocalDateTime newTime = subtract(time, num, ChronoUnit.YEARS);
        int year = newTime.getYear();
        // 年 月  天 时 分 秒 毫秒（这里精确到6位数）
        return LocalDateTime.of(year, 12, 31, 23, 59, 59, 999999);
    }

    /**
     * 获取整点--  把指定时间的 分+秒设置为0
     *
     * @param time
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime getTheHour(LocalDateTime time) {
        // 分   // 秒   // 毫秒（这里精确到9位数）
        return time.withMinute(0)
                .withSecond(0)
                .withNano(0);
    }

    /**
     * 获取加或减N周的第一天
     * 
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime weekFirst(int num) {
        int week = week(LocalDateTime.now());
        LocalDateTime newTime = subtract(LocalDateTime.now(), week - 1, ChronoUnit.DAYS);
        newTime = plus(newTime, num * 7, ChronoUnit.DAYS);
        //formatTime(, "yyyy-MM-dd HH:mm:ss:SSS");
        return getDayStart(newTime);
    }

    /**
     * 获取加或减N周的最后一天
     * 
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime weekLast(int num) {
        int week = week(LocalDateTime.now());
        LocalDateTime newTime = plus(LocalDateTime.now(), 7 - week, ChronoUnit.DAYS);
        newTime = plus(newTime, num * 7, ChronoUnit.DAYS);
        return getDayEnd(newTime);
    }

    /**
     * 获取加或减N月的第一天
     *
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime monthFirst(int num) {
        LocalDateTime newTime = plus(LocalDateTime.now(), num, ChronoUnit.MONTHS);
        newTime = newTime.with(TemporalAdjusters.firstDayOfMonth());
        return getDayStart(newTime);
    }

    /**
     * 获取加或减N月的最后天
     *
     * @param num
     * @author ryuunami
     * @return java.time.LocalDateTime
     */
    public static LocalDateTime monthLast(int num) {
        LocalDateTime newTime = plus(LocalDateTime.now(), num, ChronoUnit.MONTHS);
        newTime = newTime.with(TemporalAdjusters.lastDayOfMonth());
        return getDayEnd(newTime);
    }

    /*************************↑↑↑↑↑计算↑↑↑↑↑***************************/

    /**
     * TODO  测试方法
     *
     * @param args
     * @return void
     * @author ws
     * @mail 1720696548@qq.com
     */
    public static void main(String[] args) {
        System.out.println("当前时间 ==> " + LocalDateTime.now());
        System.out.println("当前时间戳 ==> " + parseTimestamp(LocalDateTime.now()));
        System.out.println("比对Date()时间戳 ==> " + new Date().getTime());
        System.out.println("当前时间戳（秒） ==> " + parseSecond(LocalDateTime.now()));
        System.out.println("时间戳转Ldt ==> " + parseTimestamp(new Date().getTime()));
        System.out.println("Date戳转Ldt ==> " + parseLdt(new Date()));
        System.out.println("Ldt戳转Date ==> " + parseDate(LocalDateTime.now()));
        System.out.println("今天 ==> " + parseDayInt(LocalDateTime.now()));
        System.out.println("===========================================================");

        System.out.println("今天开始时间 ==> " + getDayStart(LocalDateTime.now()));
        System.out.println("今天结束时间 ==> " + getDayEnd(LocalDateTime.now()));
        System.out.println("构建自定义时间 ==> " + of(2020, 1, 1, 12, 00, 00, 999999999));
        System.out.println("指定格式 ==>  " + parse(LocalDateTime.now(), "yyyy-MM-dd HH:mm:ss:SSS"));

        System.out.println("=========================" + LocalDateTime.now() + " 之前 ==================================");
        System.out.println("10秒前 ==> " + subtract(LocalDateTime.now(), 10, ChronoUnit.SECONDS));
        System.out.println("10分前 ==> " + subtract(LocalDateTime.now(), 10, ChronoUnit.MINUTES));
        System.out.println("一小时前 ==> " + subtract(LocalDateTime.now(), 1, ChronoUnit.HOURS));
        System.out.println("半天前 ==> " + subtract(LocalDateTime.now(), 1, ChronoUnit.HALF_DAYS));
        System.out.println("一天前 ==> " + subtract(LocalDateTime.now(), 1, ChronoUnit.DAYS));
        System.out.println("一月前 ==> " + subtract(LocalDateTime.now(), 1, ChronoUnit.MONTHS));
        System.out.println("一年前 ==> " + subtract(LocalDateTime.now(), 1, ChronoUnit.YEARS));
        System.out.println("==========================" + LocalDateTime.now() + " 之后 ===================================");
        System.out.println("10秒后 ==> " + plus(LocalDateTime.now(), 10, ChronoUnit.SECONDS));
        System.out.println("10分后 ==> " + plus(LocalDateTime.now(), 10, ChronoUnit.MINUTES));
        System.out.println("一小时后 ==> " + plus(LocalDateTime.now(), 1, ChronoUnit.HOURS));
        System.out.println("半天后 ==> " + plus(LocalDateTime.now(), 1, ChronoUnit.HALF_DAYS));
        System.out.println("一天后 ==> " + plus(LocalDateTime.now(), 1, ChronoUnit.DAYS));
        System.out.println("一月后 ==> " + plus(LocalDateTime.now(), 1, ChronoUnit.MONTHS));
        System.out.println("一年后 ==> " + plus(LocalDateTime.now(), 1, ChronoUnit.YEARS));
        System.out.println("================================= 时间差 =====================================");
        //  输出 ====>
        LocalDateTime start = LocalDateTime.of(2019, 10, 13, 11, 11);
        LocalDateTime end = LocalDateTime.of(2020, 11, 13, 13, 13);
        System.out.println("输出:" + parse(start, "yyyy-MM-dd HH:mm:ss") + " -到- " + parse(end, "yyyy-MM-dd HH:mm:ss") + "的时间差");                                     //====> 年:1
        System.out.println("年:" + betweenTwoTime(start, end, ChronoUnit.YEARS));      // ====> 年:1
        System.out.println("月:" + betweenTwoTime(start, end, ChronoUnit.MONTHS));     // ====> 月:13
        System.out.println("日:" + betweenTwoTime(start, end, ChronoUnit.DAYS));       // ====> 日:396
        System.out.println("半日:" + betweenTwoTime(start, end, ChronoUnit.HALF_DAYS));// ====> 半日:792
        System.out.println("小时:" + betweenTwoTime(start, end, ChronoUnit.HOURS));    // ====> 小时:9506
        System.out.println("分钟:" + betweenTwoTime(start, end, ChronoUnit.MINUTES));  // ====> 分钟:570362
        System.out.println("秒:" + betweenTwoTime(start, end, ChronoUnit.SECONDS));    // ====> 秒:34221720
        System.out.println("毫秒:" + betweenTwoTime(start, end, ChronoUnit.MILLIS));   // ====> 毫秒:34221720000
        System.out.println("================================== 时间大小 ===================================");
        System.out.println("2019-10-13 11:11:00 < 2020-11-13 13:13:00 = " + isBefore(start, end)); //t1 < t2 = true
        System.out.println("2019-10-13 11:11:00 > 2020-11-13 13:13:00 = " + isAfter(start, end));  //t1 > t2 = true

        System.out.println("================================== 周几 ===================================");
        LocalDateTime of1 = LocalDateTime.of(2020, 4, 20, 0, 0);
        LocalDateTime of2 = LocalDateTime.of(2020, 4, 21, 0, 0);
        LocalDateTime of3 = LocalDateTime.of(2020, 4, 22, 0, 0);
        LocalDateTime of4 = LocalDateTime.of(2020, 4, 23, 0, 0);
        LocalDateTime of5 = LocalDateTime.of(2020, 4, 24, 0, 0);
        LocalDateTime of6 = LocalDateTime.of(2020, 4, 25, 0, 0);
        LocalDateTime of7 = LocalDateTime.of(2020, 4, 26, 0, 0);
        System.out.println(parse(of1, "yyyy-MM-dd") + " 是周 " + week(of1));
        System.out.println(parse(of2, "yyyy-MM-dd") + " 是周 " + week(of2));
        System.out.println(parse(of3, "yyyy-MM-dd") + " 是周 " + week(of3));
        System.out.println(parse(of4, "yyyy-MM-dd") + " 是周 " + week(of4));
        System.out.println(parse(of5, "yyyy-MM-dd") + " 是周 " + week(of5));
        System.out.println(parse(of6, "yyyy-MM-dd") + " 是周 " + week(of6));
        System.out.println(parse(of7, "yyyy-MM-dd") + " 是周 " + week(of7));
        System.out.println("=========================== 周开头和结束 ===============================");
        System.out.println(" 上周的周一是 " + weekFirst(-1));
        System.out.println(" 上周的周末是 " + weekLast(-1));
        System.out.println(" 本周的周一是 " + weekFirst(0));
        System.out.println(" 本周的周末是 " + weekLast(0));
        System.out.println(" 下周的周一是 " + weekFirst(1));
        System.out.println(" 下周的周末是 " + weekLast(1));
        System.out.println("=========================== 月开头和结束 ===============================");
        System.out.println(" 上月的月初是 " + monthFirst(-1));
        System.out.println(" 上月的月位是 " + monthLast(-1));
        System.out.println(" 本月的月初是 " + monthFirst(0));
        System.out.println(" 本月的月位是 " + monthLast(0));
        System.out.println(" 下月的月初是 " + monthFirst(1));
        System.out.println(" 下月的月位是 " + monthLast(1));
    }

}

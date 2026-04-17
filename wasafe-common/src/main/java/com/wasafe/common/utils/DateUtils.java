package com.wasafe.common.utils;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 日期时间工具类
 */
public class DateUtils {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DatePattern.NORM_DATE_PATTERN);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(DatePattern.NORM_TIME_PATTERN);

    private DateUtils() {
        // 工具类，禁止实例化
    }

    /**
     * 获取当前时间
     *
     * @return 当前时间
     */
    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    /**
     * 获取当前时间字符串（yyyy-MM-dd HH:mm:ss格式）
     *
     * @return 当前时间字符串
     */
    public static String nowStr() {
        return format(now());
    }

    /**
     * 格式化LocalDateTime为字符串
     *
     * @param dateTime 日期时间
     * @return 格式化后的字符串
     */
    public static String format(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    /**
     * 格式化Date为字符串
     *
     * @param date 日期
     * @return 格式化后的字符串
     */
    public static String format(Date date) {
        if (date == null) {
            return null;
        }
        return DateUtil.format(date, DatePattern.NORM_DATETIME_PATTERN);
    }

    /**
     * 解析字符串为LocalDateTime
     *
     * @param dateTimeStr 日期时间字符串
     * @return LocalDateTime
     */
    public static LocalDateTime parse(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
    }

    /**
     * 解析字符串为Date
     *
     * @param dateTimeStr 日期时间字符串
     * @return Date
     */
    public static Date parseDate(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) {
            return null;
        }
        DateTime dateTime = DateUtil.parse(dateTimeStr);
        return dateTime.toJdkDate();
    }

    /**
     * 将Date转换为LocalDateTime
     *
     * @param date Date对象
     * @return LocalDateTime
     */
    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * 将LocalDateTime转换为Date
     *
     * @param localDateTime LocalDateTime对象
     * @return Date
     */
    public static Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 计算两个时间之间的毫秒差
     *
     * @param start 开始时间
     * @param end 结束时间
     * @return 毫秒差
     */
    public static long diffMillis(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            return 0;
        }
        return java.time.Duration.between(start, end).toMillis();
    }

    /**
     * 计算两个时间之间的秒差
     *
     * @param start 开始时间
     * @param end 结束时间
     * @return 秒差
     */
    public static long diffSeconds(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            return 0;
        }
        return java.time.Duration.between(start, end).toSeconds();
    }

    /**
     * 在当前时间上增加秒数
     *
     * @param seconds 秒数
     * @return 增加后的时间
     */
    public static LocalDateTime plusSeconds(long seconds) {
        return now().plusSeconds(seconds);
    }

    /**
     * 在当前时间上增加分钟数
     *
     * @param minutes 分钟数
     * @return 增加后的时间
     */
    public static LocalDateTime plusMinutes(long minutes) {
        return now().plusMinutes(minutes);
    }

    /**
     * 在当前时间上增加小时数
     *
     * @param hours 小时数
     * @return 增加后的时间
     */
    public static LocalDateTime plusHours(long hours) {
        return now().plusHours(hours);
    }

    /**
     * 判断时间是否在指定范围内
     *
     * @param time 待判断时间
     * @param start 开始时间
     * @param end 结束时间
     * @return 是否在范围内
     */
    public static boolean isBetween(LocalDateTime time, LocalDateTime start, LocalDateTime end) {
        if (time == null || start == null || end == null) {
            return false;
        }
        return !time.isBefore(start) && !time.isAfter(end);
    }
}
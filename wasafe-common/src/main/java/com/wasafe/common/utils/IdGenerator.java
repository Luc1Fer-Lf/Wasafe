package com.wasafe.common.utils;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

import java.util.UUID;

/**
 * ID生成器工具类
 */
public class IdGenerator {
    private static final Snowflake SNOWFLAKE = IdUtil.getSnowflake();

    private IdGenerator() {
        // 工具类，禁止实例化
    }

    /**
     * 生成雪花算法ID（Long类型）
     *
     * @return 雪花算法ID
     */
    public static Long nextId() {
        return SNOWFLAKE.nextId();
    }

    /**
     * 生成雪花算法ID（字符串类型）
     *
     * @return 雪花算法ID字符串
     */
    public static String nextIdStr() {
        return String.valueOf(nextId());
    }

    /**
     * 生成UUID（32位，无横线）
     *
     * @return UUID字符串（无横线）
     */
    public static String uuid() {
        return IdUtil.fastSimpleUUID();
    }

    /**
     * 生成UUID（标准格式，有横线）
     *
     * @return UUID字符串（标准格式）
     */
    public static String uuidWithHyphen() {
        return UUID.randomUUID().toString();
    }

    /**
     * 生成插件UUID
     * 格式：plugin_{uuid}
     *
     * @return 插件UUID
     */
    public static String pluginUuid() {
        return "plugin_" + uuid();
    }

    /**
     * 生成任务UUID
     * 格式：task_{uuid}
     *
     * @return 任务UUID
     */
    public static String taskUuid() {
        return "task_" + uuid();
    }

    /**
     * 生成随机字符串（字母数字）
     *
     * @param length 长度
     * @return 随机字符串
     */
    public static String randomStr(int length) {
        return IdUtil.fastSimpleUUID().substring(0, Math.min(length, 32));
    }

    /**
     * 生成随机数字字符串
     *
     * @param length 长度
     * @return 随机数字字符串
     */
    public static String randomNumStr(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append((int) (Math.random() * 10));
        }
        return sb.toString();
    }
}
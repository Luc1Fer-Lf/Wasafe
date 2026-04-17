package com.wasafe.common.constant;

/**
 * 通用常量
 */
public class CommonConstant {
    // ========== 分页相关 ==========
    /**
     * 默认页码
     */
    public static final int DEFAULT_PAGE_NUM = 1;

    /**
     * 默认每页大小
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大每页大小
     */
    public static final int MAX_PAGE_SIZE = 100;

    // ========== 时间相关 ==========
    /**
     * 日期时间格式
     */
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 日期格式
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * 时间格式
     */
    public static final String TIME_FORMAT = "HH:mm:ss";

    // ========== 文件相关 ==========
    /**
     * Wasm文件扩展名
     */
    public static final String WASM_FILE_EXTENSION = ".wasm";

    /**
     * 最大Wasm文件大小（10MB）
     */
    public static final long MAX_WASM_FILE_SIZE = 10 * 1024 * 1024L;

    /**
     * MinIO存储桶名称
     */
    public static final String MINIO_BUCKET_NAME = "wasafe";

    // ========== 安全相关 ==========
    /**
     * JWT令牌前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 默认管理员角色
     */
    public static final String ROLE_ADMIN = "ADMIN";

    /**
     * 默认用户角色
     */
    public static final String ROLE_USER = "USER";

    // ========== 执行相关 ==========
    /**
     * 默认执行超时（秒）
     */
    public static final int DEFAULT_EXECUTION_TIMEOUT = 30;

    /**
     * 默认内存限制（MB）
     */
    public static final int DEFAULT_MEMORY_LIMIT_MB = 128;

    /**
     * 默认Wasm入口函数名
     */
    public static final String DEFAULT_WASM_ENTRY_FUNCTION = "execute";

    // ========== 缓存相关 ==========
    /**
     * 默认缓存过期时间（秒）
     */
    public static final long DEFAULT_CACHE_EXPIRE = 300L;

    /**
     * 插件缓存过期时间（秒）：1小时
     */
    public static final long PLUGIN_CACHE_EXPIRE = 3600L;

    /**
     * 任务结果缓存过期时间（秒）：24小时
     */
    public static final long TASK_RESULT_CACHE_EXPIRE = 24 * 3600L;

    // ========== HTTP相关 ==========
    /**
     * HTTP请求成功状态码
     */
    public static final int HTTP_SUCCESS = 200;

    /**
     * HTTP请求失败状态码
     */
    public static final int HTTP_BAD_REQUEST = 400;

    /**
     * HTTP未授权状态码
     */
    public static final int HTTP_UNAUTHORIZED = 401;

    /**
     * HTTP禁止访问状态码
     */
    public static final int HTTP_FORBIDDEN = 403;

    /**
     * HTTP资源不存在状态码
     */
    public static final int HTTP_NOT_FOUND = 404;

    /**
     * HTTP服务器错误状态码
     */
    public static final int HTTP_INTERNAL_ERROR = 500;
}
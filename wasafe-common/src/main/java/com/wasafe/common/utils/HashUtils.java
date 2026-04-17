package com.wasafe.common.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.DigestAlgorithm;
import cn.hutool.crypto.digest.Digester;

import java.nio.charset.StandardCharsets;

/**
 * 哈希工具类
 */
public class HashUtils {
    private static final Digester SHA256_DIGESTER = new Digester(DigestAlgorithm.SHA256);
    private static final Digester MD5_DIGESTER = new Digester(DigestAlgorithm.MD5);

    private HashUtils() {
        // 工具类，禁止实例化
    }

    /**
     * 计算字符串的SHA256哈希值
     *
     * @param input 输入字符串
     * @return SHA256哈希值（16进制字符串）
     */
    public static String sha256(String input) {
        if (input == null) {
            return null;
        }
        return SHA256_DIGESTER.digestHex(input);
    }

    /**
     * 计算字节数组的SHA256哈希值
     *
     * @param bytes 输入字节数组
     * @return SHA256哈希值（16进制字符串）
     */
    public static String sha256(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        return SHA256_DIGESTER.digestHex(bytes);
    }

    /**
     * 计算字符串的MD5哈希值
     *
     * @param input 输入字符串
     * @return MD5哈希值（16进制字符串）
     */
    public static String md5(String input) {
        if (input == null) {
            return null;
        }
        return MD5_DIGESTER.digestHex(input);
    }

    /**
     * 计算字节数组的MD5哈希值
     *
     * @param bytes 输入字节数组
     * @return MD5哈希值（16进制字符串）
     */
    public static String md5(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        return MD5_DIGESTER.digestHex(bytes);
    }

    /**
     * 计算文件的SHA256哈希值
     *
     * @param filePath 文件路径
     * @return SHA256哈希值（16进制字符串）
     */
    public static String sha256File(String filePath) {
        return SHA256_DIGESTER.digestHex(FileUtil.getInputStream(filePath));
    }

    /**
     * 计算文件的MD5哈希值
     *
     * @param filePath 文件路径
     * @return MD5哈希值（16进制字符串）
     */
    public static String md5File(String filePath) {
        return MD5_DIGESTER.digestHex(FileUtil.getInputStream(filePath));
    }

    /**
     * 计算带盐值的哈希值（SHA256）
     *
     * @param input 输入字符串
     * @param salt 盐值
     * @return 带盐哈希值
     */
    public static String sha256WithSalt(String input, String salt) {
        if (input == null || salt == null) {
            return null;
        }
        String saltedInput = input + salt;
        return sha256(saltedInput);
    }

    /**
     * 验证哈希值
     *
     * @param input 输入字符串
     * @param hash 待验证的哈希值
     * @return 是否匹配
     */
    public static boolean verifySha256(String input, String hash) {
        if (input == null || hash == null) {
            return false;
        }
        String computedHash = sha256(input);
        return computedHash.equalsIgnoreCase(hash);
    }

    /**
     * 生成随机盐值
     *
     * @param length 盐值长度
     * @return 随机盐值
     */
    public static String generateSalt(int length) {
        return SecureUtil.generateKey(DigestAlgorithm.MD5.getValue()).getEncoded()
                .toString().substring(0, Math.min(length, 32));
    }

    /**
     * 生成API密钥（SHA256哈希）
     *
     * @param prefix 前缀
     * @return API密钥
     */
    public static String generateApiKey(String prefix) {
        String random = IdGenerator.uuid() + System.currentTimeMillis();
        String hash = sha256(random);
        return prefix + "_" + hash.substring(0, 32);
    }

    /**
     * 计算JSON字符串的哈希值（用于参数去重）
     *
     * @param json JSON字符串
     * @return 哈希值
     */
    public static String hashJsonParams(String json) {
        if (json == null) {
            return null;
        }
        // 标准化JSON：去除空格和换行
        String normalized = json.replaceAll("\\s+", "");
        return sha256(normalized);
    }
}
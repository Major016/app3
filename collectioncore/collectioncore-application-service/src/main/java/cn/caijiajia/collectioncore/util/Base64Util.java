package cn.caijiajia.collectioncore.util;

import lombok.extern.slf4j.Slf4j;

import java.util.Base64;

/**
 * 文件名：Base64Util
 * 创建日期：2025/2/6
 * 作者：wangtianqi
 */
@Slf4j
public class Base64Util {

    /**
     * 将Base64编码的字符串解码为字节数组
     *
     * @param base64Audio Base64编码的音频字符串
     * @return 解码后的字节数组
     * @throws IllegalArgumentException 如果输入的字符串不是有效的Base64编码
     */
    public static byte[] decode(String base64Audio) {
        try {
            // 解码 Base64 字符串为字节数组
            return Base64.getDecoder().decode(base64Audio);
        } catch (IllegalArgumentException e) {
            log.error("Base64 decode error", e);
            throw e;
        }
    }

}
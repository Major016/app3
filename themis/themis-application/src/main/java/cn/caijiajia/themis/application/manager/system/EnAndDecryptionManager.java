package cn.caijiajia.themis.application.manager.system;

import cn.caijiajia.kms.starter.SecretKeyClient;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.system.SysTokenBO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.domain.config.SecretKeyConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

/**
 * EnAndDecryptionManager
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class EnAndDecryptionManager {
    @Resource
    private SecretKeyClient secretKeyClient;
    @Resource
    private Configs configs;

    /**
     * encryptUserId
     *
     * @param sysTokenBO sysTokenBO
     * @return String
     */
    public String encryptUserId(SysTokenBO sysTokenBO) {
        return sha256rEncrypt(JsonUtil.writeValueAsString(sysTokenBO));
    }

    /**
     * encryptFileId
     *
     * @param fileId fileId
     * @return String
     */
    public String encryptFileId(Long fileId) {
        final SecretKeyConfig secretKeyConfig = configs.getSecretKeyConfig();
        return secretKeyClient.encrypt(secretKeyConfig.getFileIdKey(), String.valueOf(fileId), null);
    }

    /**
     * encrypt
     *
     * @param str str
     * @return String
     */
    public String encrypt(String str) {
        final SecretKeyConfig secretKeyConfig = configs.getSecretKeyConfig();
        return secretKeyClient.encrypt(secretKeyConfig.getCommonKey(), str, null);
    }

    /**
     * decrypt
     *
     * @param str str
     * @return String
     */
    public String decrypt(String str) {
        return secretKeyClient.decrypt(str, null);
    }

    /**
     * decrypt
     *
     * @param str             str
     * @param extensionParams extensionParams
     * @return String
     */
    public String decrypt(String str, Map<String, String> extensionParams) {
        return secretKeyClient.decrypt(str, extensionParams);
    }

    /**
     * encrypt
     *
     * @param input input
     * @return String
     */
    public static String md5Encrypt(String input) {
        try {
            // 创建加密对象
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : messageDigest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("error", e);
            return null;
        }
    }

    /**
     * SHA-256加密
     *
     * @param input input
     * @return String
     */
    public static String sha256rEncrypt(String input) {
        // 创建加密对象
        MessageDigest messageDigest;
        String encdeStr = StringUtils.EMPTY;
        try {
            // 获取加密对象
            messageDigest = MessageDigest.getInstance("SHA-256");
            // 将加密后的结果转换为字符串
            byte[] hash = messageDigest.digest(input.getBytes(StandardCharsets.UTF_8));
            encdeStr = Hex.encodeHexString(hash);
        } catch (Exception e) {
            log.error("error", e);
        }
        return encdeStr;
    }

}

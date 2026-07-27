package cn.caijiajia.aresplus.application.service;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.collectionbase.encrypt.EncryptUtil;
import cn.caijiajia.collectionbase.enums.EncryptArithmetic;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 加解密服务
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class EncryptService {
    @Resource
    private Configs configs;

    /**
     * 加密Id-MD5
     *
     * @param input 输入Id
     * @return String 加密后的内容
     */
    public String encryptByMd5(String input) {
        String output;
        try {
            output = EncryptUtil.encrypt(EncryptArithmetic.MD5, input);
        } catch (Exception e) {
            log.error("encrypt error,input:{}", input, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "加密失败，请联系系统管理员！");
        }
        return output;
    }

    /**
     * 加密Id
     *
     * @param input 输入Id
     * @return String 加密后的内容
     */
    public String encrypt(Long input) {
        String commonAesKey = configs.getCommonAesKey();
        String output;
        try {
            output = EncryptUtil.encryptAndBase64Encode(EncryptArithmetic.AES, String.valueOf(input), commonAesKey);
        } catch (Exception e) {
            log.error("encrypt error,input:{}", input, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "加密失败，请联系系统管理员！");
        }
        return output;
    }

    /**
     * 加密
     *
     * @param input 输入
     * @return String 加密后的内容
     */
    public String encrypt(String input) {
        String commonAesKey = configs.getCommonAesKey();
        String output;
        try {
            output = EncryptUtil.encryptAndBase64Encode(EncryptArithmetic.AES, input, commonAesKey);
        } catch (Exception e) {
            log.error("encrypt error,input:{}", input, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "加密失败，请联系系统管理员！");
        }
        return output;
    }

    /**
     * 解密IdEn
     *
     * @param input 加密后的内容
     * @return Long id
     */
    public Long decrypt(String input) {
        String commonAesKey = configs.getCommonAesKey();
        String output;
        try {
            output = EncryptUtil.base64DecodeAndDecrypt(EncryptArithmetic.AES, input, commonAesKey);
        } catch (Exception e) {
            log.error("decrypt error,input:{}", input, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "解密失败，请联系系统管理员！");
        }
        return Long.parseLong(output);
    }

}

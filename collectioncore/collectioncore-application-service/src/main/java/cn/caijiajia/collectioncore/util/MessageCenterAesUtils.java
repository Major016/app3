package cn.caijiajia.collectioncore.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLDecoder;
import java.security.Key;
import java.security.SecureRandom;


/**
 * 通知中心aes加密工具
 * @author liuxiang2640
 * @date 2024/9/5
 */
public class MessageCenterAesUtils {
    private static final String ALGO = "AES";
    private static final byte[] CHUNK_SEPARATOR = {'\r', '\n'};
    private static final String encode = "UTF-8";
    /**
     * aes加密
     * @param data 数据
     * @param keyValue 加密key
     * @return 密文
     * @throws Exception 异常
     */
    public static String encrypt(String data,byte[] keyValue) throws Exception {
        Key key = generateKey(keyValue);
        Cipher c = Cipher.getInstance(ALGO);
        c.init(Cipher.ENCRYPT_MODE, key);
        byte[] encVal = c.doFinal(data.getBytes());
        return java.util.Base64.getEncoder().encodeToString(encVal);
    }

    /**
     * aes解密
     * @param encryptedData 密文
     * @param keyValue 加密key
     * @return 密文
     * @throws Exception 异常
     */
    public static String decrypt(String encryptedData,byte[] keyValue) throws Exception {
        Key key = generateKey(keyValue);
        Cipher c = Cipher.getInstance(ALGO);
        c.init(Cipher.DECRYPT_MODE, key);
        byte[] decordedValue = java.util.Base64.getDecoder().decode(encryptedData);
        byte[] decValue = c.doFinal(decordedValue);
        return new String(decValue);
    }

    /**
     * generateKey
     * @param keyValue 字节数据
     * @return 秘钥key
     */
    private static Key generateKey(byte[] keyValue) {
        return new SecretKeySpec(keyValue, ALGO);
    }


    /**
     * 报文 aes解密
     * @param content 解密内容
     * @param pwdKey 渠道密码
     * @return 明文报文
     * @throws Exception 异常
     */
    public static String decrypt(String content, String pwdKey) throws Exception {
        if (StringUtils.isBlank(content) || StringUtils.isBlank(pwdKey)) {
            throw new IllegalArgumentException("参数不合法");
        }
        SecretKeySpec key = sha1PRNG(pwdKey);
        // 创建密码器
        Cipher cipher = Cipher.getInstance("AES");
        // 初始化
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] result = cipher.doFinal(new Base64(0, CHUNK_SEPARATOR, true).decode(content));
        //URL解码
        return URLDecoder.decode(new String(result, encode), encode);
    }

    /**
     * 生成sha1PRNG
     * @param pwdKey 渠道密码
     * @return key
     * @throws Exception 异常
     */
    private static SecretKeySpec sha1PRNG(String pwdKey) throws Exception {
        KeyGenerator kgen = KeyGenerator.getInstance("AES");
        SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
        secureRandom.setSeed(pwdKey.getBytes());
        kgen.init(128, secureRandom);
        SecretKey secretKey = kgen.generateKey();
        byte[] enCodeFormat = secretKey.getEncoded();
        SecretKeySpec key = new SecretKeySpec(enCodeFormat, "AES");
        return key;
    }

    public static void main(String[] args) {

        //测试电销名单参数更新接口，请求json body
        String content="BMU-Sj3m01HxqdEOdTa4X_IywTH56ch61U5S3hIXOlHfHdEEjRJSaa29iuAoWhh4Tmf-RiFnAE9NuiC4yiFQpPd_1-9zE0F_97fIkyLysxeBkuSv52CiexywcW_zgQ2R4SN4U_PbG_c-7-Y2vrChc_qbtRLoVjZMVrSgkZQF8f6tNYxVxDDCB2GGYf5o-nH9otC2S8v14jpSF6mRIArA_hJb8GLTTwJ6V4C36BFAlkEu_ejXtJs4teLUn4PEte4K9Xd_VnLXler9CeCKUiqff6Ygus2jk-oBeqDaub3_gCaztI5_xlAIzIfipF9WjbAhvBqv4V_f7WMLcMtVgmG6CMqF3EKLciBRx9TzdacHx8HBndXur2o_8M4RguX4P8EvZX05ZIzlaqa24pUifSLasU_EoEXG7evSvcL3XrjuwluaOUuthVB3ubUQ2dOpnWn7kk2men9Hk3a65tY-byogKxDCR79chTSftkzlAB8j5rs0NzPeCYi0i5lRZrx94GezU2WHcEcp-ndY0KH4BNXGEfTmcoHTcD6VY7XKMrx_VJTPUFzN0vhoCmCb7r_-dRIiaaENNmK2BOL5R3cHfc4-vXeYDruZlHuFMV_km9j2JmeRLgm_4gQI5SoOtFeykJgZ2WHjwk9JfEgpbCnx1OoaVmGZOS67JAA0Qt8DEJCzmu-Et9kPQpki-LO5mZF1VKOnPdRM_vRpnoPS9Z69tc-DAIJJxpsWJ9TA_mujcYkj-3JioG2iajOPzPjMCqqy2AZVMlaclbYjYAIvIoYBtrKP-w";
        String pwdKey = "airobot_dx_pwd";

        String decrypt = null;
        try {
            decrypt = decrypt(content, pwdKey);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        System.out.println(decrypt);
    }
}

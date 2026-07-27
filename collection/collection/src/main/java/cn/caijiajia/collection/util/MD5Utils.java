package cn.caijiajia.collection.util;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Formatter;

/**
 *
 * @author changyong
 * @date 2020/4/29 | 7:57 下午
 *
 * @Description
 */
public class MD5Utils {

    public static String stringToMD5(String plainText) {
        byte[] secretBytes = null;
        try {
            secretBytes = MessageDigest.getInstance("md5").digest(
                    plainText.getBytes());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("没有这个md5算法！");
        }
        String md5code = new BigInteger(1, secretBytes).toString(16);
        for (int i = 0; i < 32 - md5code.length(); i++) {
            md5code = "0" + md5code;
        }
        return md5code;
    }

    //MD5加密
    public static String MD5(String sourceStr) {
        String result = "";
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(sourceStr.getBytes("UTF-8"));
            byte b[] = md.digest();
            int i;
            StringBuffer strBuffer =  new StringBuffer("");
            for(int offset=0;offset<b.length;offset++) {
                i = b[offset];
                if(i<0) {
                    i+=256;
                }
                if(i<16) {
                    strBuffer.append("0");
                }
                strBuffer.append(Integer.toHexString(i));
            }
            result =  strBuffer.toString();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    // HMACSHA256加密签名
    public static String getSign(String appId,String secretAccessKey) {
        SecretKey secretKey =  new SecretKeySpec(secretAccessKey.getBytes(),"HmacSHA256");
        StringBuffer strBuffer =  new StringBuffer();
        try {
            Mac mac = Mac.getInstance(secretKey.getAlgorithm());
            mac.init(secretKey);
            final byte[] hmac = mac.doFinal(appId.getBytes());
            Formatter formatter = new Formatter(strBuffer);
            for(byte b : hmac) {
                formatter.format("%02x",b);
            }
            formatter.close();
            return strBuffer.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "" ;
        }
    }

}

package cn.caijiajia.collectionchannel.application.util;

import com.alibaba.fastjson.JSON;
import org.apache.commons.lang.StringUtils;

import java.math.BigInteger;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PinAn API request builder and signature utility
 * 对所有传入参数按照字段名的 ASCII 码从小到大排序，生成需要sha256加密的url参数串
 */
public class PinAnApiUtil {

    /**
     * Build signature for PinAn API using SHA256
     * Sorts all parameters by ASCII code, appends key, then generates SHA256 hash
     *
     * @param paraMap    参数的键值对
     * @param pakey      密钥签名
     * @param urlEncode  是否对参数键值对的val进行utf-8编码
     * @param keyToLower 是否对参数键值对的key转为小写
     * @return sha256加密后的大写url参数串
     */
    public static String getVerCode(Map<String, String> paraMap,
                                    String pakey,
                                    boolean urlEncode,
                                    boolean keyToLower) {
        String buff = "";
        Map<String, String> tmpMap = paraMap;
        try {
            List<Map.Entry<String, String>> infoIds =
                    new ArrayList<Map.Entry<String, String>>(tmpMap.entrySet());
            // 对所有传入参数按照字段名的 ASCII 码从小到大排序
            Collections.sort(infoIds, new Comparator<Map.Entry<String, String>>() {
                @Override
                public int compare(Map.Entry<String, String> o1, Map.Entry<String, String> o2) {
                    int i = o1.getKey().compareTo(o2.getKey());
                    //key相同则按value排序
                    if (i == 0) {
                        return o1.getValue().compareTo(o2.getValue());
                    } else {
                        return i;
                    }
                }
            });
            // 构造URL 键值对的格式
            StringBuilder buf = new StringBuilder();
            for (Map.Entry<String, String> item : infoIds) {
                if (StringUtils.isNotBlank(item.getKey())) {
                    String key = item.getKey();
                    String val = item.getValue();
                    if (urlEncode) {
                        val = URLEncoder.encode(val, "utf-8");
                    }
                    if (keyToLower) {
                        buf.append(key.toLowerCase()).append("=").append(val);
                    } else {
                        buf.append(key).append("=").append(val);
                    }
                    buf.append("&");
                }
            }
            buf = buf.append("key=").append(pakey);
            buff = buf.toString();
        } catch (Exception e) {
            return null;
        }
        return getSHA256(buff).toUpperCase();
    }

    /**
     * Build signature for virtual number query request
     * sig = MD5(userName + virtualId + showNumber + paKey)
     *
     * @param userName   user name
     * @param virtualId  virtual ID
     * @param showNumber show number
     * @param paKey      PA key (secret)
     * @return MD5 signature (lowercase)
     */
    public static String buildSignature(String userName, String virtualId, String showNumber, String paKey) {
        String signStr = userName + virtualId + showNumber + paKey;
        return md5(signStr);
    }

    /**
     * 对字符串进行MD5加密
     *
     * @param str 需要加密的字符串
     * @return 小写MD5字符串 32位
     */
    public static String md5(String str) {
        MessageDigest digest;

        try {
            digest = MessageDigest.getInstance("MD5");
            digest.update(str.getBytes());
            return new BigInteger(1, digest.digest()).toString(16);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 利用java原生的类实现sha256加密
     *
     * @param str 需要加密的字符串
     * @return SHA256加密结果
     */
    public static String getSHA256(String str) {
        MessageDigest messageDigest;
        String encodestr = "";
        try {
            messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(str.getBytes(StandardCharsets.UTF_8));
            encodestr = byte2Hex(messageDigest.digest());
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return encodestr;
    }

    /**
     * 将byte转为16进制
     *
     * @param bytes 字节数组
     * @return 16进制字符串
     */
    private static String byte2Hex(byte[] bytes) {
        StringBuilder stringBuffer = new StringBuilder();
        String temp = null;
        for (int i = 0; i < bytes.length; i++) {
            temp = Integer.toHexString(bytes[i] & 0xFF);
            if (temp.length() == 1) {
                //1得到一位的进行补0操作
                stringBuffer.append("0");
            }
            stringBuffer.append(temp);
        }
        return stringBuffer.toString();
    }

    /**
     * 移除所有空白字符
     *
     * @param str 输入字符串
     * @return 移除空白后的字符串
     */
    public static String replaceAllBlank(String str) {
        String s = "";
        if (str != null) {
            Pattern p = Pattern.compile("\\s*|\t|\r|\n");
                         /*\n 回车(\u000a)
                         \t 水平制表符(\u0009)
                         \s 空格(\u0008)
                         \r 换行(\u000d)*/
            Matcher m = p.matcher(str);
            s = m.replaceAll("");
        }
        return s;
    }

    /**
     * Convert object to map and generate signature.
     * Excludes sig field itself.
     *
     * @param obj   request object
     * @param pakey signature key
     * @return generated signature
     */
    public static String generateSigFromObject(Object obj, String pakey) {
        String json = JSON.toJSONString(obj);
        Map<String, Object> jsonMap = JSON.parseObject(json, Map.class);
        Map<String, String> map = new HashMap<String, String>();

        for (Map.Entry<String, Object> e : jsonMap.entrySet()) {
            if (!"sig".equals(e.getKey())) {
                map.put(e.getKey(), replaceAllBlank(JSON.toJSONString(e.getValue())));
            }
        }

        return getVerCode(map, pakey, true, true);
    }

    /**
     * 对敏感字段做SHA256，返回大写32字节hex字符串
     *
     * @param str 原始字符串
     * @return SHA256大写十六进制
     */
    public static String sha256Upper(String str) {
        if (str == null) {
            return null;
        }
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(str.getBytes(StandardCharsets.UTF_8));
            return byte2Hex(digest).toUpperCase();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256计算失败", e);
        }
    }
}

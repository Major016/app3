package cn.caijiajia.aresplus.application.utils;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.*;

/**
 * 平安签名工具类
 * 用于生成失联修复补全接口的签名
 *
 */
public class PinganSigUtil {

    /**
     * 生成平安接口簽名
     *
     * @param paraMap    參數的鍵值對
     * @param pakey      密鑰簽名
     * @param urlEncode  是否對參數值進行 UTF-8 編碼
     * @param keyToLower 是否對參數鍵轉為小寫
     * @return SHA256 加密後的大寫簽名字符串
     */
    public static String generateSignature(Map<String, String> paraMap,
                                           String pakey,
                                           boolean urlEncode,
                                           boolean keyToLower) {
        try {
            List<Map.Entry<String, String>> entries = new ArrayList<>(paraMap.entrySet());

            // 對所有參數按照字段名的 ASCII 碼從小到大排序
            Collections.sort(entries, new Comparator<Map.Entry<String, String>>() {
                @Override
                public int compare(Map.Entry<String, String> o1, Map.Entry<String, String> o2) {
                    int keyCompare = o1.getKey().compareTo(o2.getKey());
                    // key 相同則按 value 排序
                    if (keyCompare == 0) {
                        return o1.getValue().compareTo(o2.getValue());
                    }
                    return keyCompare;
                }
            });

            // 構造 URL 鍵值對格式
            StringBuilder buf = new StringBuilder();
            for (Map.Entry<String, String> entry : entries) {
                if (StringUtils.isNotBlank(entry.getKey())) {
                    String key = entry.getKey();
                    String val = entry.getValue();

                    if (urlEncode) {
                        val = URLEncoder.encode(val, "UTF-8");
                    }

                    if (keyToLower) {
                        buf.append(key.toLowerCase()).append("=").append(val);
                    } else {
                        buf.append(key).append("=").append(val);
                    }
                    buf.append("&");
                }
            }

            // 添加密鑰
            buf.append("key=").append(pakey);

            // SHA256 加密並轉大寫
            String toSign = buf.toString();
            byte[] hash = DigestUtils.sha256(toSign);
            return bytesToHex(hash).toUpperCase();

        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("生成簽名失敗", e);
        }
    }

    /**
     * 將 byte 數組轉為十六進制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(b & 0xFF);
            if (hex.length() == 1) {
                sb.append("0");
            }
            sb.append(hex);
        }
        return sb.toString();
    }
}

package cn.caijiajia.collection.util;

import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @ClassName: SHA256Util.java
 * @description:
 * @author:
 * @create: 2019-05-27 14:27
 **/
public class SHA256Util {

        public static String getSHA256S(String str) {
            String encodeStr = "";

            try {
                MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
                str.getBytes("UTF-8");
                messageDigest.update(str.getBytes("UTF-8"));
                encodeStr = byte2Hex(messageDigest.digest());
            } catch (NoSuchAlgorithmException var4) {
                var4.printStackTrace();
            } catch (UnsupportedEncodingException var5) {
                var5.printStackTrace();
            }

            return StringUtils.upperCase(encodeStr);
        }

        private static String byte2Hex(byte[] bytes) {
            StringBuffer stringBuffer = new StringBuffer();
            String temp = null;

            for(int i = 0; i < bytes.length; ++i) {
                temp = Integer.toHexString(bytes[i] & 255);
                if (temp.length() == 1) {
                    stringBuffer.append("0");
                }

                stringBuffer.append(temp);
            }

            return stringBuffer.toString();
        }
    }

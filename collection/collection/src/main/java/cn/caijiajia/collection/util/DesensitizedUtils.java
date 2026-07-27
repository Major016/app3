package cn.caijiajia.collection.util;

import jodd.util.MathUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 脱敏安全信息
 */
public class DesensitizedUtils {
    private static final Logger logger = LoggerFactory.getLogger(DesensitizedUtils.class);
    private static final Pattern p = Pattern.compile("\\d{7,}");
    private static final String REG_EPX = "[^\\u4e00-\\u9fa5_a-zA-Z0-9]";

    /**
     * 【银行卡号】前四位，后四位，其他用星号隐藏每位1个星号，比如：6222************1234
     *
     * @param cardNum
     * @return
     */
    public static String desensitizeBankCard(String cardNum) {
        try {
            if (cardNum != null && cardNum.length() >= 9) {
                cardNum = desensitize(cardNum, 4, 4);
            }
        } catch (Exception e) {
        }

        return cardNum;
    }

    /**
     * 【手机号码】前三位，后四位，其他隐藏，比如：135****6810
     *
     * @param mobileNo
     * @return
     */
    public static String desensitizeMobileNo(String mobileNo) {
        try {
            if (mobileNo != null && mobileNo.length() >= 11) {
                mobileNo = desensitize(mobileNo, 3, 4);
            }
        } catch (Exception e) {
        }

        return mobileNo;
    }

    /**
     * 【手机号码】前三位，后四位，其他隐藏，比如：135####6810
     *  sftp上传文件时会对文件名中的 "*"、"?"校验
     *
     * @param mobileNo
     * @return
     */
    public static String desensitizeMobileNoV2(String mobileNo) {
        try {
            if (mobileNo != null && mobileNo.length() >= 11) {
                //前left位
                StringBuffer sb = new StringBuffer(mobileNo.substring(0, 3));
                //中间length-left-right
                sb.append(StringUtils.rightPad("", mobileNo.length() - 3 - 4, '0'));
                //尾部 right位
                sb.append(mobileNo.substring(mobileNo.length() - 4));
                mobileNo = sb.toString();
            }
        } catch (Exception e) {
        }

        return mobileNo;
    }

    /**
     * 【身份证号】显示最后四位，其他隐藏。共计18位或者15位，比如：*************1234
     *
     * @param idCardNo
     * @return
     */
    public static String desensitizeIdCardNo(String idCardNo) {
        try {
            if (idCardNo != null && idCardNo.length() >= 15) {
                idCardNo = desensitize(idCardNo, 0, 4);
            }
        } catch (Exception e) {
        }

        return idCardNo;
    }

    /**
     * 对字符串前left位保留，后right位保留，其他位用*掩码
     *
     * @param str   目标字符串
     * @param left  前多少位保留
     * @param right 后多少位保留
     * @return
     */
    public static String desensitize(String str, int left, int right) {
        if (str == null || str.length() < left + right) {
            return str;
        }
        //前left位
        StringBuffer sb = new StringBuffer(str.substring(0, left));
        //中间length-left-right
        sb.append(StringUtils.rightPad("", str.length() - left - right, '*'));
        //尾部 right位
        sb.append(str.substring(str.length() - right));
        return sb.toString();
    }

    public static String desensitizedName(String fullName){
        try {
            if (StringUtils.isNotEmpty(fullName)) {
                String name = StringUtils.left(fullName, 1);
                return StringUtils.rightPad(name, StringUtils.length(fullName), "*");
            }
        } catch (Exception e) {
        }
        return fullName;
    }

    // 自己造一个身份证号，假的身份证使用，有些供应商需要身份证号来识别用户关系，对接会校验该数据是否准确
    // 这里就给推送的是合理的，但是是生成的一个身份证号
    public static String desensitization(String certCode) {
        if (StringUtils.isBlank(certCode)) {
            return null;
        }
        StringBuffer sb = new StringBuffer();
        sb.append(certCode.substring(0, 4));
        sb.append("1021");
        sb.append(MathUtil.randomInt(100000, 999999));
        sb.append(certCode.substring(certCode.length() - 4, certCode.length() - 1));
        sb.append("1");
        return sb.toString();
    }

    /**
     * 将字符串开始位置到结束位置之间的字符用指定字符替换
     *
     * @param sourceStr   待处理字符串
     * @param begin       开始位置
     * @param end         结束位置
     * @param replacement 替换字符
     * @return
     */
    private static String replaceBetween(String sourceStr, int begin, int end, String replacement) {
        if (sourceStr == null) {
            return "";
        }
        if (replacement == null) {
            replacement = "*";
        }
        int replaceLength = end - begin;
        if (StringUtils.isNotBlank(sourceStr) && replaceLength > 0) {
            StringBuilder sb = new StringBuilder(sourceStr);
            sb.replace(begin, end, StringUtils.repeat(replacement, replaceLength));
            return sb.toString();
        } else {
            return sourceStr;
        }
    }

    /**
     * 只显示后4位，其他用*号替代 范例：*******9303
     *
     * @param mobile
     * @return
     */
    public static String desensitizeMobile(String mobile){
        if (mobile == null) {
            return "";
        }
        return replaceBetween(mobile, 0, mobile.length() - 4, null);
    }


    /**
     * 字符串号码脱敏
     *  7位座机
     * @param phone
     * @return
     */
    public static String encryptStr(String phone, List<String> list) {
        if (StringUtils.isBlank(phone)) {
            return phone;
        }
        String oldPhone = phone;
        for (String str : list) {
            phone = StringUtils.remove(phone, str);
        }
        Matcher matcher = p.matcher(phone);
        if (!matcher.find()) {
            return oldPhone;
        }
        return encryptRemark(phone);
    }

    /**
     * 备注：出现连续4位（不含4位）以上数字时，只保留后4位其余数字用“*”替代
     * @param remark
     * @return
     */
    public static String encryptRemark(String remark){
        if(StringUtils.isEmpty(remark)){
            return "";
        }
        Matcher m = p.matcher(remark);
        while (m.find()) {
            String x = "";
            String v = "";
            StringBuilder i = new StringBuilder();
            if(m.group()!=null){
                x = m.group().substring(m.group().length()-4, m.group().length());
                v = m.group().substring(0, m.group().length()-4);
                for (int j = 0; j < v.length(); j++) {
                    i.append("*");
                }
                remark = remark.replaceFirst(m.group(),i + x);
            }
        }
        return remark;
    }

    /**
     * 【地址】隔字脱敏
     *
     * @param address 地址
     */
    public static String desensitizeAddress(String address) {
        if (StringUtils.isBlank(address)) {
            return null;
        }
        try {
            address = address.replaceAll(REG_EPX, "*");
            String[] strArray = address.split("");
            StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < strArray.length; i++) {
                String a = CommonUtils.isOdd(i) ? "*" : String.valueOf(strArray[i]);
                stringBuilder.append(a);
            }
            address = stringBuilder.toString();
        } catch (Exception e) {
            logger.error("error", e);
        }
        return address;
    }

    /**
     * 【email】显示前四，范例：1234xx@xxx.com
     *
     * @param email email
     * @return String
     */
    public static String desensitizeEmail(String email) {
        StringBuilder sb = new StringBuilder(email);
        //邮箱账号名只显示前两位
        int atPosition = sb.indexOf("@");
        if (atPosition > 4) {
            sb.replace(4, atPosition, StringUtils.repeat("*", atPosition - 4));
        }
        return sb.toString();
    }

}

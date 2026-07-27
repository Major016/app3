package cn.caijiajia.collection.common.utils;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 脱敏安全信息
 */
public class DesensitizedUtils {

    private static final String REG_EPX = "[^\\u4e00-\\u9fa5_a-zA-Z0-9]";

    private static final Pattern p = Pattern.compile("\\d{7,}");

    /**
     * 【银行卡号】前四位，后四位，其他用星号隐藏每位1个星号，比如：6222************1234
     *
     * @param cardNum
     * @return
     */
    public static String desensitizeBankCard(String cardNum) {
        try {
            if (StringUtils.isNotBlank(cardNum)) {
                List<String> cardNoList = Lists.newArrayList();

                String[] cardNoArray = cardNum.split(",");
                if (cardNoArray.length > 0) {
                    for (int i = 0; i < cardNoArray.length; i++) {
                        if (StringUtils.isBlank(cardNoArray[i]) || cardNum.length() < 9) {
                            continue;
                        }
                        cardNoList.add(desensitize(cardNoArray[i], 4, 4));
                    }

                }
                cardNum = Joiner.on(",").skipNulls().join(cardNoList);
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
     * 【身份证号】显示最后四位，其他隐藏。共计18位或者15位，比如：*************1234
     *
     * @param idCardNo
     * @return
     */
    public static String desensitizeCertCardNo(String idCardNo) {
        try {
            if (idCardNo != null && idCardNo.length() >= 15) {
                idCardNo = desensitize(idCardNo, 4, 4);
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

    /**
     * 对字符串前left位保留，后right位保留，其他位用*掩码
     *
     * @param str   目标字符串
     * @param left  前多少位保留
     * @param right 后多少位保留
     * @return
     */
    public static String desensitize(String str, int left, int right,char padChar) {
        if (str == null || str.length() < left + right) {
            return str;
        }
        //前left位
        StringBuffer sb = new StringBuffer(str.substring(0, left));
        //中间length-left-right
        sb.append(StringUtils.rightPad("", str.length() - left - right, padChar));
        //尾部 right位
        sb.append(str.substring(str.length() - right));
        return sb.toString();
    }

    /**
     * 【中文姓名】只显示第一个汉字，其他隐藏为2个星号，比如：李**
     *
     * @param fullName
     * @return
     */
    public static String desensitizedName(String fullName){
        try {
            fullName = fullName.replaceAll(REG_EPX, "*");
            if (StringUtils.isNotEmpty(fullName)) {
                String name = StringUtils.left(fullName, 1);
                return StringUtils.rightPad(name, StringUtils.length(fullName), "*");
            }
        } catch (Exception e) {
        }
        return fullName;
    }

    /**
     * 【地址】隔字脱敏
     *
     * @param address 地址
     */
    public static String desensitizedAddress(String address) {
        address = address.replaceAll(REG_EPX, "*");
        if (StringUtils.isBlank(address)) {
            return null;
        }

        String[] strArray = address.split("");
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < strArray.length; i++) {
            String a = isOdd(i) ? "*" : String.valueOf(strArray[i]);
            stringBuilder.append(a);
        }

        return stringBuilder.toString();
    }

    /**
     * 判断奇偶
     *
     * @param num 数字
     * @return true or false
     */
    private static boolean isOdd(int num) {
        return  (num & 1) == 1;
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
     * 【电子邮箱】 邮箱前缀仅显示第一个字母，前缀其他隐藏，用星号代替，@及后面的地址显示，比如：d**@126.com
     *
     * @param email 邮箱
     */
    public static String email(String email) {
        if (StringUtils.isBlank(email)) {
            return "";
        }
        int index = StringUtils.indexOf(email, "@");
        return index <= 4 ? email : StringUtils.rightPad(StringUtils.left(email, 4), index, "*").concat(StringUtils.mid(email, index, StringUtils.length(email)));
    }

    /**
     * 【电子邮箱】 邮箱前缀仅显示第一个字母，前缀其他隐藏，用星号代替，@及后面的地址显示，比如：d**@126.com
     *
     * @param email 邮箱
     */
    public static String emailEncode(String email) {
        if (StringUtils.isBlank(email)) {
            return "";
        }
        if(email.length()<= 3){
            return email;
        }
        return replaceBetween(email, 3, email.length(), null);
    }

    public static String desensitizeBankCardNew(String cardNum) {
        if (cardNum == null) {
            return "";
        }
        return replaceBetween(cardNum, 0, cardNum.length() - 4, null);
    }

    /**
     * 字符串号码脱敏
     *  7位以上只显示后四位   不足7位不做变更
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
     *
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
}

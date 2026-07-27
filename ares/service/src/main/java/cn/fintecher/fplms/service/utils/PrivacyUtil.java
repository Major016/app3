package cn.fintecher.fplms.service.utils;


import cn.fintecher.fplms.service.config.Configs;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 日志辅助类，用来处理敏感信息，进行脱敏
 * 加一行注释
 * @author tyg
 * @date 2018年5月5日下午4:01:22
 */
@Component
public class PrivacyUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(PrivacyUtil.class);
    public static final Pattern PHONE_PATTERN = Pattern.compile("(?<!\\d)(?:(?:1[3-9]\\d{9}))(?!\\d)");
    @Autowired
    private Configs configs;

    /**
     * 银行账户：显示前六后四，范例：622848******4568
     *
     * @param bankAcct
     * @return
     */
    public static String encryptBankAcct(String bankAcct) {
        if (bankAcct == null) {
            return "";
        }
        return replaceBetween(bankAcct, 0, bankAcct.length() - 4, null);
    }


    /**
     * 银行账户：显示前 begint 后 end，范例：622848******4568
     * @param bankAcct
     * @return
     */
    public static String encryptBankAcct4(String bankAcct, int begint, int end) {
        if (bankAcct == null) {
            return "";
        }
        return replaceBetween(bankAcct, begint, bankAcct.length() - end, null);
    }

    /**
     * 身份证号码：显示前六后四，范例：110601********2015
     *
     * @param idCard
     * @return
     */
    public static String encryptIdCard(String idCard) {
        if (idCard == null) {
            return "";
        }
        return replaceBetween(idCard, 4, idCard.length() - 4, null);
    }

    public static String encryptIdCard2(String idCard) {
        if (idCard == null) {
            return "";
        }
        return replaceBetween(idCard, 0, idCard.length() - 2, null);
    }

    /**
     * 身份证号码：显示前三后四，范例：110***********2015
     *
     * @param idCard idCard
     * @return String
     */
    public static String encryptIdCard3(String idCard) {
        if (idCard == null) {
            return "";
        }
        return replaceBetween(idCard, 3, idCard.length() - 4, null);
    }

    /**
     * 客户email：显示前二后四，范例：abxx@xxx.com
     *
     * @param email
     * @return
     */
    public static String encryptEmail(String email) {
        return encryptDataAll(email);
        //判断是否为邮箱地址
//        if (email == null || !Pattern.matches(PatternUtil.EMAIL_REG, email)) {
//            return "";
//        }

//        StringBuilder sb = new StringBuilder(email);
//        //邮箱账号名只显示前两位
//        int atPosition = sb.indexOf("@");
//        if (atPosition > 3) {
//            sb.replace(3, atPosition, StringUtils.repeat("*", atPosition - 3));
//        }
        //邮箱域名隐藏
//        int period_position = sb.lastIndexOf(".");
//        sb.replace(at_position + 1, period_position, StringUtils.repeat("x", period_position - at_position - 1));
//        return sb.toString();
    }



    /**
     * @param object     待处理对象
     * @param fieldNames 需要处理的属性
     * @return 将对象转换为字符串，并对敏感信息进行处理
     */
    public static String encryptSensitiveInfo(Object object, String[] fieldNames) {
//        return encryptSensitiveInfo(object, fieldNames, null);
        return null;
    }

    /**
     * @param object     待处理对象
     * @param fieldNames 需要处理的属性
     * @param excludes   不需要显示的属性
     * @return 将对象转换为字符串，并对敏感信息进行处理
     */
    public static String encryptSensitiveInfo(Object object, String[] fieldNames, String[] excludes) {
//        if (fieldNames == null) {
//            fieldNames = new String[0];
//        }
//        //合并数组
//        Set<String> set = new HashSet<String>(Arrays.asList(fieldNames));
//        if (excludes != null) {
//            for (int i = 0; i < excludes.length; i++) {
//                set.add(excludes[i]);
//            }
//        }
//        //将对象转换为字符串
//        String str = ReflectionToStringBuilder.toStringExclude(object, set.toArray(new String[0]));
//
//        //处理敏感信息
//        StringBuilder sb = new StringBuilder(str);
//        sb.deleteCharAt(sb.length() - 1);
//        for (int i = 0; i < fieldNames.length; i++) {
//            String fieldName = fieldNames[i];
//            try {
//                Field f = object.getClass().getDeclaredField(fieldName);
//                f.setAccessible(true);
//                String value = encryptSensitiveInfo(String.valueOf(f.get(object)));
//                if (i != 0 || sb.charAt(sb.length() - 1) != '[') {
//                    sb.append(",");
//                }
//                sb.append(fieldName).append("=").append(value);
//            } catch (Exception e) {
//            }
//        }
//        sb.append("]");
//        str = sb.toString();
//        return str;
        return null;
    }

    /**
     * 对敏感信息进行处理。使用正则表达式判断使用哪种规则
     *
     * @param sourceStr 需要处理的敏感信息
     * @return String
     * @author tyg
     * @date 2018年5月5日下午3:59:28
     */
    public static String encryptSensitiveInfo(String sourceStr) {
//        if (sourceStr == null) {
//            return "";
//        }
//        if (Pattern.matches(PatternUtil.PHONE_REG, sourceStr)) {
//            return encryptPhoneNo(sourceStr);
//        } else if (Pattern.matches(PatternUtil.EMAIL_REG, sourceStr)) {
//            return encryptEmail(sourceStr);
//        } else if (Pattern.matches(PatternUtil.BANK_CARD_NUMBER, sourceStr)) {
//            return encryptBankAcct(sourceStr);
//        } else if (Pattern.matches(PatternUtil.ID_CARD, sourceStr)) {
//            return encryptIdCard(sourceStr);
//        } else {
//            return sourceStr;
//        }
        return null;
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

    public static String desensitizedAdr(String str1) {
        if (StringUtils.isBlank(str1)) {
            return "";
        }
        int length = str1.length();
//        String str="";
//        for(int i=0; i<length; i++) {
//            if (i % 2 != 0) {
//                str=str+"*";
//            } else {
//                str=str+str1.charAt(i);
//            }
//        }

        StringBuilder sbStr = new StringBuilder();
        for (int i = 0; i < length; i++) {
            if (i % 2 != 0) {
                sbStr.append("*");
            } else {
                sbStr.append(str1.charAt(i));
            }
        }
        return sbStr.toString();
    }

    public static String address(String address, int sensitiveSize) {
        if (StringUtils.isBlank(address)) {
            return "";
        }
        int length = StringUtils.length(address);
        return StringUtils.rightPad(StringUtils.left(address, length - sensitiveSize), length, "*");
    }

//    public static void main(String[] args) {
//        // 622848*********5616
//        LOGGER.info(PrivacyUtil.encryptBankAcct("6228482462893085616"));
//        //132****6626
//        LOGGER.info(PrivacyUtil.encryptPhoneNo("13228116626"));
//        //622918*****2044
////        LOGGER.info(PrivacyUtil.encryptCreditCardNo("622918008692044"));
//        //510658********6847
//        LOGGER.info(PrivacyUtil.encryptIdCard("510658199107356847"));
//        //11xxxxxxxx@xx.com
//        LOGGER.info(PrivacyUtil.encryptEmail("1182786142@qq.com"));
//        //a*c*e*g
//        LOGGER.info(PrivacyUtil.desensitizedAdr("abcdefg"));
////        LOGGER.info(PrivacyUtil.encryptSensitiveInfo("13228116626"));
//
//    }

    /**
     * 只显示后4位，其他用*号替代 范例：*******9303
     *
     * @param mobile
     * @return
     */
    public static String encryptMobile(String mobile){
        if (mobile == null) {
            return "";
        }
        return replaceBetween(mobile, 0, mobile.length() - 2, null);
    }

    /**
     * 隔字脱敏 范例：1*9*6*5*3*3
     *
     * @param content
     * @return
     */
   public static String encryptEveryWord(String content){
       if(StringUtils.isEmpty(content)){
           return "";
       }
       char[] array = content.toCharArray();
       StringBuilder str= new StringBuilder();
       for (int i = 0; i < array.length; i++) {
           if(i%2==1){
               str.append("*");
               continue;
           }
           str.append(array[i]);
       }
       return str.toString();
   }

    /**
     * 加密密码
     *
     * @param sftpPassword sftpPassword
     * @return String
     */
    public static String encryptPassword(String sftpPassword) {
        // 空校验
        if (StringUtils.isBlank(sftpPassword)) {
            return "";
        }
        // 脱敏
        return replaceBetween(sftpPassword, 0, sftpPassword.length() - 2, null);
    }

    /**
     * phoneRecordSid最后一段加密
     *
     * @param phoneRecordSid
     * @return
     */
   public String encryptPhoneRecordSid(String phoneRecordSid){
       StringBuilder str = new StringBuilder();
       if(StringUtils.isEmpty(phoneRecordSid)){
           return "";
       }
       if (!phoneRecordSid.contains("-")) {
           return "";
       }
       if (phoneRecordSid.split("-").length < 3) {
           return "";
       }
       String[] phoneRecordSidSplit = phoneRecordSid.split("-");
       String aesEncode = AESUtils.AESEncode(phoneRecordSidSplit[2], configs.getRecordSidPassword());
       str.append(phoneRecordSidSplit[0]).append("-").append(phoneRecordSidSplit[1]).append("-").append(aesEncode);
       return str.toString();
   }

    /**
     * 加密手机号
     *
     * @param str str
     * @return String
     */
    public static String encryptMobileWhenMatch(String str) {
        if(StringUtils.isBlank(str)){
            return str;
        }
        Matcher matcher = PHONE_PATTERN.matcher(str);
        Set<String> phoneList = new HashSet<>();
        while (matcher.find()) {
            phoneList.add(matcher.group());
        }
        if (CollectionUtils.isEmpty(phoneList)) {
            return str;
        }
        for (String phone : phoneList) {
            str = str.replaceAll(phone, encryptMobile(phone));
        }
        return str;
    }

    /**
     * 数据全脱敏
     * @param data data
     * @return String
     */
    public static String encryptDataAll(String data){
        if(StringUtils.isEmpty(data)){
            return "";
        }
        StringBuilder i = new StringBuilder();
        for (int j = 0; j < 10; j++) {
            i.append("*");
        }
        return i.toString();
    }
}

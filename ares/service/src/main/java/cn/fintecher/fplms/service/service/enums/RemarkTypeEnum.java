package cn.fintecher.fplms.service.service.enums;

import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public enum RemarkTypeEnum {

    MANU_LOGIN_OUT("MANU_LOGIN_OUT", "手动登出"),
    CARD_DECODE("CARD_DECODE", "查询未脱敏银行卡信息"),
    AUTH_VIRES("AUTH_VIRES", "水平越权"),
    PHONE_DECODE("PHONE_DECODE", "电话明文查询"),
    LOGIN("LOGIN", "登录"),
    /**
     * 人脸登录
     */
    FACE_LOGIN("FACE_LOGIN", "人脸登录"),
    /**
     * 账号密码登录
     */
    PASSWORD_LOGIN("PASSWORD_LOGIN", "账号密码登录"),
    AUTO_LOGIN_OUT("AUTO_LOGIN_OUT", "自动退出"),
    ADRESS_DECODE("ADRESS_DECODE", "证件地址查看"),
    EMAIL_DECODE("EMAIL_DECODE", "邮箱地址查看"),
    VIEW_IMAGE("VIEW_IMAGE", "影像查看"),
    ID_CARD_VIEW("ID_CARD_VIEW", "证件号码明文查询"),
    ORDER_CONTRACT_MOBILE_VIEW("ORDER_CONTRACT_MOBILE_VIEW", "工单可联号码明文查询"),
    NOTARY_FILE_VIEW("NOTARY_FILE_VIEW", "赋强公证协议查看"),
    /**
     * 新增联系人附件查看
     */
    APPROVAL_FILE_VIEW_CONTACT_ADD("APPROVAL_FILE_VIEW_CONTACT_ADD", "新增联系人附件查看"),
    /**
     * 公司名称明文
     */
    COMPANY_NAME_DECODE("COMPANY_NAME_DECODE", "公司名称查看"),
    /**
     * 查看人脸比对照片
     */
    VIEW_FACE_RECOGNIZE_PHOTO("VIEW_FACE_RECOGNIZE_PHOTO", "查看人脸比对照片"),
    ;
    private String name;
    private String desc;

    RemarkTypeEnum(String name, String desc) {
        this.name = name;
        this.desc = desc;
    }

    public String getName() {
        return name;
    }

    public String getDesc() {
        return desc;
    }

    public static RemarkTypeEnum findByAction(String name) {
        for (RemarkTypeEnum e : RemarkTypeEnum.values()) {
            if (Objects.equals(e.getName(), name)) {
                return e;
            }
        }
        throw new CjjClientException(500, "不存在的稽核类型");

    }

    public static List<String> getAllDesc(){
        return Arrays.stream(RemarkTypeEnum.values()).map(RemarkTypeEnum::getDesc).collect(Collectors.toList());
    }

}

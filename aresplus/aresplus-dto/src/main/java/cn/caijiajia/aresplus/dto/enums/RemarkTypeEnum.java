package cn.caijiajia.aresplus.dto.enums;

import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * The enum Remark type enum.
 *
 * @author shijianpeng
 */
public enum RemarkTypeEnum {
    /**
     * Manu login out remark type enum.
     */
    MANU_LOGIN_OUT("MANU_LOGIN_OUT", "手动登出"),
    /**
     * Card decode remark type enum.
     */
    CARD_DECODE("CARD_DECODE", "查询未脱敏银行卡信息"),
    /**
     * Auth vires remark type enum.
     */
    AUTH_VIRES("AUTH_VIRES", "水平越权"),
    /**
     * Phone decode remark type enum.
     */
    PHONE_DECODE("PHONE_DECODE", "电话明文查询"),
    /**
     * Login remark type enum.
     */
    LOGIN("LOGIN", "登录"),
    /**
     * Auto login out remark type enum.
     */
    AUTO_LOGIN_OUT("AUTO_LOGIN_OUT", "自动退出"),
    /**
     * Adress decode remark type enum.
     */
    ADRESS_DECODE("ADRESS_DECODE", "证件地址查看"),
    /**
     * Email decode remark type enum.
     */
    EMAIL_DECODE("EMAIL_DECODE", "邮箱地址查看"),
    /**
     * View image remark type enum.
     */
    VIEW_IMAGE("VIEW_IMAGE", "影像查看"),
    /**
     * Id card view remark type enum.
     */
    ID_CARD_VIEW("ID_CARD_VIEW", "证件号码明文查询"),
    /**
     * Order contract mobile view remark type enum.
     */
    ORDER_CONTRACT_MOBILE_VIEW("ORDER_CONTRACT_MOBILE_VIEW", "工单可联号码明文查询"),
    /**
     * Notary file view remark type enum.
     */
    NOTARY_FILE_VIEW("NOTARY_FILE_VIEW", "赋强公证协议查看"),
    /**
     * 新增联系人附件查看
     */
    APPROVAL_FILE_VIEW_CONTACT_ADD("APPROVAL_FILE_VIEW_CONTACT_ADD", "新增联系人附件查看"),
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

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets desc.
     *
     * @return the desc
     */
    public String getDesc() {
        return desc;
    }

    /**
     * Find by action remark type enum.
     *
     * @param name the name
     * @return the remark type enum
     */
    public static RemarkTypeEnum findByAction(String name) {
        for (RemarkTypeEnum e : RemarkTypeEnum.values()) {
            if (Objects.equals(e.getName(), name)) {
                return e;
            }
        }
        throw new CjjClientException(500, "不存在的稽核类型");

    }

    /**
     * Get all desc list.
     *
     * @return the list
     */
    public static List<String> getAllDesc() {
        return Arrays.stream(RemarkTypeEnum.values()).map(RemarkTypeEnum::getDesc).collect(Collectors.toList());
    }

}

package cn.caijiajia.aresplus.dto.enums;

import lombok.Getter;

/**
 * 场景类型
 *
 * @author shijianpeng
 */
@Getter
public enum FileCategoryEnum {
    /**
     * 减免
     */
    REDUCTION("REDUCTION", "减免"),
    /**
     * 协商还款
     */
    NEGOTIATE_REPAYMENT("NEGOTIATE_REPAYMENT", "协商还款"),
    /**
     * 审批
     */
    APPROVAL("APPROVAL", "审批"),
    /**
     * 新增联系人
     */
    ADD_PERSONAL("ADD_PERSONAL", "新增联系人"),
    /**
     * 用户证件照
     */
    USER_ID_PHOTO("USER_ID_PHOTO", "用户证件照"),
    /**
     * 用户证件照缩略图
     */
    THUMBNAIL_USER_ID_PHOTO("THUMBNAIL_USER_ID_PHOTO", "用户证件照缩略图"),
    /**
     * 调解案件结案
     */
    MED_CLOSE("MED_CLOSE", "调解案件结案"),
    /**
     * 工单处理记录
     */
    WORK_ORDER_HANDLE_RECORD("WORK_ORDER_HANDLE_RECORD", "工单处理记录"),
    /**
     * 工单凭证
     */
    WORK_ORDER_CERTIFICATES("WORK_ORDER_CERTIFICATES", "工单凭证"),

    /**
     * 案件停催申请
     */
    APPLY_PAUSE_CASE("APPLY_PAUSE_CASE", "案件停催申请"),
    ;

    /**
     * The Code.
     */
    String code;
    /**
     * The Desc.
     */
    String desc;

    FileCategoryEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     * @param code code
     * @return FileCategoryEnum
     */
    public static FileCategoryEnum getByCode(String code) {
        for (FileCategoryEnum value : FileCategoryEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

}

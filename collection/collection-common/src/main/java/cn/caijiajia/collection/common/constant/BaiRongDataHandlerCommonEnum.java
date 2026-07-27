package cn.caijiajia.collection.common.constant;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Map;

/**
 * BaiRongDataHandlerCommonEnum
 *
 * @Description : 百融数据处理统一枚举
 * @Author : XianFu Zhao
 * @Date : 2021/6/24 11:21 上午
 * @Version : 1.0.0
 */
public enum BaiRongDataHandlerCommonEnum {

    /**
     * CASE_ADD
     */
    CASE_ADD("1", "caseAdd", "案件新增"),
    CASE_UPDATE("2", "caseUpdate", "案件更新"),
    CONTACTS_ADD("3", "contactsAdd", "联系人新增"),
    BANK_CARD_ADD("4", "bankCardAdd", "银行卡新增"),
    REAPY_ADD("5", "reapyAdd", "还款新增"),
    CASE_END("6", "caseEnd", "结案操作"),
    BLACK_OR_WHITE("7", "blackOrWhite", "特殊名单上传"),
    REMOVE_BLACK_OR_WHITE("8", "removeBlackOrWhite", "特殊名单移除"),
    CALL_DETAIL("9", "callDetail", "获取通话详情接口"),
    UPLOAD_RESULT("10", "uploadResult", "上传数据结果查询接口"),

    ;

    private static final Map<String, BaiRongDataHandlerCommonEnum> STRING_MAP = Maps.newHashMapWithExpectedSize(8);

    static {
        Arrays.stream(values()).forEach(item -> STRING_MAP.put(item.code, item));
    }

    private final String code;
    private final String method;
    private final String desc;

    BaiRongDataHandlerCommonEnum(String code, String method, String desc) {
        this.code = code;
        this.method = method;
        this.desc = desc;
    }

    public String getCode() {
        return this.code;
    }

    public String getMethod() {
        return this.method;
    }

    public String getDesc() {
        return this.desc;
    }

    public static BaiRongDataHandlerCommonEnum getEnumByCode(String code) {
        return STRING_MAP.getOrDefault(code, null);
    }

}

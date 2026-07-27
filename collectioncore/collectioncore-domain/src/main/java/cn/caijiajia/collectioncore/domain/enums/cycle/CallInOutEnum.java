package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author sukailiang
 * @date 2022/04/25
 * description: 呼入呼出枚举
 */
public enum CallInOutEnum {

    INNER_CALL_OUT(1, "内部呼叫"),
    CALL_IN(2, "呼入"),
    CALL_OUT(3, "呼出"),
    WORK_PHONE_CALL_IN(4, "工作手机呼入"),
    CUSTOMIZED_CALL_OUT(5, "定制化手机外呼"),
    TRANSFER_CALL_IN(6, "电话转接"),
    MANUAL_CALL_OUT(7, "手工拨号"),
    A_KEY_CALL_OUT(8, "一键外呼"),
    PREDICT_CALL_OUT(9, "预测外呼"),
    HISTORY_DIRTY_DATA(-9, "历史脏数据");

    private final Integer code;
    private final String value;

    CallInOutEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public static Boolean isCallOut(Integer code) {
        if (CALL_OUT.getCode().equals(code) || CUSTOMIZED_CALL_OUT.getCode().equals(code) ||
                MANUAL_CALL_OUT.getCode().equals(code) ||
                A_KEY_CALL_OUT.getCode().equals(code) || PREDICT_CALL_OUT.getCode().equals(code)) {
            return Boolean.TRUE;
        }
        if (WORK_PHONE_CALL_IN.getCode().equals(code) || CALL_IN.getCode().equals(code) || TRANSFER_CALL_IN.getCode().equals(code)) {
            return Boolean.FALSE;
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}

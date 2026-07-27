package cn.caijiajia.collectionengine.common.constant;

/**
 * CallErrorCodeEnum
 *
 * @author qiumingli
 */
public enum CallErrorCodeEnum {
    /**
     * 根据callId查询不到对应的数据
     */
    RING_RESULT_NOT_NUMBER("ringResult不是数字"),
    /**
     * 根据callId查询不到对应的数据
     */
    RING_RESULT_NOT_EXIST("plcCallRecord不存在或者不在规定时间区间内"),
    /**
     * plcCallRecord表中ring_result不为0
     */
    RING_RESULT_NOT_ZERO("plcCallRecord表中ring_result不为0"),
    /**
     * ringResult不存在codeTable中
     */
    NOT_EXIST_CODE_TABLE("ringResult不存在codeTable中"),
    /**
     * plcCallRecordExt表中original_ringing_result不为-1
     */
    ORIGINAL_RING_RESULT_ERROR("plcCallRecordExt表中original_ringing_result不为-1"),

    CALL_RECORD_EXT_NOT_EXIST("plcCallRecordExt表中没有callId对应的数据"),

    PLC_CALL_RECORD_EXT_UPDATE_FAIL("plcCallRecordExt表更新失败"),

    PLC_CALL_RECORD_UPDATE_FAIL("plcCallRecord表更新失败"),

    PARAM_ERROR("参数不能为空"),

    NOT_EXIST_ENUM_TEL_SERVICE("telService不存在话务供应商枚举中"),
    ;

    private final String desc;

    CallErrorCodeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

}

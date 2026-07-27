package cn.caijiajia.collectioncore.domain.exception.cycle;

/**
 * @author sukailiang.
 * @date 2022/03/31.
 */
public class CycleErrorResponseConstant {

    private CycleErrorResponseConstant() {
    }

    public static final Integer ADD_PUSH_RECORD_EXCEPTION_CODE = 10001;
    public static final String ADD_PUSH_RECORD_EXCEPTION_MSG = "添加推送质检记录失败";

    public static final Integer SOURCE_ERROR_EXCEPTION_CODE = 10002;
    public static final String SOURCE_ERROR_EXCEPTION_MSG = "经营计划source错误";

    public static final Integer TEXT_TYPE_ERROR_EXCEPTION_CODE = 10003;
    public static final String TEXT_TYPE_ERROR_EXCEPTION_MSG = "经营计划文本类型错误";

    public static final Integer ID_VALID_ERROR_EXCEPTION_CODE = 10004;
    public static final String ID_VALID_ERROR_EXCEPTION_MSG = "经营计划文本id错误";

    public static final Integer CALLID_VALID_ERROR_EXCEPTION_CODE = 10005;
    public static final String CALLID_VALID_ERROR_EXCEPTION_MSG = "经营计划callId错误";

    public static final Integer TEXTID_VALID_ERROR_EXCEPTION_CODE = 10006;
    public static final String TEXTID_VALID_ERROR_EXCEPTION_MSG = "经营计划textId错误";
}

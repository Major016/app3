package cn.caijiajia.collectioncore.domain.constants;

public class ErrorResponseConstants {

    private ErrorResponseConstants() {
    }

    public static final Integer PREDICT_CALL_STRATEGY_JOB_RUNNING_CODE=10000;
    public static final String PREDICT_CALL_STRATEGY_JOB_RUNNING_MSG="上一批次策略执行job还在执行中,不允许补跑";
    public static final Integer PREDICT_CALL_CONDITION_KEY_CODE=10001;
    public static final String PREDICT_CALL_CONDITION_KEY_MSG = "配置字段不合法";
    public static final Integer PREDICT_CALL_CONDITION_VAL_CODE=10002;
    public static final String PREDICT_CALL_CONDITION_VAL_MSG = "配置值不合法";
    public static final Integer PREDICT_CALL_CONDITION_OPERATOR_CODE=10003;
    public static final String PREDICT_CALL_CONDITION_OPERATOR_MSG = "配置条件不合法";
    public static final Integer PREDICT_CALL_STRATEGY_ERROR_CODE=10004;
    public static final String PREDICT_CALL_STRATEGY_ERROR_MSG = "策略名已存在";
    public static final Integer PREDICT_CALL_RULECODE_EMPTY_CODE=10005;
    public static final String PREDICT_CALL_RULECODE_EMPTY_MSG = "规则码不可为空";
    public static final Integer PREDICT_CALL_RULECODE_ERROR_CODE=10005;
    public static final String PREDICT_CALL_RULECODE_ERROR_MSG = "规则码不可重复";
    public static final Integer PREDICT_CALL_PHONECODE_ERROR_CODE=10006;
    public static final String PREDICT_CALL_PHONECODE_ERROR_MSG = "电话码不可重复";
    public static final Integer PREDICT_CALL_CHECK_CONDITION_CODE=10007;
    public static final String PREDICT_CALL_CHECK_CONDITION_MSG = "表达式不合法";
    public static final Integer PREDICT_CALL_CHECK_PUSH_TIME_ERROR_CODE=10008;
    public static final String PREDICT_CALL_CHECK_PUSH_TIME_ERROR_MSG = "推送时间不能小于前一个轮次";
    public static final Integer PREDICT_CALL_CHECK_DATA_ERROR_CODE=10009;
    public static final String PREDICT_CALL_CHECK_DATA_ERROR_MSG = "数据不存在";
    public static final Integer PREDICT_CALL_CHECK_TENANT_CODE_ERROR_CODE=10010;
    public static final String PREDICT_CALL_CHECK_TENANT_CODE_ERROR_MSG = "当前系统租户标识与策略租户标识不一致";
}

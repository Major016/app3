package cn.caijiajia.collectionchannel.dto.constant.deduct;

/**
 * 扣款响应吗
 *
 * @author shijianpeng
 */
public enum DeductResponseCode {
    /**
     * DEDUCT_NUMBER_LIMIT
     */
    DEDUCT_NUMBER_LIMIT(11001001, "已达客户当日扣款次数限制！"),
    DEDUCT_UNKNOWN_RESULT(11001002, "扣款已提交，但无法获得扣款提交结果，请至扣款查询列表查询！"),
    CASE_NUMBER_IS_NULL(11001003, "客户号必须填写！"),
    LOAN_IS_NULL(11001004, "订单号必须填写！"),
    LOAN_DEDUCT_AMOUNT_IS_NULL(11001005, "订单扣款金额必须填写！"),
    LOAN_IS_EMPTY(11001006, "该用户没有可以扣款的逾期订单！"),
    CARD_IS_EMPTY(11001007, "未获取到该用户的绑定银行卡！"),
    DEDUCT_NO_NOT_EXIST(11001008, "扣款流水不存在！"),
    DEDUCT_TRIAL_ERROR(11001009, "试算结果异常，请选择其他订单扣款！"),
    DEDUCT_ERROR(11001010, "扣款申请提交失败！"),
    LOAN_UN_SUPPORT_EMPTY(11001011, "此订单暂不支持扣款！"),
    ;

    /**
     * 业务错误码，贷后统一按照以下格式定义：应用码（2位）+功能码（3位）+业务错误码（3位）
     */
    private final Integer code;
    private final String msg;

    DeductResponseCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}

package cn.caijiajia.collectionchannel.application.service.aop;

/**
 * HttpClientApiKey
 *
 * @author shijianpeng
 */
public interface HttpClientApiKey {
    String QUERY_HEAVY_EXCEED_INFO = "queryHeavyExceedInfo";
    String GET_BLOCK_CODE = "getBlockCode";
    String GET_USER_APPLY_INFO = "getUserApplyInfo";
    String TNQ_BILL_V2 = "tnqBillV2";
    String GET_LOAN_LIST_PAGE = "getLoanListPage";
    /**
     * 扣款相关
     */
    String MANUAL_DEDUCT_ARES_NUM = "manualDeductAresNum";
    String MANUAL_DEDUCT_ARES_TRAIL = "manualDeductAresTrail";
    String MANUAL_DEDUCT_ARES_SUBMIT = "manualDeductAresSubmit";
    String MANUAL_DEDUCT_ARES_HISTORY = "manualDeductAresHistory";
    String REPAY_TRIAL = "repayTrial";
    String QUERY_LOAN_INFO = "queryLoanInfo";
    String QUERY_CARD_LIST = "queryCardList";
    String REPAY_WITHHOLD = "repayWithhold";
    String STATUS_QRY = "statusQry";
    /**
     * MYDC
     */
    String MYDC_QUERY_REPAY_RECORD = "mydcQueryRepayRecord";
    String MYDC_GUARANTEE_PLANS = "mydcGuaranteePlans";
    String MYDC_DEDUCT_SUBMIT = "mydcDeductSubmit";

    /**
     * 失联修复
     */
    String REPAIR_LOSSER = "lostContactRepair";
    String REPAIR_QUERY = "lostContactRepairQuery";
    String QUERY_VIRTUAL_NUMBER = "queryVirtualNumber";
}

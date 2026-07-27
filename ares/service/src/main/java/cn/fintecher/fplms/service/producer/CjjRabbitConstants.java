package cn.fintecher.fplms.service.producer;

public class CjjRabbitConstants {
    // 每条新生产消息的唯一键，在任何形式的重发下不会改变
    public static final String X_CJJ_CORRELATION_ID = "x-cjj-correlation-id";

    // 触发该消息的request_id，即r_i，用于调用链分析
    public static final String X_CJJ_REQUEST_ID = "x-cjj-request-id";

    // 每条消息最初的生产时间，在任何形式的重发下不会改变
    public static final String X_CJJ_PRODUCE_TIMESTAMP = "x-cjj-produce-timestamp";

    // 消息消费重试次数，从0开始
    public static final String X_CJJ_CONSUME_RETRY_TIMES = "x-cjj-consume-retry-times";

    public static final String EXCHANGE_AUDITCORE_AUDIT = "ares.exchange.sms";

    public static final String XUNHUAN_PUSH_AUDIO_EXCHANGE = "collectioncore.exchange.xunhuan.push.audio.result";

    public static final String RECORD_LIB_EXCHANGE = "knowledgebase.exchange.collect.record.info";
    /**
     * 停催交换机
     */
    public static final String CASE_STOP_EXCHANGE = "ares.exchange.caseStop";
    /**
     * 发起策略扣款
     */
    public static final String DEDUCT_STRATEGY_EXCHANGE = "ares.exchange.strategyDeduct";

    /**
     * 用户上传材料
     */
    public static final String ARES_EXCHANGE_SUPPLEMENT_SEND = "ares.exchange.supplement.send";
    /**
     * 调解案件查询消息通知
     */
    String MED_CASE_SEARCH_EXCHANGE = "themis.med.case.search.exchange";
}

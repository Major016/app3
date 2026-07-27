package cn.caijiajia.collectionengine.common.constant;

/**
 * job类型
 * @author xiongzixuan.
 * @date 2021/4/25.
 */
public enum JobTypeEnum {
    /**
     * 分案job
     */
    CASE_DECISION_JOB,
    /**
     * 出催信息迁移job
     */
    OUT_COLLECTION_JOB,

    /**
     * 预测外呼策略job
     */
    PREDICT_CALL_STRATEGY_JOB,

    /**
     * 发送律师函job
     */
    SEND_LAWYER_LETTER_JOB,

    /*
    *  联系人号码亲密度迁移
    */
    PHONE_RELATION_JOB,

    /**
     * 页面空跑子job
     */
    EMPTY_JOB_CHILD,
    /**
     * 页面空跑父job
     */
    EMPTY_JOB_PARENT,

    /**
     * 模型人案匹配job
     */
    MODEL_DECISION_RESULT_JOB,

    /**
     * 模型人案匹配job
     */
    RECOMMEND_INIT_JOB,

    /**
     * 模型人案匹配清理job
     */
    RECOMMEND_DAILY_CLEAR_JOB;
}

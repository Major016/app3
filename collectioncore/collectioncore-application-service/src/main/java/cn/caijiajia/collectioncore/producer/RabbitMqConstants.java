package cn.caijiajia.collectioncore.producer;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 21:34
 */
public class RabbitMqConstants {

    public static final String CALL_RECORD_RESULT_EXCHANGE = "collectioncore.exchange.callRecord.result";

    public static final String PREDICT_CALL_RESULT_EXCHANGE = "collectioncore.exchange.predict.call.push.result";

    public static final String MSG_RECORD_RESULT_EXCHANGE = "collectioncore.exchange.msgRecord.result";

    public static final String CALL_IN_RECORD_RESULT_EXCHANGE = "collectioncore.exchange.callRecord.callin";

    public static final String CALL_IN_RECORD_MSG_EXCHANGE = "knowledgebase.exchange.collect.record.info";

    //质检结果接入贷后工单
    public static final String QUALITY_WORK_ORDER_EXCHANGE = "collectioncore.exchange.quality.work.order";

    public static final String SHUTDOWN_RESTART_RESULT_EXCHANGE = "collectioncore.exchange.shutdownOrRestart.result";

    public static final String AI_CALLBACK_RESSULT = "collectioncore.exchange.ai.callback.result";

    /**
     * nlu延迟消息
     */
    public static final String AI_SMS_REPAY_NLU_DELAY = "collectioncore.ai_sms_repay_nlu_delay";
    /**
     * 电销ai外呼任务推送动作流量削峰交互机
     */
    public static final String AI_CALL_TASK_FLOW_PEAK_SHAVING = "ai_call_task_flow_peak_shaving";
    /**
     * ai外呼任务外呼结果回调超时延时监听器交互机
     */
    public static final String AI_CALL_BACK_TIMEOUT_LISTENING_DELAY = "ai_call_back_timeout_listening_delay";

    /**
     * asr完成通知交换机
     */
    public static final String ASR_COMPLETED_EXCHANGE = "collectioncore.exchange.asr.completed";
    /**
     * 质检一期违规项bpm审核结果完成通知交换机(贷后考试场景)
     */
    public static final String QUALITY_BPM_VIOLATION_RESULT = "collectioncore.quality_bpm_violation_result";

    /**
     * 电销工作手机话务回调
     */
    public static final String WORKPHONE_CALLBACK_DX = "collectioncore.exchange.workphone.callback.dx";

    /**
     * 电销工作手机来电
     */
    public static final String WORKPHONE_CALLIN_DX = "collectioncore.exchange.workphone.callin.dx";

    /**
     * 电销工作手机来信
     */
    public static final String WORKPHONE_SMS_DX = "collectioncore.exchange.workphone.sms.dx";

    /**
     * 电销工作手机录音生成
     */
    public static final String WORKPHONE_AUDIO_UPLOAD_DX = "collectioncore.exchange.workphone.audio.upload.dx";


    public static final String CALL_RECORD_CHANGE_RESULT_EXCHANGE = "collectioncore.exchange.callRecord.change.result";

    /**
     * AI陪练机器人任务明细状态变更
     */
    public static final String AIBOT_STATUS_CHANGE = "collectioncore.exchange.aibot.status.change";

    /**
     * AI陪练机器人任务明细达标情况变更
     */
    public static final String AIBOT_IS_STANDARDS_CHANGE = "collectioncore.exchange.aibot.isStandards.change";

    /**
     * AI陪练机器人任务暂停
     */
    public static final String AIBOT_TASK_PAUSE = "collectioncore.exchange.aibot.task.pause";

    /**
     * AI陪练机器人任务重启
     */
    public static final String AIBOT_TASK_RESTART = "collectioncore.exchange.aibot.task.restart";


    /**
     * 扣款结果消息
     */
    public static final String AI_ACTION_DEDUCTION_RESULT = "collectioncore.exchange.aiaction.deduction.result";

}

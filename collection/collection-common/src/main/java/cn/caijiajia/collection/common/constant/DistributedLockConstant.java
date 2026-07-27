package cn.caijiajia.collection.common.constant;

/**
 * DistributedLockConstant
 *
 * @author shijianpeng
 */
public class DistributedLockConstant {

    public static final String GET_PIPELINE_TASK_LOCK = "collection.getPipelineTask.";

    public static final String TANSFER_OUTSOURCE_CUS_LOCK = "collection.tansferOutSourceCus.";

    public static final String TANSFER_OUTSOURCE_BATCH_LOCK = "collection.tansferOutSourceBatch.";

    public static final String YDM_SAVE_TASK_LOCK = "collection.ydm.save.task.";

    public static final String YDM_UPDATE_TASK_LOCK = "collection.ydm.update.task.";

    public static final String YDM_SAVE_CASE_LOCK = "collection.ydm.save.case.";

    public static final String C2O_SAVE_TASK_LOCK = "collection.c2o.save.task.";

    public static final String REM_SAVE_TASK_LOCK = "collection.rem.save.task.";

    public static final String QUALITY_INSPECTION_LOCK = "collection.quality.inspection.save";
    /**
     * AI转人工案件量-获取锁key
     */
    public static final String AI_TO_MAN_CNT_LOCK = "collection.ai.to.man.cnt.lock";
    /**
     * 减免已用额度-获取锁key
     */
    public static final String REDUCTION_AMT_SUM_LOCK = "collection.reduction.amt.sum.lock";
    /**
     * 当日工作手机发送的短信计费锁
     */
    public static final String WORK_PHONE_SMS_TODAY_COUNT_LOCK = "collection:work_phone_sms_today_count:lock:";
    /**
     * 保存挂账记录
     */
    public static final String COLLECTION_CHARGE_UP_SAVE_LOCK = "collection:collection_charge_up_save:lock:";
}

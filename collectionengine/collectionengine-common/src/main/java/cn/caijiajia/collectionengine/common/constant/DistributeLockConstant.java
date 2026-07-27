package cn.caijiajia.collectionengine.common.constant;

/**
 * @author xiongzixuan.
 * @date 2021/5/4.
 */
public class DistributeLockConstant {
    private DistributeLockConstant(){}

    public static final String CASE_DECISION_LOCK="collectionengine:case:decision:lock:";

    public static final String CASE_DECISION_JOB_LOCK="collectionengine:case:decision:job:lock:";

    public static final String CASE_DECISION_EMPTY_JOB_LOCK="collectionengine:case:decision:empty:job:lock:";

    /**
     * 案件推荐锁
     */
    public static final String CASE_RECOMMEND_LOCK = "collectionengine:case:recommend:lock:";


    public static final String WORK_PHONE_SEND_MSG_LOCK="collectionengine:work:phone:send:msg:lock:";

    /**
     * 调解案件结果写入锁
     */
    public static final String MED_CASE_RESULT_WRITE_LOCK = "collectionengine:med:case:write:lock:";

    /**
     * 话务振铃结果更新锁
     */
    public static final String UPDATE_RINGING_RESULT_LOCK = "collectionengine:update:ringing:result:lock:";

    /**
     * 电子律师函发送Job锁
     */
    public static final String SEND_ELAWYER_LETTER_JOB_LOCK = "collectionengine:send:eLawyer:letter:job:lock:";
}

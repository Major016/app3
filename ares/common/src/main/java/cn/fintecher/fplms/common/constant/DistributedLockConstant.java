package cn.fintecher.fplms.common.constant;


/**
 * DistributedLockConstant
 * @author xiongzixuan
 */
public interface DistributedLockConstant {
    public static final String WORK_PHONE_CALL_RECORD_UPDATE_LOCK="ares:workPhone:callRecord:update:";
    public static final String AI_TRANSFER_LOCK="ares:aiTransfer:";
    public static final String CASE_RESULT_JOB_LOCK="ares:caseResultJob:";
    public static final String CASEDISTRIBUTE_MONTH_ALLOTS_LOCK="ares:caseDistribute:monthAllots:";
    public static final String WORK_PHONE_CALL_RECORD_SAVE_LOCK="ares:workPhone:callRecord:save:";
    /**
     * 审批Lock
     */
    String APPROVE_LOCK = "ares:approve:";

    /**
     * 更新一键多呼状态
     */
    String UPDATE_MULTI_CALL_STATUS_LOCK = "ares:multi_call_status:update";

    /**
     * 减免规则保存
     */
    String REDUCTION_RULE_SAVE_LOCK = "ares:reduction_rule:save";
    /**
     * 策略扣款Lock
     */
    String DEDUCT_STRATEGY_LOCK = "ares:deduct:strategy:";
    /**
     * 人工单个用户扣款Lock
     */
    String DEDUCT_SINGLE_MANUAL_LOCK = "ares:deduct:singleManual:";

    /**
     * 联系人资信查询
     */
    String  ARES_CREDIT_CONTACT= "ares:credit:contact:";
    /**
     * 用户信息保存
     */
    String USER_SAVE_LOCK = "ares:user:save";

    /**
     * 一键多呼发起key
     */
    String MULTICALL_FIND_PERSONAL_PHONE = "ares:multicall:findPersonalPhone:";


    /**
     * 一键多呼联系人信息缓存
     */
    String MULTICALL_PERSONAL_INFO = "ares:multicall:personalinfo:";

    /**
     * 还款消息
     */
    String REPAY_RESULT_LOCK = "ares:repay:result:";
    /**
     * sse锁
     */
    String  ARES_CREATE_SSE_LOCK= "ares:createsse:lock:";


    String ARES_LOGIN_SETNX = "ares:login:setnx:";

    /**
     * plc_call_record_ext加锁
     */
    String CALL_RECORD_EXT_LOCK = "ares:call:record:ext:";
    /**
     *plc_call_no_answer_record 加锁
     */
    public static final String NO_ANSWER_RECORD_CONNID_LOCK="ares:noanswer:record:connid";

    /**
     * case_stop加锁
     */
    String ARES_CASE_STOP_LOCK = "ares:case_stop:";

    /**
     * 一键多呼显示号码策略
     */
    String SHOW_NUMBER_STRATEGY_LOCK = "ares:multicall:showNumberStrategy:";

    /**
     * 发送质检lock
     */
    String ARES_SEND_QUALITY_LOCK = "ares:send:quality:callid:";



    /**
     * 用户排班导入
     */
    String USER_SCHEDULING_EXCEL_UPLOAD_LOCK = "ares:user_scheduling_excel_upload:";
}

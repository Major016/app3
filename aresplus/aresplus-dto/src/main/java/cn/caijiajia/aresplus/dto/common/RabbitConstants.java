package cn.caijiajia.aresplus.dto.common;

public class RabbitConstants {
    /**
     * 停催交换机
     */
    public static final String CASE_STOP_EXCHANGE = "ares.exchange.caseStop";

    /**
     * 审批交换机
     */
    public static final String APPROVAL_RESULT = "aresplus.exchange.approvalResult";


    /**
     * AI辅助执行
     */
    public static final String AI_ASSIST_EXECUTE_TASK_EXCHANGE = "aresplus.exchange.aiAssist.executeTask";

    public static final String AI_AIISIT_NOTICE_EXCHANGE = "aresplus.exchange.ares.notice";
    /**
     * 减免赋强公证
     */
    public static final String REDUCTION_NOTARY_EXCHANGE = "aresplus.exchange.reductionSignResult";

    public static final String ARES_SEND_MSG_NOTICE = "ares.exchange.send.msg.notice";
    /**
     * 工单处理结果
     */
    public static final String ARES_WORK_ORDER_HANDLE_RESULT = "ares.workOrder.handleResult";
    /**
     * 调解留案消息
     */
    public static final String MED_CASE_LEAVE_MSG = "aresplus.exchange.medCaseLeave";
}

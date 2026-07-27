package cn.caijiajia.aresjob.enums.personMgm;

import cn.caijiajia.aresjob.constant.PersonMgmTaskConstant;
import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/14
 */
public enum ItemTaskEnum {
    PERSON_INFO_ORG("PERSON_INFO_ORG","人员信息执行项-组织机构变更", "personInfoOrgTaskExecute"),

    PERSON_INFO_TYPE("PERSON_INFO_TYPE","人员信息执行项-人员类型变更", "personInfoTypeTaskExecute"),

    PERSON_INFO_ADMIN("PERSON_INFO_ADMIN","人员信息执行项-是否管理员变更", "personInfoAdminTaskExecute"),

    PERSON_INFO_ASSIST("PERSON_INFO_ASSIST","人员信息执行项-座席辅助类型变更", "personInfoAssistTaskExecute"),

    PERSON_INFO_MODEL("PERSON_INFO_MODEL","人员信息执行项-模块变更", "personInfoModelTaskExecute"),

    PERSON_INFO_ROLE("PERSON_INFO_ROLE","人员信息执行项-角色变更", "personInfoRoleTaskExecute"),

    PERSON_INFO_CASE_SWITCH("PERSON_INFO_CASE_SWITCH","人员信息执行项-分案开关变更", "personInfoCaseSwitchTaskExecute"),

    PERSON_INFO_CASE_COEFFICIENT("PERSON_INFO_CASE_COEFFICIENT","人员信息执行项-分案系数变更", "personInfoCaseCoefficientTaskExecute"),

    PERSON_INFO_CASE_ADJUST("PERSON_INFO_CASE_ADJUST" ,"人员信息执行项-案件调整", "personInfoCaseAdjustTaskExecute"),

    PERSON_INFO_RULE_ADJUST("PERSON_INFO_RULE_ADJUST","人员信息执行项-规则码资源调整", "personInfoRuleAdjustTaskExecute"),

    PERSON_INFO_AGENT_ADJUST("PERSON_INFO_AGENT_ADJUST","人员信息执行项-座席号调整", "personInfoAgentAdjustTaskExecute"),

    PERSON_INFO_SCHEDULE_ADJUST("PERSON_INFO_SCHEDULE_ADJUST","人员信息执行项-班表调整", "personInfoScheduleAdjustTaskExecute"),

    REPLACE_SCHEDULE_ADJUST("REPLACE_SCHEDULE_ADJUST","人员信息执行项-递补人-班表调整", "replaceScheduleAdjustTaskExecute"),

    PERSON_INFO_MOBILE_ADJUST("PERSON_INFO_MOBILE_ADJUST","人员信息执行项-手机账号移除", "personInfoMobileTaskExecute"),

    REPLACE_ORG_SWITCH("REPLACE_ORG_SWITCH","递补人规则-组织机构继承", "replaceOrgSwitchTaskExecute"),

    REPLACE_ADMIN_SWITCH("REPLACE_ADMIN_SWITCH","递补人规则-管理员继承", "replaceAdminSwitchTaskExecute"),

    REPLACE_MODLE_SWITCH("REPLACE_MODLE_SWITCH","递补人规则-模块继承", "replaceModelSwitchTaskExecute"),

    REPLACE_PERSON_TYPE_SWITCH("REPLACE_PERSON_TYPE_SWITCH","递补人规则-人员类型继承", "replacePersonTypeSwitchTaskExecute"),

    REPLACE_CASE_SWITCH("REPLACE_CASE_SWITCH","递补人规则-分案开关继承", "replaceCaseSwitchExecute"),

    REPLACE_CASE_PROPORTION("REPLACE_CASE_PROPORTION","递补人规则-分案系数继承", "replaceCaseProportionTaskExecute"),

    REPLACE_ROLE("REPLACE_ROLE","递补人规则-角色继承", "replaceRoleTaskExecute"),

    REPLACE_RULE_CODE("REPLACE_RULE_CODE","递补人规则-规则码继承", "replaceRuleCodeTaskExecute"),

    REPLACE_CASE("REPLACE_CASE","递补人规则-案件继承", "replaceCaseTaskExecute"),

    REPLACE_MONTH_ALLOCATED_AMOUNT("REPLACE_MONTH_ALLOCATED_AMOUNT","递补人规则-月度累计金额覆盖", "replaceMonthAllocatedAmountTaskExecute"),

    SCHEDULE_SINGLE_SHIFT("SCHEDULE_SINGLE_SHIFT", "单人换班", "scheduleSingleShiftTaskExecute"),

    SCHEDULE_MULTIPLE_SHIFT("SCHEDULE_MULTIPLE_SHIFT","多人换班", "scheduleMultipleShiftTaskExecute"),

    SCHEDULE_OVERTIME_APPLICATION("SCHEDULE_OVERTIME_APPLICATION", "加班申请", "scheduleOvertimeApplicationTaskExecute"),

    SCHEDULE_LEAVE_APPLICATION("SCHEDULE_LEAVE_APPLICATION","请假申请", "scheduleLeaveApplicationTaskExecute"),

    SCHEDULE_OVERTIME_CANCEL("SCHEDULE_OVERTIME_CANCEL", "加班取消", "scheduleOvertimeCancelTaskExecute"),

    SCHEDULE_LEAVE_CANCEL("SCHEDULE_LEAVE_CANCEL", "请假取消", "scheduleLeaveCancelTaskExecute"),

    SCHEDULE_SINGLE_SHIFT_BATCH("SCHEDULE_SINGLE_SHIFT_BATCH", "批量单人换班", "scheduleSingleShiftBatchTaskExecute"),

    SCHEDULE_MULTIPLE_SHIFT_BATCH("SCHEDULE_MULTIPLE_SHIFT_BATCH","批量多人换班", "scheduleMultipleShiftBatchTaskExecute"),

    SCHEDULE_OVERTIME_APPLICATION_BATCH("SCHEDULE_OVERTIME_APPLICATION_BATCH", "批量加班申请", "scheduleOvertimeApplicationBatchTaskExecute"),

    SCHEDULE_LEAVE_APPLICATION_BATCH("SCHEDULE_LEAVE_APPLICATION_BATCH","批量请假申请", "scheduleLeaveApplicationBatchTaskExecute"),

    SCHEDULE_OVERTIME_CANCEL_BATCH("SCHEDULE_OVERTIME_CANCEL_BATCH", "批量加班取消", "scheduleOvertimeCancelBatchTaskExecute"),

    SCHEDULE_LEAVE_CANCEL_BATCH("SCHEDULE_LEAVE_CANCEL_BATCH", "批量请假取消", "scheduleLeaveCancelBatchTaskExecute")

    ;

    private  String code;

    private  String name;

    public String getTaskExecuteBean() {
        return taskExecuteBean;
    }

    private String taskExecuteBean;

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    ItemTaskEnum(String code, String name, String taskExecuteBean) {
        this.code = code;
        this.name = name;
        this.taskExecuteBean = taskExecuteBean;
    }

    public static String findTaskExecuteBeanByCode(String code){
        for (ItemTaskEnum itemCodeEnum : ItemTaskEnum.values()) {
            if(itemCodeEnum.getCode().equals(code)){
                return itemCodeEnum.getTaskExecuteBean();
            }
        }
        throw new CjjClientException(PersonMgmTaskConstant.PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_CODE,PersonMgmTaskConstant.PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_MSG);
    }
}

package cn.caijiajia.aresjob.enums.personMgm;

import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/5
 */
public enum ItemCodeEnum {
    PERSON_INFO_ORG("PERSON_INFO_ORG","人员信息执行项-组织机构","PersonBasicConfigValue","personBasicConfigValue"),

    PERSON_INFO_TYPE("PERSON_INFO_TYPE","人员信息执行项-人员类型","PersonBasicConfigValue","personBasicConfigValue"),

    PERSON_INFO_ADMIN("PERSON_INFO_ADMIN","人员信息执行项-是否管理员","PersonBasicConfigValue","personBasicConfigValue"),

    PERSON_INFO_ASSIST("PERSON_INFO_ASSIST","人员信息执行项-座席辅助类型","PersonBasicConfigValue","personBasicConfigValue"),

    PERSON_INFO_MODEL("PERSON_INFO_MODEL","人员信息执行项-模块","PersonBasicConfigValue","personBasicConfigValue"),

    PERSON_INFO_ROLE("PERSON_INFO_ROLE","人员信息执行项-角色","PersonRoleAdjustConfigValue","personRoleAdjustConfigValue"),

    PERSON_INFO_CASE_SWITCH("PERSON_INFO_CASE_SWITCH","人员信息执行项-分案开关","PersonBasicConfigValue","personBasicConfigValue"),

    PERSON_INFO_CASE_COEFFICIENT("PERSON_INFO_CASE_COEFFICIENT","人员信息执行项-分案系数","PersonBasicConfigValue","personBasicConfigValue"),

    PERSON_INFO_CASE_ADJUST("PERSON_INFO_CASE_ADJUST" ,"人员信息执行项-案件调整","PersonCaseAdjustConfigValue","personCaseAdjustConfigValue"),

    PERSON_INFO_RULE_ADJUST("PERSON_INFO_RULE_ADJUST","人员信息执行项-规则码资源调整","PersonRuleCodeAdjustConfigValue","personRuleCodeAdjustConfigValue"),

    PERSON_INFO_AGENT_ADJUST("PERSON_INFO_AGENT_ADJUST","人员信息执行项-座席号调整","PersonBasicConfigValue","personBasicConfigValue"),

    PERSON_INFO_SCHEDULE_ADJUST("PERSON_INFO_SCHEDULE_ADJUST","人员信息执行项-班表调整","PersonScheduleAdjustConfigValue","personScheduleAdjustConfigValue"),

    REPLACE_SCHEDULE_ADJUST("REPLACE_SCHEDULE_ADJUST","人员信息执行项-递补人-班表调整","ReplaceScheduleAdjustConfigValue","replaceScheduleAdjustConfigValue"),

    PERSON_INFO_MOBILE_ADJUST("PERSON_INFO_MOBILE_ADJUST","人员信息执行项-手机账号移除","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_ORG_SWITCH("REPLACE_ORG_SWITCH","递补人规则-组织机构继承","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_ADMIN_SWITCH("REPLACE_ADMIN_SWITCH","递补人规则-管理员继承","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_MODLE_SWITCH("REPLACE_MODLE_SWITCH","递补人规则-模块继承","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_PERSON_TYPE_SWITCH("REPLACE_PERSON_TYPE_SWITCH","递补人规则-人员类型继承","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_CASE_SWITCH("REPLACE_CASE_SWITCH","递补人规则-分案开关继承","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_CASE_PROPORTION("REPLACE_CASE_PROPORTION","递补人规则-分案系数继承","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_ROLE("REPLACE_ROLE","递补人规则-角色继承","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_RULE_CODE("REPLACE_RULE_CODE","递补人规则-规则码继承","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_CASE("REPLACE_CASE","递补人规则-案件继承","PersonBasicConfigValue","personBasicConfigValue"),

    REPLACE_MONTH_ALLOCATED_AMOUNT("REPLACE_MONTH_ALLOCATED_AMOUNT","递补人规则-月度累计金额覆盖","PersonBasicConfigValue","personBasicConfigValue"),

    SCHEDULE_SINGLE_SHIFT("SCHEDULE_SINGLE_SHIFT", "单人换班", "ScheduleSingleShiftConfigValue","scheduleSingleShiftConfigValue"),

    SCHEDULE_MULTIPLE_SHIFT("SCHEDULE_MULTIPLE_SHIFT","多人换班", "ScheduleMultipleShiftConfigValue","scheduleMultipleShiftConfigValue"),

    SCHEDULE_OVERTIME_APPLICATION("SCHEDULE_OVERTIME_APPLICATION", "加班申请", "ScheduleOvertimeApplicationConfigValue","scheduleOvertimeApplicationConfigValue"),

    SCHEDULE_LEAVE_APPLICATION("SCHEDULE_LEAVE_APPLICATION","请假申请", "ScheduleLeaveApplicationConfigValue","scheduleLeaveApplicationConfigValue"),

    SCHEDULE_OVERTIME_CANCEL("SCHEDULE_OVERTIME_CANCEL", "加班取消", "ScheduleOvertimeCancelConfigValue","scheduleOvertimeCancelConfigValue"),

    SCHEDULE_LEAVE_CANCEL("SCHEDULE_LEAVE_CANCEL", "请假取消", "ScheduleLeaveCancelConfigValue","scheduleLeaveCancelConfigValue"),

    SCHEDULE_SINGLE_SHIFT_BATCH("SCHEDULE_SINGLE_SHIFT_BATCH", "批量单人换班", "ScheduleBatchConfigValue","scheduleBatchConfigValue"),

    SCHEDULE_MULTIPLE_SHIFT_BATCH("SCHEDULE_MULTIPLE_SHIFT_BATCH","批量多人换班", "ScheduleBatchConfigValue","scheduleBatchConfigValue"),

    SCHEDULE_OVERTIME_APPLICATION_BATCH("SCHEDULE_OVERTIME_APPLICATION_BATCH", "批量加班申请", "ScheduleBatchConfigValue","scheduleBatchConfigValue"),

    SCHEDULE_LEAVE_APPLICATION_BATCH("SCHEDULE_LEAVE_APPLICATION_BATCH","批量请假申请", "ScheduleBatchConfigValue","scheduleBatchConfigValue"),

    SCHEDULE_OVERTIME_CANCEL_BATCH("SCHEDULE_OVERTIME_CANCEL_BATCH", "批量加班取消", "ScheduleBatchConfigValue","scheduleBatchConfigValue"),

    SCHEDULE_LEAVE_CANCEL_BATCH("SCHEDULE_LEAVE_CANCEL_BATCH", "批量请假取消", "ScheduleBatchConfigValue","scheduleBatchConfigValue")

    ;

    private  String code;

    private  String name;

    private  String configValueClass;

    public String getConfigValueBean() {
        return configValueBean;
    }

    private String configValueBean;

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getConfigValueClass() {
        return configValueClass;
    }

    ItemCodeEnum(String code, String name, String configValueClass, String configValueBean) {
        this.code = code;
        this.name = name;
        this.configValueClass = configValueClass;
        this.configValueBean = configValueBean;
    }

    public static String findConfigValueClassByCode(String code){
        for (ItemCodeEnum itemCodeEnum : ItemCodeEnum.values()) {
            if(itemCodeEnum.getCode().equals(code)){
                return itemCodeEnum.getConfigValueClass();
            }
        }
        throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_MSG);
    }

    public static String findConfigValueBeanByCode(String code){
        for (ItemCodeEnum itemCodeEnum : ItemCodeEnum.values()) {
            if(itemCodeEnum.getCode().equals(code)){
                return itemCodeEnum.getConfigValueBean();
            }
        }
        throw new CjjClientException(ErrorResponseConstant.PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_CODE,ErrorResponseConstant.PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_MSG);
    }

}

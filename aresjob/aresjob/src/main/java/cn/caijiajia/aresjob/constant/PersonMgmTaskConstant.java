package cn.caijiajia.aresjob.constant;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/12
 */
public class PersonMgmTaskConstant {
    public static final String PERSON_MGM_TASK_EXE_EFFECTIVE_AFTER_BPM_APPROVAL_ERROR_MAG="审批通过时间晚于生效时间";
    public static final String PERSON_MGM_TASK_EXE_BPM_APPROVAL_REFUSE_ERROR_MAG = "审批拒绝";
    public static final String PERSON_MGM_TASK_ITEM_EXE_UNKNOWN_ERROR_MAG = "未知错误";
    public static final String PERSON_MGM_TASK_ITEM_EXE_EMPTY_ERROR_MAG = "无执行项";
    public static final String PERSON_MGM_TASK_PERSON_TYPE_FAIL_ERROR_MAG = "人员信息变更执行失败";
    public static final String PERSON_MGM_TASK_REPLACE_TYPE_FAIL_ERROR_MAG = "替补规则执行失败";
    public static final String PERSON_MGM_TASK_SCHEDULE_TYPE_FAIL_ERROR_MAG = "班表调整执行失败";
    public static Integer PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_CODE = 15000117;
    public static String PERSON_MGM_TASK_ITEM_NOT_EXIST_ERROR_MSG = "规则项code不存在";
    public static final String PERSON_MGM_TASK_USER_DIMISSION_ERROR_MSG="被调整人员目前处于离职状态";
    public static final String PERSON_MGM_TASK_USER_NOT_EXIST_ERROR_MSG="被调整人员在系统中不存在";
}

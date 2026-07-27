package cn.caijiajia.aresplus.dto.common;

public interface ExcelErrorMsg {
    String EMPTY_ERROR = "字段必填！";
    String FORMAT_ERROR = "字段中，含有不合法内容！";
    String HISTORY_DATE_ERROR = "不可填写历史日期！";

    String USER_COUNT_LIMIT_ERROR = "上传文件中，主办人员数量超限，最多50名人员！";
    String USER_ON_JOB_ERROR = "提交的主办人员中存在离职人员！";
    String USER_NAME_NOT_EXIST_ERROR = "主办人员字段内容输入不合法，请使用系统中的用户名！";
    String USER_DATA_AUTH_ERROR = "发起人不可对非本机构或非其下子机构的主办人员发起调整！";

    String SCHEDULE_STATUS_LENGTH_ERROR="【排班状态】字段中，含有不合法请假内容，内容不得超过10个汉字！";
    String SCHEDULE_STATUS_CONTENT_ERROR="【排班状态】字段中，含有不合法请假内容，内容不得填写’加班‘！";
    String SCHEDULE_DATE_COMPARE_ERROR1 = "【日期2】必须大于【日期1】";
    String SCHEDULE_DATE_COMPARE_ERROR2 = "开始时间必须大于结束时间，请检查【上下半天1】和【上下半天2】！";
    String SCHEDULE_NOT_EXISTS_ERROR = "提交日期中存在主办人员无班表情况！";
    String SCHEDULE_USER_DATE_REPEAT_ERROR = "申请日期重复";

    String SINGLE_DATE_EQ_ERROR = "【日期1】与【日期2】不可相同！";
    String LEAVE_DAYS_ERROR = "申请的请假天数，不能超过申请天数限制范围！";
    String LEAVE_APPLY_ORIGIN_SCHEDULE_ERROR = "申请的日期中，原班表含有加班或全天休假的情况，不允许申请请假！";
    String LEAVE_CANCEL_ORIGIN_SCHEDULE_ERROR = "申请的日期中，原班表未含有休假的情况，不允许申请取消请假！";
    String OVERTIME_DAYS_ERROR = "申请的加班天数，不能超过申请天数限制范围！";
    String OVERTIME_ORIGIN_SCHEDULE_ERROR  = "申请的日期中，原班表含有全天排班、加班或休假的情况，不允许申请加班！";
    String OVERTIME_CANCEL_ORIGIN_SCHEDULE_ERROR = "申请的日期中，原班表未含有加班的情况，不允许申请取消加班！";


}

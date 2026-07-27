package cn.caijiajia.collectionengine.enums;

/*
* 请遵循异常码规范 格式定义：应用码（2位）+功能码（3位）+业务错误码（3位）
* http://wiki.caijj.net/pages/viewpage.action?pageId=225900622
* */
public enum ErrorResponseEnum {
    DATA_NOT_EXIST(5001,"数据不存在"),
    QUEUE_NAME_EXISTED(13002001,"队列名称已存在"),
    SCHEDULE_DOWNLOAD_ERROR(13002002,"自动排班文件下载异常"),
    SCHEDULE_DATE_IS_EMPTY_ERROR(13002003,"底表数据尚未产出，请确认后再试！"),
    SCHEDULE_QYEYE_IS_EMPTY_ERROR(13002004,"队列数据不存在！"),
    SCHEDULE_TEMPLATE_DOWNLOAD_ERROR(13002005,"模板导出异常！"),

    SCHEDULE_STAFF_IMPORT_QUEUE_IS_EMPTY(13002006,"队列名称为空！"),
    SCHEDULE_STAFF_IMPORT_REAL_NAME_IS_EMPTY(13002007,"姓名为空！"),
    SCHEDULE_STAFF_IMPORT_FROM_GROUP_IS_EMPTY(13002008,"所属行政组为空！"),
    SCHEDULE_STAFF_IMPORT_USER_NAME_IS_EMPTY(13002009,"用户名为空！"),
    SCHEDULE_STAFF_IMPORT_QUEUE_DISTRIBUTETYPE_IS_EMPTY(13002010,"出勤分案情况为空！"),
    SCHEDULE_STAFF_IMPORT_USER_NAME_IS_REPEAT(13002010,"用户名重复！"),
    SCHEDULE_STAFF_IMPORT_QUEUE_IS_NOT_EXISTS(13002011,"队列名称不存在！"),
    SCHEDULE_STAFF_IMPORT_QUEUE_DISTRIBUTETYPE_IS_NOT_LEGITIMATE(13002012,"出勤分案情况与系统配置不一致！"),

    SCHEDULE_STAFF_IMPORT_QUEUE_DISTRIBUTETYPE_IS_NOT_EXISTS(13002012,"出勤分案情况填写不合法！"),

    SCHEDULE_YEAR_ERROR(13002013,"排班年份不合法"),
    SCHEDULE_MONTH_ERROR(13002014,"排班月份不合法"),
    OVD_DAY_ERROR(13002015,"天数范围不合法"),
    COL_TYP_ERROR(13002016,"催收类型不合法"),
    OVD_STT_ERROR(13002016,"逾期阶段不合法"),
    SCHEDULE_QUEUE_ERROR(13002017,"排班队列不合法"),
    CONFIG_TYPE_ERROR(13002018,"配置类型不合法"),

    SCHEDULE_STAFF_FILE_IMPORT_ERROR(13002019,"文件解析异常"),
    QUEUE_DISTRIBUTE_TYPE_ERROR(13002019,"同一队列需匹配相同的出勤分案情况，请确认后重新上传"),
    SCHEDULE_NAME_ERROR(13002020,"【%d】行与【%d】行排班任务名称一致，请调整后重新上传！"),
    READ_SCHEDULE_FILE_ERROR(13002021,"读取文件异常！"),

    TEMPLATE_FILE_ERROR(13002022,"文件字段校验不正确，请使用正确的模板文件！"),

    MED_CASE_RESULT_DATA_ERROR(13002023, "调解案件Uid或客户号不存在！"),

    FILE_IS_EMPTY(10012,"上传文件为空"),
    FILE_CONTENT_ERROR(10012,"上传文件内容有误,请确保各列内容均不为空!"),
    FILE_UPLOAD_ERROR(10013,"上传文件为空"),
    QUEUE_NOT_EXIST(10014,"队列不存在，请先添加队列！"),
    STAFF_NAME_REPEAT(10015,"用户名重复"),
    NO_EMPTY_CUSTOMER(10016,"空跑客户不存在"),
    NO_EMPTY_TASK(10017,"未查询到空跑任务"),
    TASK_IN_RUNNING(10018,"存在空跑中的任务，不允许添加新任务！"),

    SCHEDULE_CODE_ERROR(13002024,"scheduleCode对应的数据不存在"),

    SCHEDULE_AUTO_ERROR(13002025,"scheduleCode对应的自动排班失败"),

    QUEUE_MODE_ERROR(13002026,"队列模式必须相同"),
    ;
    private Integer code;
    private String message;

    ErrorResponseEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}

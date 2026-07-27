package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * PerformFieldKey
 *
 * @author shijianpeng
 */
@Getter
public enum PerformFieldKey {
    /**
     * PerformFieldKey
     */
    ATTENDANCE_DATE("attendanceDate", "出勤日期"),
    REAL_NAME("realName", "姓名"),
    USER_NAME("userName", "账号"),
    EMPLOYEE_NUMBER("employeeNumber", "工号"),
    JOB_MARKET("jobMarket", "职场"),
    DIRECTOR_DEPT_NAME("directorDeptName", "主任所在机构名称"),
    DIRECTOR("director", "主任"),
    SUPERVISOR("supervisor", "主管"),
    HEAD_OF_THE_CITY("headOfTheCity", "城市负责人"),
    QUEUE_NAME("queueName", "队列"),
    JOB_LABEL("jobLabel", "作业标签"),
    SPECIAL_TAG("specialTag", "绩效标识"),
    USER_TYPE("userType", "人员类型"),
    ;

    private final String code;
    private final String desc;

    PerformFieldKey(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}

package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * @author qiumingli
 */

@Getter
public enum ReportIndexCode {

    PLAN_VIRTUAL_INDEX("planVirtualIndex", (long) Integer.MAX_VALUE, "最终绩效"),
    CITY("jobMarket", -5L, "工作地点"),
    EMPLOYEE_NUMBER("employeeNumber", -4L, "工号"),
    USER_NAME("userName", -3L, "员工"),
    SUPERVISOR("supervisor", -2L, "汇报上级"),
    USER_TYPE("queueName", -1L, "人员类型"),
    ;

    private final String code;
    private final Long sort;
    private final String desc;

    ReportIndexCode(String code, Long sort, String desc) {
        this.code = code;
        this.sort = sort;
        this.desc = desc;
    }

}

package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * 指标Code
 *
 * @author shijianpeng
 */
@Getter
public enum MeasureIndexCode {
    /**
     * 方案虚拟指标(实际不存在)
     */
    PLAN_VIRTUAL_INDEX("planVirtualIndex", Integer.MAX_VALUE - 1, "方案结果"),
    /**
     * 详单虚拟指标(实际不存在)
     */
    REPORT_VIRTUAL_INDEX("reportVirtual", Integer.MAX_VALUE, "最终绩效"),
    PERFORM_BEHAVIOR("performBehavior", 0, "绩效奖惩"),
    PERFORM_CITY_BASE("performCityBase", 0, "绩效Base"),
    PERFORM_QUEUE_TARGET("performQueueTarget", 0, "队列目标"),
    MEASURE_DATE("measureDate", -9, "绩效日期"),
    REAL_NAME("realName", -8, "姓名"),
    EMPLOYEE_NUMBER("employeeNumber", -7, "工号"),
    USER_NAME("userName", -6, "用户账号"),
    JOB_MARKET("jobMarket", -5, "职场"),
    DIRECTOR("director", -4, "主任"),
    SUPERVISOR("supervisor", -3, "主管"),
    QUEUE_NAME("queueName", -2, "队列名称"),
    JOB_LABEL("jobLabel", -1, "作业标签"),
    ;

    private final String code;
    private final Integer sort;
    private final String desc;

    MeasureIndexCode(String code, Integer sort, String desc) {
        this.code = code;
        this.sort = sort;
        this.desc = desc;
    }

}

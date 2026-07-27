package cn.caijiajia.collectionmeasure.domain.enums;

import lombok.Getter;

/**
 * 分组
 *
 * @author shijianpeng
 */
@Getter
public enum Grouping {
    EMPLOYEE_NUMBER("employeeNumber", "工号"),
    JOB_MARKET("jobMarket", "职场"),
    QUEUE_NAME("queueName", "队列"),
    MODULE("module", "模块"),
    USER_STATUS("userStatus", "人员状态"),
    USER_TYPE("userType", "人员类型"),
    SPECIAL_TAG("specialTag", "绩效标识"),
    DIRECTOR("director", "主任"),
    SUPERVISOR("supervisor", "主管"),
    HEAD_OF_THE_CITY("headOfTheCity", "城市负责人"),
    JOB_LABEL("jobLabel", "作业标签"),
    ;

    private final String code;
    private final String desc;

    Grouping(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据Code获取枚举
     *
     * @param code code
     * @return Grouping
     */
    public static Grouping getByCode(String code) {
        for (Grouping grouping : Grouping.values()) {
            if (grouping.getCode().equalsIgnoreCase(code)) {
                return grouping;
            }
        }
        return null;
    }

}

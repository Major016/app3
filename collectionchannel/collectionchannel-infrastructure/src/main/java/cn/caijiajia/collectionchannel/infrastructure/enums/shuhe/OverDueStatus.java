package cn.caijiajia.collectionchannel.infrastructure.enums.shuhe;

/**
 * 逾期阶段
 *
 * @author shijianpeng
 */
public enum OverDueStatus {
    /**
     * M0
     */
    M0("0", null, 0),
    /**
     * M1
     */
    M1("1", 1, 30),
    /**
     * M2
     */
    M2("2", 31, 60),
    /**
     * M3
     */
    M3("3", 61, 90),
    /**
     * M4
     */
    M4("4", 91, 120),
    /**
     * M5
     */
    M5("5", 121, 150),
    /**
     * M6
     */
    M6("6", 151, 180),
    /**
     * M7
     */
    M7("7", 181, null),
    ;

    private final String code;
    private final Integer start;
    private final Integer end;


    OverDueStatus(String code, Integer start, Integer end) {
        this.code = code;
        this.start = start;
        this.end = end;
    }

    /**
     * Gets code.
     *
     * @return the code
     */
    public String getCode() {
        return code;
    }

    /**
     * Gets start.
     *
     * @return the start
     */
    public Integer getStart() {
        return start;
    }

    /**
     * Gets end.
     *
     * @return the end
     */
    public Integer getEnd() {
        return end;
    }

    /**
     * Gets overdue status.
     *
     * @param overDueDays the over due days
     * @return the overdue status
     */
    public static String getOverdueStatus(int overDueDays) {
        if (overDueDays <= OverDueStatus.M0.getEnd()) {
            return OverDueStatus.M0.getCode();
        }
        if (overDueDays <= OverDueStatus.M1.getEnd()) {
            return OverDueStatus.M1.getCode();
        }
        if (overDueDays <= OverDueStatus.M2.getEnd()) {
            return OverDueStatus.M2.getCode();
        }
        if (overDueDays <= OverDueStatus.M3.getEnd()) {
            return OverDueStatus.M3.getCode();
        }
        if (overDueDays <= OverDueStatus.M4.getEnd()) {
            return OverDueStatus.M4.getCode();
        }
        if (overDueDays <= OverDueStatus.M5.getEnd()) {
            return OverDueStatus.M5.getCode();
        }
        if (overDueDays <= OverDueStatus.M6.getEnd()) {
            return OverDueStatus.M6.getCode();
        }
        return OverDueStatus.M7.getCode();
    }

    /**
     * Gets overdue status.
     *
     * @param overDueDays the overdue days
     * @return the overdue status
     */
    public static OverDueStatus getOverdueStatusEnum(int overDueDays) {
        if (overDueDays <= OverDueStatus.M0.getEnd()) {
            return OverDueStatus.M0;
        }
        if (overDueDays <= OverDueStatus.M1.getEnd()) {
            return OverDueStatus.M1;
        }
        if (overDueDays <= OverDueStatus.M2.getEnd()) {
            return OverDueStatus.M2;
        }
        if (overDueDays <= OverDueStatus.M3.getEnd()) {
            return OverDueStatus.M3;
        }
        if (overDueDays <= OverDueStatus.M4.getEnd()) {
            return OverDueStatus.M4;
        }
        if (overDueDays <= OverDueStatus.M5.getEnd()) {
            return OverDueStatus.M5;
        }
        if (overDueDays <= OverDueStatus.M6.getEnd()) {
            return OverDueStatus.M6;
        }
        return OverDueStatus.M7;
    }
}

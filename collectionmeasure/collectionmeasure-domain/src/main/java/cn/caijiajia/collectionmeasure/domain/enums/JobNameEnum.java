package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * JobNameEnum：费用链路Job名称
 *
 * @author qiumingli
 */
public enum JobNameEnum {
    /**
     * 账单明细导入Job
     */
    CHECK_INFO_IMPORT_JOB("checkInfoImportJob", "账单明细导入Job"),
    /**
     * 账单补偿Job
     */
    COMPENSATE_FEE_CHECK_INFO_JOB("compensateFeeCheckInfoJob", "账单补偿Job"),
    /**
     * 对账单生成Job
     */
    CALCULATE_STATEMENT_ACCOUNT_JOB("calculateStatementAccountJob", "对账单生成Job"),
    ;

    private final String code;
    private final String desc;

    JobNameEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code code
     * @return JobNameEnum
     */
    public static JobNameEnum getByCode(String code) {
        for (JobNameEnum value : JobNameEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}

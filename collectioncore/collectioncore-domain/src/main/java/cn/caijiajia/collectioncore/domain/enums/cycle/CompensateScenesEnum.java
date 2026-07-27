package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author liuxiang2640
 * @date 2022/4/10
 * description: CompensateScenesEnum
 */
public enum CompensateScenesEnum {

    /**
     * 补偿场景
     */
    QUERY_CYCLE_ASR("CYCLE_QUERY_ASR", "查询循环asr结果接口"),
    QUERY_CYCLE_QUALITY_RESULT("QUERY_CYCLE_QUALITY_RESULT", "查询循环质检结果接口");

    private final String code;
    private final String value;

    CompensateScenesEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}

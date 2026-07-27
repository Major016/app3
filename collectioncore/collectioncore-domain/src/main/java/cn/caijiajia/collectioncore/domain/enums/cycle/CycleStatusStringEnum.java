package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
public enum CycleStatusStringEnum {

    /**
     * 某个状态字段首先是初始化，然后做了某个操作是否成功或失败，NEEDLESS含义，1：asr或ai回调时status字段为false时表示失败，不需要再去查结果了 2：asr回调时queryQualityResult为NEEDLESS，ai和人工复检回调时queryAsrResult为NEEDLESS ，这个背景是第一版时，循环ai回调和人工复检回调时同时查asr和质检结果，后来asr单独拆分一个回调接口，asr回调时查asr结果，ai和人工复检回调时查质检结果
     */
    SUCCESS("SUCCESS", "成功"),
    FAIL("FAIL", "失败"),
    INIT("INIT", "初始化"),
    NEEDLESS("NEEDLESS", "不必要");

    private final String code;
    private final String value;

    CycleStatusStringEnum(String code, String value) {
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

package cn.caijiajia.collectioncore.domain.enums.cycle;

/**
 * @author liuxiang2640
 * @date 2022/4/2
 * description: 会话命中的评价项
 */
public enum CycleHitTypeEnum {


    HIT_0(0, "未命中"),
    HIT_1(1, "机器命中"),
    HIT_2(2, "机器未命中⼈⼯判定命中"),
    HIT_3(3, "⼈⼯添加判定为命中的临时平分项");


    private final Integer code;
    private final String value;

    CycleHitTypeEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public Integer getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}

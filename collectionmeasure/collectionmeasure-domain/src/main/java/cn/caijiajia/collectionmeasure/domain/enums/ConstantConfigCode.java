package cn.caijiajia.collectionmeasure.domain.enums;

/**
 * ConstantConfigCode
 *
 * @author shijianpeng
 */
public enum ConstantConfigCode {
    /**
     * ConstantConfigCode
     */
    USE_SCENE("useScene", "使用场景"),
    JOB_LABEL("jlb", "作业标签"),
    work_Place("workPlace", "职场"),
    jlkfcllx("jlkfcllx", "奖励扣罚"),
    SPECIAL_TAG("spTag", "绩效标识"),
    GROUPING("gp", "分组"),
    ;

    private final String code;
    private final String desc;

    ConstantConfigCode(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}

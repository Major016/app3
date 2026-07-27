package cn.caijiajia.collectionengine.common.constant;

/**
 * CaseDecisionStatusEnum
 * @author xiongzixuan.
 * @date 2021/4/25.
 */
public enum CaseDecisionStatusEnum {

    CASE_INIT ("案件初始化"),

    /**
     * 仅空跑再用，未来废弃该状态
     */
    @Deprecated
    CASE_DECISION_SUCC("分案成功"),

    CASE_DECISION_FAIL("分案失败"),

    CASE_FINISH("案件处理完成");

    private String desc;

    CaseDecisionStatusEnum(String desc) {
        this.desc = desc;
    }
}

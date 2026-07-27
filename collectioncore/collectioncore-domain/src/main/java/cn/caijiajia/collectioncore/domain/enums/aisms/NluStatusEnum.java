package cn.caijiajia.collectioncore.domain.enums.aisms;

/**
 * 状态枚举
 * @author liuxiang2640
 * @date 2024/4/30
 * description: 对于回复记录而言， nlu识别状态 NLU_INIT 初始化；NLU_SUCCESS nlu成功；NLU_FAIL nlu失败；UNNECESSARY不必要（如发送记录或回复记录查看end_reason字段）
 */
public enum NluStatusEnum {

    NLU_INIT( "初始化（未进行nlu）"),
    NLU_SUCCESS( "nlu接口识别成功"),
    NLU_FAIL( "nlu接口识别失败"),
    UNNECESSARY( "不必要");

    private final String desc;

    NluStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }


}

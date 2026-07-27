package cn.caijiajia.collectioncore.domain.enums.aisms;

/**
 * 结束原因
 * @author liuxiang2640
 * @date 2024/4/30
 * description:
 *     REPLY_TIME_OUT( "回复超时"),
 *     REPLY_CONTENT_IS_BLACK( "回复内容为空"),
 *     NLU_CURRENT_REPLY_END( "超过nlu流控配置的X时间后回复的"),
 *     NLU_EXCEED_LIMIT( "超过nlu流控配置Y次数");
 *
 */
public enum EndReasonEnum {

    REPLY_TIME_OUT( "回复超时"),
    REPLY_CONTENT_IS_BLACK( "回复内容为空"),
    NLU_CURRENT_REPLY_END( "超过nlu流控配置的X时间后回复的"),
    NLU_EXCEED_LIMIT( "超过nlu流控配置Y次数");

    private final String desc;

    EndReasonEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }


}

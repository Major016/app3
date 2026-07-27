package cn.caijiajia.collectioncore.domain.enums;


/**
 * @author andone1024
 */

public enum AiCallTaskPushTypeEnum {


    OUTBOUNDCALL_SEND( "单个推,外呼发送模式"),
    AITEST_SEND( "外呼机器人测试"),
    LIST_SEND( "批量推，名单推送模式");

    private final String desc;

    AiCallTaskPushTypeEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}

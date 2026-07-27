package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;

/**
 * @author xiongzixuan
 * @date 2021/7/17 3:18 下午
 */
@Getter
public enum AiChannelApiEnum {
    /**
     * ai外呼接口
     */
    AI_CALL_SEND("aiCallSend","ai外呼接口"),
    /**
     * ai外呼查询接口
     */
    AI_CALL_RECORD_QUERY("aiCallRecordQuery","ai外呼查询接口"),
    /**
     * ai外呼取消接口
     */
    AI_CALL_CANCEL("aiCallCancel","ai外呼取消接口"),
    /**
     * ai外呼回调接口
     */
    AI_CALL_CALLBACK("aiCallCallBack","ai外呼回调接口"),
    /**
     * ai外呼状态查询接口
     */
    AI_CALL_STATUS_QUERY("aiCallStatusQuery","ai外呼状态查询接口"),

    /**
     * 工作手机外呼发送接口
     */
    WORK_PHONE_CALL_SEND("workPhoneCallSend","工作手机外呼发送接口"),

    /**
     * 工作手机通话记录查询接口
     */
    WORK_PHONE_CALL_RECORD_QUERY("workPhoneCallRecordQuery","工作手机通话记录查询接口"),

    /**
     * 循环上传录音接口
     */
    PUSH_AUDIO("pushAudio","循环上传录音接口"),

    /**
     * 循环上传文本接口
     */
    PUSH_TEXT("pushText","循环上传文本接口"),

    /**
     * 循环上传人员信息接口
     */
    SYNC_STAFF_INFO("syncStaffInfoJob","循环上传人员信息接口"),

    /**
     * 工作手机短信发送接口
     */
    WORK_PHONE_MSG_SEND("workPhoneMsgQuery","工作手机短信发送接口"),

    /**
     * 工作手机关机接口
     */
    WORK_PHONE_SHUTDOWN("workPhoneShutdown","工作手机关机或重启接口"),

    /**
     * 工作手机重启接口
     */
    WORK_PHONE_RESTART("workPhoneRestart","工作手机重启接口"),
    /**
     * 工作手机短信记录查询接口
     */
    WORK_PHONE_MSG_RECORD_QUERY("workPhoneMsgRecordQuery","工作手机短信记录查询接口"),

    /**
     * 循环上传组织架构接口
     */
    SYNC_ORGANIZATION("syncOrganizational","循环上传组织架构接口"),
    /**
     * 循环ASR识别结果查询接口
     */
    ASR_RESULT_INFO("asrResultInfo","asr识别结果查询接口"),
    /**
     * 循环质检结果接口查询(该接口循环2.0废弃，拆分为以下三个接口，后面上完线后将会删除)
     */
    QUALITY_RESULT_INFO("qualityResultInfo","循环质检结果查询接口"),

    /**
     * 循环质检单结果查询接口
     */
    QUALITY_RESULT("qualityResult","循环质检单结果查询接口"),
    /**
     * 循环质检单结果明细查询接口
     */
    QUALITY_RESULT_DETAIL("qualityResultDetail","循环质检单结果明细查询接口"),
    /**
     * 循环质检单命中流程质检项明细查询接口
     */
    PROCESS_QUALITY_ITEM("processQualityItem","循环质检单命中流程质检项明细查询接口");

    private final String field;
    private final String desc;

    AiChannelApiEnum(String field, String desc) {
        this.field = field;
        this.desc = desc;
    }

    public static AiChannelApiEnum getEnum(String field) {
        for (AiChannelApiEnum apiEnum : values()) {
            if (apiEnum.getField().equals(field)) {
                return apiEnum;
            }
        }
        return null;
    }
}

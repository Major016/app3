package cn.fintecher.fplms.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * CallRecordBo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CallRecordBo {

    /**
     * 通话id
     */
    private String callId;

    /**
     * 客户号
     */
    private String caseNumber;

    /**
     * 呼叫中心(亿讯)的uuid
     */
    private String callUUID;

    /**
     * 呼叫中心(亿讯)的通话id
     */
    private String connId;

    /**
     * 呼叫类型
     */
    private String callType;

    /**
     * 主叫号码
     */
    private String ani;

    /**
     * 被叫号码，包含线路前缀，例700118234441234，7001为线路前缀
     */
    private String dnis;

    /**
     * 外呼结果，0:接通 1：振铃未接 2、关机等
     */
    private String callResult;

    /**
     * 拨打时间，格式yyyy-MM-dd HH:mm:ss
     */
    private Date callDialTime;

    /**
     * 应答时间，格式yyyy-MM-dd HH:mm:ss
     */
    private Date callAnswerTime;

    /**
     * 结束时间，格式yyyy-MM-dd HH:mm:ss
     */
    private Date callEndTime;

    /**
     * 振铃时长，单位秒
     */
    private String ringDuration;

    /**
     * 通话时长，单位秒
     */
    private String callDuration;

    /**
     * 联系人表主键
     */
    private Long contId;


    /**
     * 随路数据
     */
    private String userData;

    /**
     * 线路前缀
     */
    private String phoneCircuitPrefix;

    /**
     * 被叫号码，不包含线路前缀，例18234441234
     */
    private String phone;
}

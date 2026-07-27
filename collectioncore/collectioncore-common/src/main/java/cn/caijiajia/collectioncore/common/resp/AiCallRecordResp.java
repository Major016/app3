package cn.caijiajia.collectioncore.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/14 16:50
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallRecordResp", description = "查询外呼记录返回实体")
public class AiCallRecordResp {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("外呼对象")
    private String outboundObject;

    @ApiModelProperty("流水号")
    private String bizSerial;

    @ApiModelProperty("渠道code")
    private String channelCode;

    @ApiModelProperty("渠道名称")
    private String channelName;

    @ApiModelProperty("渠道账号")
    private String channelAccount;

    @ApiModelProperty("模板code")
    private String templateCode;

    @ApiModelProperty("模板name")
    private String templateName;

    @ApiModelProperty("被叫号码")
    private String mobile;

    @ApiModelProperty("经营引擎任务id")
    private String taskId;

    @ApiModelProperty("调用实时参数")
    private String param;

    @ApiModelProperty("外呼执行状态  FAIL：失败  PROCESSING：处理中   SUCCESS：成功")
    private String execStatus;

    @ApiModelProperty("外呼状态  WAITING：等待外呼   CALLING：外呼中   DONE：外呼完成   BLACKLIST：黑名单   FAIL：失败   ERROR：外呼失败   CANCEL：外呼取消  " )
    private String callStatus;

    @ApiModelProperty("外呼执行状态  WAITING：等待外呼 CALLING：外呼中  DONE：外呼完成  BLACKLIST：供应商黑名单  FAIL：供应商外呼失败  ERROR：外呼异常  CANCEL：外呼撤回  TIMEOUT：超时  ERROR_CORE：请求供应商异常  BLACKLIST_UID：智催平台用户黑名单   BLACKLIST_MOBILE：智催平台手机号黑名单  ILLEGAL_PERIOD：禁呼规则  SYSTEM_ERROR：系统异常  SUCCESS：成功")
    private String statusDetail;

    @ApiModelProperty("接听状态    CONNECTED：已接通，RING_MISSED：振铃未接，SHUT_DOWN：关机，EMPTY_NUMBER：空号，CLOSING_DOWN：停机，ON_THE_PHONE：正在通话中，USER_REFUSED：用户拒接，NOT_AVAILABLE：无法接通，TEM_OUT_OF_SERVICE：暂停服务，USER_BUSY：用户正忙，INCORRECT_DIALING_MODE：拨打方式不正确，CALL_IN_RESTRICTION：呼入限制，CALL_REMINDER：来电提醒，CALL_FORWARDING_FAILED：呼叫转移失败，NETWORK_BUSY：网络忙，NO_ANSWER：无人接听，ARREARS：欠费，CAN_NOT_ANSWER：无法接听，CHANGE_NUMBER：改号，LINE_FAULT：线路故障，DIAL_LATER：稍后再拨，BUSY_TONE：忙音，CRBT：彩铃，UNRECOGNIZED_TONE：未识别的提示音，MUTE：静音，UNKNOWN_REASON：未知的原因 ，RING_BACK_TONE：回铃音")
    private String answerStatus;

    @ApiModelProperty("供应商实际拨打出去的时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date callTime;

    @ApiModelProperty("电话接通时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date answerTime;

    @ApiModelProperty("挂机时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date hangupTime;

    @ApiModelProperty("接通时长，默认是00:00:00")
    private String duration;

    @ApiModelProperty("机器人名称")
    private String robotName;

    @ApiModelProperty("机器人版本ID")
    private Long robotVersionId;

    @ApiModelProperty("机器人版本号")
    private Integer robotVersion;

    @ApiModelProperty("音色ID")
    private Long timbreId;

    @ApiModelProperty("音色名称")
    private String timbreName;

    @ApiModelProperty("沟通结果")
    private String communicationResult;

    @ApiModelProperty("客户标签")
    private String customTag;

    @ApiModelProperty("本地录音URL")
    private String recordLocalUrl;

    @ApiModelProperty("挂机节点")
    private String hangupPoint;

    @ApiModelProperty("挂机方")
    private String hangupRole;

    @ApiModelProperty("沟通小结")
    private String communicationDesc;

    @ApiModelProperty("租户")
    private String tenant;

    @ApiModelProperty("删除标记   0：已删除  1：未删除")
    private Boolean delFlag;

    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("呼叫流水号")
    private String callSerial;

    @ApiModelProperty("推送动作模式")
    private String actionMode;
}

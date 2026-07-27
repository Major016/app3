package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 电销AI外呼记录表
 * Description: 电销AI外呼记录表
 * Copyright: 数禾科技 Copyright(c) 2024-09-04
 *
 * @author andone1024
 */
@Getter
@Setter
@Table(name = "dx_ai_call_record")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxAiCallRecord {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 名单id
     */
    private String orderId;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 外呼对象
     */
    private String outboundObject;
    /**
     * 经营活动引擎流水号
     */
    private String bizPlanSerial;
    /**
     * 外呼流水号
     */
    private String bizSerial;
    /**
     * 模板号
     */
    private String templateCode;
    /**
     * 模板名称
     */
    private String templateName;
    /**
     * 渠道code
     */
    private String channelCode;
    /**
     * 渠道名称
     */
    private String channelName;
    /**
     * 外呼手机号
     */
    private String mobile;
    /**
     * 经营计划任务id
     */
    private String taskId;
    /**
     * 外呼实时参数
     */
    private String param;
    /**
     * 外呼状态 success failed processing
     */
    private String execStatus;
    /**
     * 外呼状态 1等待外呼:WAITING ，2外呼中:CALLING，3外呼完成:DONE，4黑名单:BLACKLIST，5外呼失败:FAIL，6外呼异常:ERROR ,7:外呼撤回:CANCEL ，8:超时:TIMEOUT
     */
    private String callStatus;
    /**
     * -1:外呼异常 1:用户黑名单 2:手机号黑名单 3:禁呼规则 4：系统异常 5:成功
     */
    private String statusDetail;
    /**
     * 接听状态 0代表已接通，1振铃未接，2关机，3空号，4停机，5正在通话中，6用户拒接，7无法接通，8暂停服务，9用户正忙，10拨打方式不正确，11呼入限制，12来电提醒，13呼叫转移失败，14网络忙，15无人接听，16欠费，17无法接听，18改号，19线路故障，20稍后再拨，21忙音，22彩铃，23未识别的提示音，24静音，25未知的原因 ，26回铃音
     */
    private Integer answerStatus;
    /**
     * 供应商实际拨打出去的时间
     */
    private Date callTime;
    /**
     * 电话接通时间
     */
    private Date answerTime;
    /**
     * 挂机时间
     */
    private Date hangupTime;
    /**
     * 接通时长，默认是00:00:00
     */
    private String duration;
    /**
     * 沟通结果 用户意向 （传字母码表即可）
     *
     * A：有意愿
     *
     * B：抱怨/辱骂/投诉
     *
     * C：无需求
     *
     * D：有些意愿
     *
     * E：意图不明确
     *
     * F：无应答/语音信箱
     *
     * G：开场白挂断
     *
     * H：未接通
     */
    private String communicationResult;
    /**
     * 客户标签
     */
    private String customTag;
    /**
     * 渠道商录音url
     */
    private String recordUrl;
    /**
     * 录音本地的url
     */
    private String recordLocalUrl;
    /**
     * 挂机节点，如：check_01
     */
    private String hangupPoint;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 线路前缀
     */
    private String phoneCircuitPrefix;
    /**
     * OUTBOUNDCALL_SEND 单个推,外呼发送模式,LIST_SEND 批量推，名单推送模式
     */
    private String actionMode;
    /**
     * 送给供应商的主叫号码
     */
    private String callingNumber;
    /**
     * 供应商侧对一通外呼的唯一流水
     */
    private String callSerial;
    /**
     * 转人工标识0:未转人工 1：实时转人工 2：离线转人工
     */
    private Integer transferType;
    /**
     * 实际拨打线路前缀
     */
    private String realityPhoneCircuitPrefix;
    /**
     * 实际拨打主叫号码
     */
    private String realityCallingNumber;
    /**
     * 话务回调触达平台标识0:未回调 1:成功回调 2:回调失败
     */
    private Integer callBackMessageCenter;
    /**
     * 外呼机器人版本表主键id
     */
    private Long robotVersionId;
    /**
     * 扩展字段1
     */
    private String exp1;
    /**
     * 扩展字段2
     */
    private String exp2;
    /**
     * 扩展字段3
     */
    private String exp3;
    /**
     * 扩展字段4
     */
    private String exp4;
    /**
     * 扩展字段5
     */
    private String exp5;
}

package cn.fintecher.fplms.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * CallAssistBo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CallAssistBo {

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 客户号
     */
    private String caseNumber;

    /**
     * 电话号码
     */
    private String phone;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 外呼时间
     */
    private String outBoundTime;

    /**
     * 外呼场景
     */
    private String outBoundScenes;

    /**
     * 扩展信息
     */
    private Map<String,Object> extendInfo;

    /**
     * 线路前缀
     */
    private String phoneCircuitPrefix;

    /**
     * 是否允许外呼
     */
    private Boolean isAllowCall;

    /**
     * 拒绝码
     */
    private String refuseCode;

    /**
     * 拒绝原因
     */
    private String refuseMsg;

    /**
     * 扩展字段，场景
     */
    private String bizScenes;
    /**
     * 外显号码
     */
    private String callingNumber;
    /**
     * 业务场景码
     */
    private String businessCode;
    /**
     * 联系人Id
     */
    private Long contId;
    /**
     * 兜底信息
     */
    private String fallBackMsg;


    /**
     * 线路类型
     */
    private String circuitType;


    /**
     * 呼入callId
     */
    private String inboundCallId;
}

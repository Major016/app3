package cn.fintecher.fplms.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 话务结果bo
 *
 * @ClassName HeccCallResultReturnBo
 * @Author liuyafei
 * @Date 2025/7/7 20:21
 * @Version 1.0
 */
@Data
public class HeccCallResultReturnBo {
    /**
     * callUuid
     */
    /*
     * calluuid
     */
    private String callUuid;
    /**
     * bizSerial
     */
    /*
     * 业务流水号
     */
    private String bizSerial;
    /**
     * callType
     */
    /*
     * 呼叫类型
     */
    private Integer callType;

    /**
     * callResult
     */
    /*
     * 呼叫结果
     */
    private Integer callResult;
    /**
     * startStamp
     */
    /*
     * 呼叫发起的时间
     */
    private Date startStamp;
    /**
     * progressMediaStamp
     */
    /*
     * 振铃的时间
     */
    private Date progressMediaStamp;
    /**
     * answerStamp
     */
    /*
     * 实际应答时间
     */
    private Date answerStamp;
    /**
     * endStamp
     */
    /*
     * 呼叫终止的时间
     */
    private Date endStamp;
    /**
     * callerNumber
     */
    /*
     * 主叫号码
     */
    private String callerNumber;

    /**
     * destinationNumber
     */
    /*
     * 被叫号码
     */
    private String destinationNumber;
    /**
     * domain
     */
    /*
     * 租户
     */
    private String domain;


    /**
     * callerName
     */
    /*
     * 主叫姓名
     */
    private String callerName;
    /**
     * duration
     */
    /*
     * 总呼叫持续时间
     */
    private Integer duration;

    /**
     * billsec
     */
    /*
     * 计费通话时长
     */
    private Integer billsec;

    /**
     * userData
     */
    /*
     * 随录数据
     */
    private String userData;


    /**
     * hangUpBy
     */
    /*
     * 挂断方 caller：主叫 callee：被叫
     */
    private String hangUpBy;

    /**
     * lossCall
     */
    @ApiModelProperty("呼损标识 1：呼损")
    private String lossCall;
    /**
     * businessCode
     */
    @ApiModelProperty("ssg 场景号")
    private String businessCode;
    /**
     * phoneCircuitPrefix
     */
    private String phoneCircuitPrefix;

}

package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;


/**
 * @Author tzl
 * @Date 2021/6/9 17:47
 * @Desc
 */
@Data
public class AddCallRecordRequest {

    @ApiModelProperty(value = "通话ID")
    private String callId;

    @ApiModelProperty(value = "亿讯uuid")
    private String callUUID;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "联系人id")
    private long contId;

    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ApiModelProperty(value = "联系人号码")
    private String contPhone;

    @ApiModelProperty(value = "社会关系")
    private String socialRelation;

    @ApiModelProperty(value = "联系人电话类型")
    private String phoneType;

    @ApiModelProperty(value = "常量code")
    private String paramCode;

    @ApiModelProperty(value = "线路")
    private int circuit;

    @ApiModelProperty(value = "亿讯通话ID")
    private String connId;

    @ApiModelProperty(value = "呼叫类型")
    private String callType;

    @ApiModelProperty(value = "活动名称")
    private String campaignName;

    /**
     * 呼入手机号,客户呼入场景用到
     */
    @ApiModelProperty(value = "呼入手机号")
    private String ani;

    private String inboundCallId;

    private String dnis;
    @ApiModelProperty(value = "话务供应商")
    private String telService;

    @ApiModelProperty("业务场景 工单：GONGDAN，其他场景默认：TEL")
    private String bizScenes;

    @ApiModelProperty("线路类型")
    private String circuitType;
    @ApiModelProperty("捷通流水号")
    private String jtTaskUid;
    @ApiModelProperty("呼入时间")
    private Date callDialTime;
}

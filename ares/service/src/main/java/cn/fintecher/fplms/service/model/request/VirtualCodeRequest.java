package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class VirtualCodeRequest {

    @ApiModelProperty(value = "通话ID")
    private String callId;

    @ApiModelProperty(value = "亿讯uuid")
    private String callUUID;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "联系人id")
    private long contId;

    @ApiModelProperty(value = "社会关系")
    private String socialRelation;

    @ApiModelProperty(value = "联系人电话类型")
    private String phoneType;

    @ApiModelProperty(value = "常量code")
    @NotBlank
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

    @ApiModelProperty(value = "呼入未接听场景下的callId")
    @NotBlank
    private String noAnswerCallId;
}

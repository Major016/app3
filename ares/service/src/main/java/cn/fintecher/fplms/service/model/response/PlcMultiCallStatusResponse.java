package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author kounn
 * @date 2021/9/29
 * @Description
 */
@Data
public class PlcMultiCallStatusResponse {

    @ApiModelProperty(value = "创建人id")
    private Long createdId;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ApiModelProperty(value = "电话号码")
    private String contValue;

    @ApiModelProperty(value = "号码关系：本人、紧急联系人、一般联系人")
    private String contactRelation;

    @ApiModelProperty(value = "状态码")
    private String codeStatus;

    @ApiModelProperty(value = "通话时长")
    private Long talkTime;

    @ApiModelProperty(value = "任务id")
    private String campaignId;

    @ApiModelProperty(value = "任务名称")
    private String campaignName;

    @ApiModelProperty(value = "批次号")
    private String batchNum;

    @ApiModelProperty(value = "是否结束任务")
    private boolean stopTask;

    @ApiModelProperty(value = "主键id")
    private Long id;

    @ApiModelProperty(value = "联系人ID")
    private Long contId;

    @ApiModelProperty(value = "话务流水ID")
    private String callId;

    @ApiModelProperty(value = "通话状态")
    private String callStatus;

    @ApiModelProperty(value = "业务场景编号")
    private String circuitScene;




}

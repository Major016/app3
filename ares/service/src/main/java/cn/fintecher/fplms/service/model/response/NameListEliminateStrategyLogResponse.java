package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/26 10:11
 */
@Data
public class NameListEliminateStrategyLogResponse {

    private Long id;

    @ApiModelProperty("操作时间")
    private Date timeCreated;

    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty("操作人代号")
    private String operatorCode;

    @ApiModelProperty("名单剔除策略id")
    private Long strategyId;

    @ApiModelProperty("变更类型")
    private OperateType operateType;

    @ApiModelProperty("审批状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty(notes = "客户号")
    private String customerNo;

    @ApiModelProperty("策略状态")
    private CommonState strategyState;

    @ApiModelProperty("策略类型")
    private EliminateStrategyType strategyType;

    @ApiModelProperty("剔除渠道规则json")
    private String channelJson;

    @ApiModelProperty("剔除原因")
    private String remark;

    @ApiModelProperty("复核人姓名")
    private String approvalRealName;

    @ApiModelProperty("复核人代号")
    private String approvalCode;

    @ApiModelProperty("复核时间")
    private Date approvalTime;

    @ApiModelProperty(value = "申请ID")
    private Long applyId;
}

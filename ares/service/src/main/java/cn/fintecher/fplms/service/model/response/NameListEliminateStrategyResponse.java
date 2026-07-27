package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.EliminateStrategyType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/26 10:11
 */
@Data
public class NameListEliminateStrategyResponse {

    private Long id;

    @ApiModelProperty("创建时间")
    private Date timeCreated;

    @ApiModelProperty("创建人Id")
    private Long operatorId;

    @ApiModelProperty("创建人姓名")
    private String operatorRealName;

    @ApiModelProperty("创建人代号")
    private String operatorCode;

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

    @ApiModelProperty("复核人id")
    private Long approvalId;

    @ApiModelProperty("复核人姓名")
    private String approvalRealName;

    @ApiModelProperty("复核人代号")
    private String approvalCode;

    @ApiModelProperty("复核时间")
    private Date approvalTime;

    @ApiModelProperty(value = "审批意见")
    private String approvalOpinion;

    @ApiModelProperty("审核状态")
    private ApplyStatus applyStatus;
}

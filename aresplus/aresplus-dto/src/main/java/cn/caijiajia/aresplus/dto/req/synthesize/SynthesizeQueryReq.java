package cn.caijiajia.aresplus.dto.req.synthesize;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * SynthesizeQueryReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SynthesizeQueryReq extends PageRequest {
    private static final long serialVersionUID = 6379083244047062021L;
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
    @ApiModelProperty(value = "客户号数组")
    private List<String> caseNumberList;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("uidList")
    private List<String> uidList;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty(value = "逾期天数/max")
    private Integer overdueDaysMax;
    @ApiModelProperty(value = "逾期天数/min")
    private Integer overdueDaysMin;
    @ApiModelProperty("逾期阶段")
    private String overdueStatusStr;
    @ApiModelProperty("逾期总金额/max")
    private BigDecimal overMoneyMax;
    @ApiModelProperty("逾期总金额/min")
    private BigDecimal overMoneyMin;
    @ApiModelProperty(notes = "案件总欠款金额/max")
    private BigDecimal totalUnpaidAmountMax;
    @ApiModelProperty(notes = "案件总欠款金额/min")
    private BigDecimal totalUnpaidAmountMin;
    @ApiModelProperty(value = "案件状态")
    private String collectionStatus;
    @ApiModelProperty(value = "催收员")
    private String handleNo;
    @ApiModelProperty("分案状态 TO_BE_DISTRIBUTED:待分配  ALLOCATED:已分配")
    private String allocatedStatus;
    @ApiModelProperty(value = "规则名称")
    private String ruleName;
    @ApiModelProperty("是否停催")
    private String stopCollectionStatus;
    @ApiModelProperty(value = "停催截止日期/max")
    private Date leaveDueDateMax;
    @ApiModelProperty(value = "停催截止日期/min")
    private Date leaveDueDateMin;
    @ApiModelProperty("组织机构")
    private String deptIdStr;
    @ApiModelProperty(value = "手机号")
    private String mobileNo;
    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;
    @ApiModelProperty("baseUserModel")
    @NotNull
    private BaseUserModel baseUserModel;
}
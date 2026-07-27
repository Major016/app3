package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Author: jian.li
 * @Description: 增加外放执行
 * @Date 2018/10/8
 */
@Data
public class CaseFollowupRecordAddVisitRequest {

    @ApiModelProperty("案件id")
    @NotNull(message = "{id.is.required}")
    private Long caseId;

    @ApiModelProperty("行动代码")
    private FollowupBack followupBack;

    @ApiModelProperty("行动说明")
    private String followContent;

    @ApiModelProperty("催收对象")
    private String relationship;

    @ApiModelProperty("催收姓名")
    private String targetName;

    @ApiModelProperty("地址类型")
    private AddressType addressType;

    @ApiModelProperty("外访地址Id")
    private Long areaId;

    @ApiModelProperty("详细地址")
    private String addressDetail;

    @ApiModelProperty("地址状态")
    private AddressStatus addressStatus;

    @ApiModelProperty("还款金额")
    private BigDecimal repayAmount;

    @ApiModelProperty("还款日期")
    private Date repayDate;

    @ApiModelProperty("跟进时间")
    private Date followTime;

    private Long assistId;

    @ApiModelProperty("外放对象")
    private CustType custType;

    @ApiModelProperty("债务人情况")
    private DebtorStatus debtorStatus;

    @ApiModelProperty("车辆情况")
    private CarStatus carStatus;

    @ApiModelProperty("还款情况")
    private RepaymentStatus repaymentStatus;

    @ApiModelProperty("风险评估")
    private RiskAssessment riskAssessment;

    @ApiModelProperty("财产线索")
    private String propertyClues;

    @ApiModelProperty("个人处理意见")
    private String personalOpinions;

    @ApiModelProperty("附件地址，多个文件")
    private List<String> enclosureUrls;

    @ApiModelProperty("签署文件")
    private List<SignPaperType> signPaperType;
}

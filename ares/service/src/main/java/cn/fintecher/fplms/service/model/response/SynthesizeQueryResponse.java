package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class SynthesizeQueryResponse {

    @ApiModelProperty(value = "案件ID")
    private Long caseId;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty("用户编号")
    private String uid;

    @ApiModelProperty(value = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "案件状态")
    private String collectionStatus;



    @ApiModelProperty("分案状态 TO_BE_DISTRIBUTED:待分配  ALLOCATED:已分配")
    private AllocatedStatus allocatedStatus;

    @ApiModelProperty("规则名称")
    private String ruleName;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;

    @ApiModelProperty(notes = "逾期阶段")
    private String overdueStage;

    @ApiModelProperty("逾期总金额")
    private BigDecimal totalOverdueAmount;

    @ApiModelProperty(notes = "客户总欠款金额")
    private BigDecimal totalUnpaidAmount;

    @ApiModelProperty(value = "组织机构")
    private String deptName;

    @ApiModelProperty(value = "催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "电话码")
    private String phoneCode;

    @ApiModelProperty("最近电话码时间")
    private Date phoneCodeDate;

    @ApiModelProperty("停催状态0正常1停催")
    private String stopCollectionStatus;

    @ApiModelProperty("停催时间")
    private Date stopOverDate;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiChannelList;

}

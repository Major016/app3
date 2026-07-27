package cn.caijiajia.aresplus.dto.resp.synthesize;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * SynthesizeQueryResp
 *
 * @author shijianpeng
 */
@Data
public class SynthesizeQueryResp implements Serializable {
    private static final long serialVersionUID = 6981913899118916691L;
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
    @ApiModelProperty("规则名称")
    private String ruleName;
    @ApiModelProperty(value = "逾期天数")
    private Long overdueDays;
    @ApiModelProperty(notes = "逾期阶段")
    private String overdueStage;
    @ApiModelProperty("逾期总金额")
    private BigDecimal totalOverdueAmount;
    @ApiModelProperty(notes = "客户总欠款金额")
    private BigDecimal totalUnpaidAmount;
    @ApiModelProperty("停催时间")
    private Date stopOverDate;
    @ApiModelProperty("分案状态 TO_BE_DISTRIBUTED:待分配  ALLOCATED:已分配")
    private String allocatedStatus;
    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiChannelList;
    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;
    @ApiModelProperty("停催状态0正常1停催")
    private String stopCollectionStatus;
    @ApiModelProperty(value = "催收员")
    private String currentCollectorRealName;
    @ApiModelProperty(value = "组织机构")
    private String deptName;
    @ApiModelProperty("最近电话码时间")
    private Date phoneCodeDate;
    @ApiModelProperty(value = "电话码")
    private String phoneCode;
}
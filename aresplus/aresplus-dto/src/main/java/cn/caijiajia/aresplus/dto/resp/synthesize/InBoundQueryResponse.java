package cn.caijiajia.aresplus.dto.resp.synthesize;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InBoundQueryResponse extends PageRequest {

    private static final long serialVersionUID = 2051366182449751212L;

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
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date phoneCodeDate;

    @ApiModelProperty("停催状态0正常1停催")
    private String stopCollectionStatus;

    @ApiModelProperty("停催时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date stopOverDate;

    @ApiModelProperty("联系人id")
    private Long contactId;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiChannelList;

}

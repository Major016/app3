package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 案件查找返回实体
 * @Date 2019/3/19
 */
@Data
public class CaseSearchModelResponse {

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
    private Date phoneCodeDate;

    @ApiModelProperty("停催状态0正常1停催")
    private String stopCollectionStatus;

    @ApiModelProperty("停催时间")
    private Date stopOverDate;

}

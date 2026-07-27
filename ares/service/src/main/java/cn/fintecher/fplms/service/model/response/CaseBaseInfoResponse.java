package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.TagModel;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 *
 */
@Data
public class CaseBaseInfoResponse {

    @ApiModelProperty(value = "案件ID")
    private Long id;

    @ApiModelProperty("客户标签")
    private List<TagModel> caseTags;

    @ApiModelProperty("用户编号")
    private String uid;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("是否停催")
    private String stopCollectionStatus;
    @ApiModelProperty(value = "停催时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date stopOverDate;

    @ApiModelProperty("逾期总金额")
    private BigDecimal overMoney;

    @ApiModelProperty("当期应还金额")
    private BigDecimal currentScheduleTotalAmount;

    @ApiModelProperty("欠款总额")
    private BigDecimal totalUnpaidAmount;

    @ApiModelProperty("欠款本金")
    private BigDecimal totalUnpaidPrincipal;

    @ApiModelProperty("客户总额度")
    private BigDecimal totalLimit;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("逾期阶段")
    private String overdueStatus;

    @ApiModelProperty(value = "逾期起始日")
    private Date payDate;

    @ApiModelProperty("应还到期日期")
    private String dueDate;

    @ApiModelProperty("最近一次缴款日")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date lastRepaymentTime;
    @ApiModelProperty("逾期总金额")
    private BigDecimal totalOverdueAmount;


}

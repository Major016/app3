package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 名单剔除账户信息response
 */
@Data
public class NameListCaseResponse {

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty("个人编号或企业编号")
    private String personalNo;

    @ApiModelProperty("还款日")
    private Date payDate;

    @ApiModelProperty("个人姓名或企业名称")
    private String personalName;

    @ApiModelProperty("产品类型")
    private String productType;

    @ApiModelProperty("逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty("逾期金额")
    private BigDecimal overdueAmount;
}

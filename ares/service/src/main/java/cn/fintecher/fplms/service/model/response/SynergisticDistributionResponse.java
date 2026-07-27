package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.AddressType;
import cn.fintecher.fplms.common.enums.CustomerCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: lei.huang
 * @Date: 2018/9/29 20:45
 * @Description:
 */
@Data
public class SynergisticDistributionResponse {

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty("诉讼编号")
    private String lawNumber;

    @ApiModelProperty("案件ID")
    private Long caseId;

    @ApiModelProperty(value = "申请号")
    private String caseNumber;

    @ApiModelProperty(value = "批次号")
    private String batchNumber;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "地址类型")
    private AddressType addressType;

    @ApiModelProperty(value = "欠款金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;

    @ApiModelProperty(value = "逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty(value = "产品类型")
    private String productCategory;

    @ApiModelProperty(value = "产品名称")
    private String productName;

    @ApiModelProperty(value = "顾客类型")
    private CustomerCategory customerCategory;

    @ApiModelProperty(value = "电催催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "案件创建时间")
    private Date createTime;
    @ApiModelProperty(value = "案件标签")
    private String labelName;

    @ApiModelProperty(value = "案件金额")
    private BigDecimal caseMoney;
}

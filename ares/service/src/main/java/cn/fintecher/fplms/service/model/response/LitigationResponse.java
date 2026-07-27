package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CustomerCategory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: lei.huang
 * @Date: 2018/9/28 16:40
 * @Description:
 */
@Data
public class LitigationResponse {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("案件ID")
    private Long caseId;

    @ApiModelProperty("申请号")
    private String caseNumber;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty("地区")
    private String area;

    @ApiModelProperty(value = "欠款金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty("逾期阶段/逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("产品类型")
    private String productCategory;

    @ApiModelProperty("产品名称")
    private String productName;

    @ApiModelProperty("顾客类型")
    private CustomerCategory customerCategory;

    @ApiModelProperty(value = "催收员")
    private String lawFollowRealName;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("电催催收员")
    private String currentCollectorName;

    @ApiModelProperty("诉讼编号")
    private String lawNumber;

    @ApiModelProperty("案件标签")
    private String labelName;

    @ApiModelProperty(value = "案件金额")
    private BigDecimal caseMoney;
}

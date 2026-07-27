package cn.caijiajia.aresplus.domain.bo.outsource;

import cn.caijiajia.aresplus.domain.bo.caseinfo.CaseInfoResultBo;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;


/**
 * 委外案件池基本返回类
 */
@Data
public class OutsourceCaseInfoResultBo extends CaseInfoResultBo {

    @ApiModelProperty(value = "委案时间")
    private Date entrustDate;

    @ApiModelProperty(value = "规则码Code")
    private String ruleCode;

    @ApiModelProperty(value = "城市")
    private String customerCity;

    @ApiModelProperty(value = "委外批次号")
    private String batchNo;

    @ApiModelProperty("订单笔数")
    private Integer orderCount;

    @ApiModelProperty("最近还款日期")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date lastRepaymentTime;

    @ApiModelProperty("委外开始时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustStartDate;

    @ApiModelProperty("委外到期日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date entrustEndDate;

    @ApiModelProperty("案件数量")
    private Integer caseAmount;

    @ApiModelProperty(value = "经办")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "更新时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date updatedAt;

    @ApiModelProperty(value = "批次手别")
    private String handLevel;

    @ApiModelProperty(value = "手工标识")
    private String handworkCode;

    @ApiModelProperty("特殊订单类型")
    private String orderType;

    @ApiModelProperty("当天还款金额")
    private BigDecimal todayMoney = new BigDecimal(0);

    @ApiModelProperty("案件状态")
    private String collectionStatus;

    @ApiModelProperty("停催状态")
    private String stopCollectionStatus;

    @ApiModelProperty("委外状态")
    private String customerStatus;

    @ApiModelProperty("最近登录时间")
    @JSONField(format = "yyyy-MM-dd")
    private Date latelyLoginTime;

    @ApiModelProperty(value = "协催")
    private String assistCollectorRealName;
}

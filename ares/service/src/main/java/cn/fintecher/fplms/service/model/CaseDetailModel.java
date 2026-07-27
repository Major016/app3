package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ReportAnno;
import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CaseDetailModel {

    @ApiModelProperty(value = "日期")
    @ReportAnno(name = "日期", sort = 1)
    private Date date;

    @ApiModelProperty(value = "委案批次号")
    @ReportAnno(name = "委案批次号", sort = 2)
    private String batchNumber;

    @ApiModelProperty(value = "委案月")
    @ReportAnno(name = "委案月", sort = 3)
    private String month;

    @ApiModelProperty(value = "客户号")
    @ReportAnno(name = "客户号", sort = 4)
    private String personalNo;

    @ApiModelProperty(value = "实体号")
    @ReportAnno(name = "实体号", sort = 5)
    private String entityId;

    @ApiModelProperty(value = "账户号")
    @ReportAnno(name = "账户号", sort = 6)
    private String caseNumber;

    @ApiModelProperty("产品编号")
    @ReportAnno(name = "产品编号", sort = 7)
    private String productNo;

    @ApiModelProperty("个人姓名或企业名称")
    @ReportAnno(name = "个人姓名或企业名称", sort = 8)
    private String personalName;

    @ApiModelProperty(value = "性别")
    @ReportAnno(name = "性别", sort = 9)
    private Sex sex;

    @ApiModelProperty(value = "年龄")
    @ReportAnno(name = "年龄", sort = 10)
    private Integer age;

    @ApiModelProperty(value = "证件类型")
    @ReportAnno(name = "证件类型", sort = 11)
    private PersonalIdType idType;

    @ApiModelProperty("证件号码")
    @ReportAnno(name = "证件号码", sort = 12)
    private String idCard;

    @ApiModelProperty(value = "学历")
    @ReportAnno(name = "学历", sort = 13)
    private Education education;

    @ApiModelProperty(value = "婚姻状况")
    @ReportAnno(name = "婚姻状况", sort = 14)
    private Marital marital;

    @ApiModelProperty(value = "省份")
    @ReportAnno(name = "省份", sort = 15)
    private String province;

    @ApiModelProperty(value = "城市")
    @ReportAnno(name = "城市", sort = 16)
    private String city;

    @ApiModelProperty(value = "本次AT")
    @ReportAnno(name = "本次AT", sort = 17)
    private String currentAt;

    @ApiModelProperty(value = "本次CT")
    @ReportAnno(name = "本次CT", sort = 18)
    private String currentCt;

    @ApiModelProperty("应还款日")
    @ReportAnno(name = "应还款日", sort = 19)
    private Date payDate;

    @ApiModelProperty("逾期天数")
    @ReportAnno(name = "逾期天数", sort = 20)
    private Integer overdueDays;

    @ApiModelProperty("逾期期数")
    @ReportAnno(name = "逾期期数", sort = 21)
    private Integer overduePeriod;

    @ApiModelProperty("实体下最高逾期阶段")
    @ReportAnno(name = "实体下最高逾期阶段", sort = 22)
    private Integer entityMaxOverduePeriod;

    @ApiModelProperty("逾期金额")
    @ReportAnno(name = "逾期金额", sort = 23)
    private BigDecimal overdueAmount;

    @ApiModelProperty("贷款余额")
    @ReportAnno(name = "贷款余额", sort = 24)
    private BigDecimal caseMoney;

    @ApiModelProperty("逾期本金")
    @ReportAnno(name = "逾期本金", sort = 25)
    private BigDecimal overdueCapital;

    @ApiModelProperty("逾期利息")
    @ReportAnno(name = "逾期利息", sort = 26)
    private BigDecimal overdueInterest;

    @ApiModelProperty("逾期罚息")
    @ReportAnno(name = "逾期罚息", sort = 27)
    private BigDecimal overdueFine;

    @ApiModelProperty("逾期复利")
    @ReportAnno(name = "逾期复利", sort = 28)
    private BigDecimal overdueCompound;

    @ApiModelProperty("本金余额")
    @ReportAnno(name = "本金余额", sort = 29)
    private BigDecimal capitalBalance;

    @ApiModelProperty("利息余额")
    @ReportAnno(name = "利息余额", sort = 30)
    private BigDecimal interestBalance;

    @ApiModelProperty("入催原因码")
    @ReportAnno(name = "入催原因码", sort = 31)
    private ReasonCode reasonCode;

    @ApiModelProperty(value = "渠道码")
    @ReportAnno(name = "渠道码", sort = 32)
    private RuleCategory channelCode;

    @ApiModelProperty("客群代码")
    @ReportAnno(name = "客群代码", sort = 33)
    private String customersCode;

    @ApiModelProperty("队列代码")
    @ReportAnno(name = "队列代码", sort = 34)
    private String queueCode;

    @ApiModelProperty("机构代号")
    @ReportAnno(name = "机构代号", sort = 35)
    private String deptNo;

    @ApiModelProperty("催收员代号（经办代号）")
    @ReportAnno(name = "经办代号", sort = 36)
    private String currentCollectorCode;

    @ApiModelProperty("代理经办号")
    @ReportAnno(name = "代理经办号", sort = 37)
    private String currentAgentCode;

    @ApiModelProperty(value = "留案到期日期（指定锁定时间）")
    @ReportAnno(name = "指定锁定时间", sort = 38)
    private Date leaveDueDate;

    @ApiModelProperty(value = "锁定时间")
    @ReportAnno(name = "锁定时间", sort = 39)
    private Date lockTime;


}

package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.PersonalType;
import cn.fintecher.fplms.service.model.CaseInfoModel;
import cn.fintecher.fplms.service.model.TagModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class PersonalBaseResponse {

    @ApiModelProperty("用户编号")
    private String userId;

    @ApiModelProperty("客户信息id")
    private Long personalId;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty("客户编号")
    private String personalNo;

    @ApiModelProperty("最近一次还款日期")
    private Date latelyPayDate;

    @ApiModelProperty("最近一次还款金额")
    private BigDecimal latelyPayAmount;

    @ApiModelProperty("总账户数")
    private Integer totalAccounts;

    @ApiModelProperty("归并历史最高逾期期数")
    private String historyMaxOverduePeriod;

    @ApiModelProperty("客户归并延滞阶段(不带M)")
    private Integer overduePeriod;

    @ApiModelProperty("客户归并逾期总金额")
    private BigDecimal overdueAmount;


    @ApiModelProperty(value = "客户类型 个人｜企业")
    private PersonalType personalType;

    @ApiModelProperty("客户标签")
    private List<TagModel> userTags;

    @ApiModelProperty("关联账户信息")
    private List<CaseInfoModel> caseInfos;
}

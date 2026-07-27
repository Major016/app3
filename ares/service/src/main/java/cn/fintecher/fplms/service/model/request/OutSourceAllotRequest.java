package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.DistributionMode;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.service.model.OutSourceAllotModel;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/** 委外分配
 * @Author: chenyuhu
 * @Date: 2021/8/16 15:17
 * @Description:
 */
@Data
public class OutSourceAllotRequest {

    @ApiModelProperty(notes = "需要分配的客户号")
    private List<String> caseNumbers;

    @ApiModelProperty("批次手别")
    @NotNull(message = "请选择批次手别")
    private String handLevel;

    @ApiModelProperty("人工标识")
    @NotNull(message = "请填写人工标识")
    private String manualFlag;

    @ApiModelProperty("委外到期日期")
    @NotNull(message = "请选择委外到期时间")
    private Date entrustEndDate;

    @ApiModelProperty("委外分配算法")
    @NotNull(message = "请选择分配算法")
    private DistributionMode distributionMode;

    @ApiModelProperty("委外分配公司信息")
    @NotEmpty(message = "请选择公司进行试算和分配")
    private List<OutSourceAllotModel> outSourceAllotModels;

    @ApiModelProperty("是否规避前手 是true|否false 默认false")
    @NotNull(message = "请选择规避算法")
    private Boolean isPrior =false;

    @ApiModelProperty("是否全量委外 是true|否false 默认false")
    private Boolean isFullData = false;

    @ApiModelProperty("委外待分配案件池的查询Request - 全量委外使用")
    private OutSourceBaseSearchRequest outSourceBaseSearchRequest;

    @ApiModelProperty("客户总数")
    private Integer caseSum;

    @ApiModelProperty("欠款总金额")
    private BigDecimal overdueAmountSum;

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "账户号")
    private String uid;

    @ApiModelProperty(value = "逾期天数Max")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "逾期天数Min")
    private Integer overdueDaysMin;

    @ApiModelProperty(value = "逾期阶段")
    private String overdueStatus;

    @ApiModelProperty(value = "规则码")
    private String ruleName;

    @ApiModelProperty(value = "城市")
    private String customerCity;

    @ApiModelProperty(value = "租户编号")
    private String tenantCode;

    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        //催收方式为委外
        queryBuilder.and(qCaseInfo.ruleCategory.in(RuleCategory.OUTER));
        //催收状态为入催
        queryBuilder.and(qCaseInfo.collectionStatus.eq("入催"));
        //停催
        queryBuilder.and(qCaseInfo.stopCollectionStatus.eq("NO"));
        //委外标识
        queryBuilder.and(qCaseInfo.outerSign.eq(0));
        if (StringUtils.isNotBlank(this.caseNumber)) {
            queryBuilder.and(qCaseInfo.caseNumber.in(this.caseNumber.split(",")));
        }
        if (StringUtils.isNotBlank(this.uid)) {
            queryBuilder.and(qCaseInfo.uid.in(this.uid.split(",")));
        }
        if (StringUtils.isNotBlank(this.overdueStatus)) {
            queryBuilder.and(qCaseInfo.overdueStatus.in(this.overdueStatus.split(",")));
        }
        if (StringUtils.isNotBlank(this.ruleName)) {
            queryBuilder.and(qCaseInfo.ruleName.contains(this.ruleName));
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(qCaseInfo.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            queryBuilder.and(qCaseInfo.overdueDays.loe(this.overdueDaysMax));
        }
        if (StringUtils.isNotBlank(this.customerCity)) {
            queryBuilder.and(qCaseInfo.customerCity.like(this.customerCity + "%"));
        }

        if (StringUtils.isNotBlank(this.tenantCode)) {
            queryBuilder.and(qCaseInfo.tenantCode.eq(this.tenantCode));
        }
        return queryBuilder;
    }



}

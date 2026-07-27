package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * 委外查询
 *
 * @Author: chenyuhu
 * @Date: 2021/8/13 19:17
 * @Description:
 */
@Data
public class OutSourceBaseSearchRequest {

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

    @ApiModelProperty(value = "前手公司名称")
    private String preCompanyName;

    @ApiModelProperty(value = " 1 包含  2不包含")
    private Integer preInduce;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCus;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiCnlLst;

    @ApiModelProperty("客户标签 包含")
    private String custTagInduce;

    @ApiModelProperty("客户标签 不包含")
    private String custTagNotInduce;

    @ApiModelProperty("客户标签")
    private String custTag;

    @ApiModelProperty("是否特殊客户")
    private String isSpecialCustomer;

    @ApiModelProperty(value = "客户号数组")
    private List<String> caseNumberList;

    @ApiModelProperty(value = "uid数组")
    private List<String> uidList;

    @ApiModelProperty("机构渠道")
    private String tenantCode;


    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        //催收方式为委外
        queryBuilder.and(qCaseInfo.ruleCategory.eq(RuleCategory.OUTER));
        //催收状态为入催
        queryBuilder.and(qCaseInfo.collectionStatus.eq("入催"));
        //停催
        queryBuilder.and(qCaseInfo.stopCollectionStatus.eq("NO"));
        //委外标识
        queryBuilder.and(qCaseInfo.outerSign.eq(0));

        if (CollectionUtils.isNotEmpty(this.uidList)) {
            queryBuilder.and(qCaseInfo.uid.in(this.uidList));
        }
        if (CollectionUtils.isNotEmpty(this.caseNumberList)) {
            queryBuilder.and(qCaseInfo.caseNumber.in(this.caseNumberList));
        }

        if (StringUtils.isNotBlank(this.caseNumber)) {
            queryBuilder.and(qCaseInfo.caseNumber.in(this.caseNumber.split(",")));
        }
        if (StringUtils.isNotBlank(this.uid)) {
            queryBuilder.and(qCaseInfo.uid.in(this.uid.split(",")));
        }
        if (Objects.nonNull(this.overdueStatus)) {
            queryBuilder.and(qCaseInfo.overdueStatus.in(this.overdueStatus.split(",")));
        }
        if (Objects.nonNull(this.ruleName)) {
            queryBuilder.and(qCaseInfo.ruleName.contains(this.ruleName));
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            queryBuilder.and(qCaseInfo.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            queryBuilder.and(qCaseInfo.overdueDays.loe(this.overdueDaysMax));
        }
        if (Objects.nonNull(this.customerCity)) {
            queryBuilder.and(qCaseInfo.customerCity.like(this.customerCity + "%"));
        }
        if (StringUtils.isNotBlank(preCompanyName)) {
            String[] split = preCompanyName.split(",");
            switch (preInduce) {
                case 1:
                    queryBuilder.and(qCaseInfo.preOutSourceName.in(split));
                    break;
                case 2:
                    queryBuilder.and(qCaseInfo.preOutSourceName.notIn(split));
                    queryBuilder.or(qCaseInfo.preOutSourceName.isNull());
                    queryBuilder.and(qCaseInfo.ruleCategory.in(RuleCategory.OUTER));
                    queryBuilder.and(qCaseInfo.collectionStatus.eq("入催"));
                    queryBuilder.and(qCaseInfo.stopCollectionStatus.eq("NO"));
                    queryBuilder.and(qCaseInfo.outerSign.eq(0));
                    break;
                default:
                    // Thread error()
                    break;
            }
        }
        if (Objects.nonNull(this.apiCus)) {
            queryBuilder.and(qCaseInfo.apiCustomer.contains(this.apiCus));
        }
        if (Objects.nonNull(this.apiCnlLst)) {
            queryBuilder.and(qCaseInfo.apiChannelList.contains(this.apiCnlLst));
        }
        if (Objects.nonNull(custTag)) {
            queryBuilder.and(qCaseInfo.userTags.any().description.contains(this.custTag));
        }
        //是否特殊客户
        if (Objects.nonNull(this.isSpecialCustomer)) {
            //是特殊客户
            if (this.isSpecialCustomer.equals("0")) {
                queryBuilder.and(qCaseInfo.orderType.in("A","B","G"));
            } else {
                queryBuilder.and(qCaseInfo.orderType.in("C","D","E","F"));
            }
        }
        if (Objects.nonNull(tenantCode)){
            queryBuilder.and(qCaseInfo.tenantCode.eq(tenantCode));
        }
        return queryBuilder;
    }
}

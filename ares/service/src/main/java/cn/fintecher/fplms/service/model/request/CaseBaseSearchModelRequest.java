package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.CaseStatus;
import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.web.BaseSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 案件查找的Request
 * @Date 2019/3/19
 */
@Data
public class CaseBaseSearchModelRequest extends BaseSearchRequest {

    public static final int OVER_DUE = 37;
    private List<Long> caseIds;

    @ApiModelProperty(value = "机构ID")
    private Long principalId;

    @ApiModelProperty(value = "案件编号")
    private String caseNumber;

    @ApiModelProperty(value = "批次号")
    private String batchNumber;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "手机号码")
    private String mobileNo;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "逾期开始时间")
    private Date overdueStart;

    @ApiModelProperty(value = "逾期结束时间")
    private Date overdueEnd;

    @ApiModelProperty(value = "催收员姓名")
    private String collectorRealName;

    @ApiModelProperty(value = "最大欠款金额")
    private BigDecimal overdueAmountMax;

    @ApiModelProperty(value = "最小欠款金额")
    private BigDecimal overdueAmountMin;

    @ApiModelProperty(value = "逾期阶段")
    private String overduePeriod;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDaysMin;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "案件类型")
    private CaseType caseType;

    @ApiModelProperty(value = "案件状态")
    private CaseStatus collectionStatus;

    @ApiModelProperty(value = "产品类型")
    private String productCategory;

    @ApiModelProperty(value = "产品名称")
    private String productName;

    @ApiModelProperty(value = "地区")
    private Long area;

    @ApiModelProperty("案件标签")
    private String[] labelName;

    @ApiModelProperty(notes = "跟进时间最小")
    private Date followUpTimeMin;

    @ApiModelProperty(notes = "跟进时间最大")
    private Date followUpTimeMax;

    @ApiModelProperty(value = "最大案件金额")
    private BigDecimal caseMoneyMax;

    @ApiModelProperty(value = "最小案件金额")
    private BigDecimal caseMoneyMin;

    @ApiModelProperty(value = "永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "放款日期")
    private Date loanDateMax;

    @ApiModelProperty(value = "放款日期")
    private Date loanDateMin;

    @ApiModelProperty(notes = "业务团队名称")
    private String partnerName;

    @ApiModelProperty(notes = "贷款银行名称")
    private String bankName;

    @ApiModelProperty(value = "机构ID")
    private String deptId;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        if (Objects.nonNull(this.caseIds) && !this.caseIds.isEmpty()) {
            builder.and(qCaseInfo.id.in(this.caseIds));
        }
        if (StringUtils.isNotBlank(this.caseNumber)) {
            builder.and(qCaseInfo.caseNumber.eq(this.caseNumber));
        }
        if (StringUtils.isNotBlank(this.batchNumber)) {
            builder.and(qCaseInfo.batchNumber.eq(this.batchNumber));
        }
        if (StringUtils.isNotBlank(this.personalName)) {
        }
        if (StringUtils.isNotBlank(this.mobileNo)) {
        }
        if (StringUtils.isNotBlank(this.idCard)) {
        }
        if (Objects.nonNull(this.overdueAmountMax)) {
        }
        if (this.overdueAmountMin != null) {
        }
        if (Objects.nonNull(this.caseMoneyMax)) {
        }
        if (this.caseMoneyMin != null) {
        }
        if (Objects.nonNull(this.overduePeriod)) {
           try {
               String[] a = this.overduePeriod.split("N");
               Integer.parseInt(a[1]);
           } catch (NumberFormatException ignored) {

           }
        }
        if (Objects.nonNull(this.overdueDaysMin)) {
            builder.and(qCaseInfo.overdueDays.goe(this.overdueDaysMin));
        }
        if (Objects.nonNull(this.overdueDaysMax)) {
            builder.and(qCaseInfo.overdueDays.loe(this.overdueDaysMax));
        }
        if (StringUtils.isNotBlank(this.productCategory)) {
        }
        if (StringUtils.isNotBlank(this.productName)) {
        }
        if (Objects.nonNull(this.caseType) && Objects.nonNull(this.collectionStatus)) {

        }
        return builder;
    }
}

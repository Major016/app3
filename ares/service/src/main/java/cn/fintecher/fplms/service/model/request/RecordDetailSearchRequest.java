package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.OverdueProductType;
import cn.fintecher.fplms.common.web.BaseSearchRequest;
import cn.fintecher.fplms.entity.domain.QRecordDetailSearch;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

/**
 * @ClassName: RecordDetailSearchRequest
 * @Description:
 * @Author: xixi.wang
 * @Date: 2020/12/3 10:17
 * @Version: 1.0
 */
@Data
public class RecordDetailSearchRequest extends BaseSearchRequest {

    @ApiModelProperty("每次运行的批次号")
    private String batchNumber;

    @ApiModelProperty("账户号")
    private String caseNumber;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty("剔除渠道")
    private ChannelType eliminateChannel;

    @ApiModelProperty("客户姓名")
    private String personalName;

    @ApiModelProperty(value = "身份证号")
    private String idNumber;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(notes = "产品类型枚举")
    private OverdueProductType overdueProductType;

    @ApiModelProperty("最小应还金额")
    private BigDecimal minOverdueAmount;

    @ApiModelProperty("最大应还金额")
    private BigDecimal maxOverdueAmount;

    @ApiModelProperty(value = "最小总剩余金额")
    private BigDecimal minCaseMoney;

    @ApiModelProperty(value = "最大总剩余金额")
    private BigDecimal maxCaseMoney;

    @ApiModelProperty("最小还款日")
    private Date minPayDate;

    @ApiModelProperty("最大还款日")
    private Date maxPayDate;

    @ApiModelProperty("最小逾期期数")
    private Integer minOverduePeriod;

    @ApiModelProperty("最大逾期期数")
    private Integer maxOverduePeriod;

    @ApiModelProperty("最小生效日期")
    private Date minEffectiveDate;

    @ApiModelProperty("最大生效日期")
    private Date maxEffectiveDate;

    @ApiModelProperty("最小失效日期")
    private Date minExpirationDate;

    @ApiModelProperty("最大失效日期")
    private Date maxExpirationDate;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder builder = new BooleanBuilder();
        QRecordDetailSearch qRecordDetailSearch = QRecordDetailSearch.recordDetailSearch;
        if (StringUtils.isNotBlank(batchNumber)) {
            builder.and(qRecordDetailSearch.strategyRecordSearch.batchNumber.eq(this.batchNumber));
        }
        if (StringUtils.isNotBlank(caseNumber)) {
            builder.and(qRecordDetailSearch.caseNumber.like(this.caseNumber+"%"));
        }
        if (StringUtils.isNotBlank(principalName)) {
            builder.and(qRecordDetailSearch.principalName.like(this.principalName+"%"));
        }
        if(Objects.nonNull(eliminateChannel)){
            builder.and(qRecordDetailSearch.eliminateChannel.eq(this.eliminateChannel));
        }
        if (StringUtils.isNotBlank(personalName)) {
            builder.and(qRecordDetailSearch.personalName.like(this.personalName+"%"));
        }
        if (StringUtils.isNotBlank(idNumber)) {
            builder.and(qRecordDetailSearch.idNumber.eq(this.idNumber));
        }
        if (StringUtils.isNotBlank(mobileNo)) {
            builder.and(qRecordDetailSearch.mobileNo.eq(this.mobileNo));
        }
        if (Objects.nonNull(overdueProductType)) {
            builder.and(qRecordDetailSearch.overdueProductType.eq(this.overdueProductType));
        }
        if (Objects.nonNull(minOverdueAmount)) {
            builder.and(qRecordDetailSearch.overdueAmount.goe(this.minOverdueAmount));
        }
        if (Objects.nonNull(maxOverdueAmount)) {
            builder.and(qRecordDetailSearch.overdueAmount.loe(this.maxOverdueAmount));
        }
        if (Objects.nonNull(minPayDate)) {
            builder.and(qRecordDetailSearch.payDate.goe(this.minPayDate));
        }
        if (Objects.nonNull(maxPayDate)) {
            builder.and(qRecordDetailSearch.payDate.loe(this.maxPayDate));
        }
        if (Objects.nonNull(minOverduePeriod)) {
            builder.and(qRecordDetailSearch.overduePeriod.goe(this.minOverduePeriod));
        }
        if (Objects.nonNull(maxOverduePeriod)) {
            builder.and(qRecordDetailSearch.overduePeriod.loe(this.maxOverduePeriod));
        }
        if (Objects.nonNull(minEffectiveDate)) {
            builder.and(qRecordDetailSearch.effectiveDate.goe(this.minEffectiveDate));
        }
        if (Objects.nonNull(maxEffectiveDate)) {
            builder.and(qRecordDetailSearch.effectiveDate.loe(this.maxEffectiveDate));
        }
        if (Objects.nonNull(minExpirationDate)) {
            builder.and(qRecordDetailSearch.expirationDate.goe(this.minExpirationDate));
        }
        if (Objects.nonNull(maxExpirationDate)) {
            builder.and(qRecordDetailSearch.expirationDate.loe(this.maxExpirationDate));
        }
        return builder;
    }
}

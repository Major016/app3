package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ChannelType;
import cn.fintecher.fplms.common.enums.OverdueProductType;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QRecordDetailSearch;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Data
public class EliminateStrateRequest extends BaseCommonSearchRequest {
    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("账户号")
    private String caseNumber;

    @ApiModelProperty(notes = "客户号")
    private String personalNo;

    @ApiModelProperty("客户姓名")
    private String personalName;

    @ApiModelProperty("剔除渠道")
    @Enumerated(EnumType.STRING)
    private ChannelType eliminateChannel;

    @ApiModelProperty(value = "身份证号")
    private String idNumber;

    @ApiModelProperty("逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(notes = "产品类型枚举")
    @Enumerated(EnumType.STRING)
    private OverdueProductType overdueProductType;

    @ApiModelProperty("应还金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty(value = "总剩余金额")
    private BigDecimal caseMoney;

    @ApiModelProperty("还款日")
    private Date payDate;

    @ApiModelProperty("生效日期")
    private Date effectiveDate;

    @ApiModelProperty("失效日期")
    private Date expirationDate;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QRecordDetailSearch qRecordDetailSearch = QRecordDetailSearch.recordDetailSearch;
        if (Objects.nonNull(id)) {
            booleanBuilder.and(qRecordDetailSearch.strategyRecordSearch.id.eq(id));
        }
        if (Objects.nonNull(caseNumber)) {
            booleanBuilder.and(qRecordDetailSearch.caseNumber.startsWith(caseNumber));
        }
        if (Objects.nonNull(personalName)) {
            booleanBuilder.and(qRecordDetailSearch.personalName.startsWith(personalName));
        }
        if (Objects.nonNull(eliminateChannel)) {
            booleanBuilder.and(qRecordDetailSearch.eliminateChannel.eq(eliminateChannel));
        }
        if (Objects.nonNull(idNumber)) {
            booleanBuilder.and(qRecordDetailSearch.idNumber.startsWith(idNumber));
        }
        if (Objects.nonNull(overduePeriod)) {
            booleanBuilder.and(qRecordDetailSearch.overduePeriod.eq(overduePeriod));
        }
        if (Objects.nonNull(mobileNo)) {
            booleanBuilder.and(qRecordDetailSearch.mobileNo.startsWith(mobileNo));
        }
        if (Objects.nonNull(overdueProductType)) {
            booleanBuilder.and(qRecordDetailSearch.overdueProductType.eq(overdueProductType));
        }
        if (Objects.nonNull(overdueAmount)) {
            booleanBuilder.and(qRecordDetailSearch.overdueAmount.eq(overdueAmount));
        }
        if (Objects.nonNull(caseMoney)) {
            booleanBuilder.and(qRecordDetailSearch.caseMoney.eq(caseMoney));
        }
        if (Objects.nonNull(payDate)) {
            booleanBuilder.and(qRecordDetailSearch.payDate.eq(payDate));
        }
        if (Objects.nonNull(effectiveDate)) {
            booleanBuilder.and(qRecordDetailSearch.effectiveDate.eq(effectiveDate));
        }
        if (Objects.nonNull(expirationDate)) {
            booleanBuilder.and(qRecordDetailSearch.expirationDate.eq(expirationDate));
        }
        return booleanBuilder;
    }
}

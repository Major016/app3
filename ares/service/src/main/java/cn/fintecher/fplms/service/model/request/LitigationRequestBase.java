package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.AssistType;
import cn.fintecher.fplms.entity.domain.QCaseAssist;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * @Author: lei.huang
 * @Date: 2018/9/28 16:40
 * @Description:
 */
@Data
public class LitigationRequestBase extends BaseCommonCaseAssistRequest {

    @ApiModelProperty(value = "欠款金额起")
    private BigDecimal overdueAmountStart;

    @ApiModelProperty(value = "欠款金额止")
    private BigDecimal overdueAmountEnd;

    @ApiModelProperty("逾期天数起")
    private Integer overdueDaysStart;

    @ApiModelProperty("逾期天数止")
    private Integer overdueDaysEnd;

    @ApiModelProperty("案件ids")
    private List<Long> caseIds;

    public BooleanBuilder generateQuery() {
        BooleanBuilder booleanBuilder = generateQueryBuilder();
        QCaseAssist caseAssist = QCaseAssist.caseAssist;
        if (Objects.nonNull(overdueAmountStart)) {
            booleanBuilder.and(caseAssist.overdueAmount.gt(overdueAmountStart.doubleValue()));
        }
        if (Objects.nonNull(overdueAmountEnd)) {
            booleanBuilder.and(caseAssist.overdueAmount.lt(overdueAmountEnd.doubleValue()));
        }
        if (Objects.nonNull(overdueDaysStart)) {
            booleanBuilder.and(caseAssist.overdueDays.gt(overdueDaysStart));
        }
        if (Objects.nonNull(overdueDaysEnd)) {
            booleanBuilder.and(caseAssist.overdueDays.lt(overdueDaysEnd));
        }
        if (Objects.nonNull(this.caseIds)) {
            booleanBuilder.and(caseAssist.caseInfoRecord.caseInfo.id.in(caseIds));
        }
        booleanBuilder.and(caseAssist.assistType.eq(AssistType.LAWER_OUT));
        booleanBuilder.and(caseAssist.assistCollector.isNull());
        booleanBuilder.and(caseAssist.departId.isNull());
        return booleanBuilder;
    }
}

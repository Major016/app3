package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.TriggerAction;
import cn.fintecher.fplms.common.web.BaseSearchRequest;
import cn.fintecher.fplms.entity.domain.QTurnRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

/**
 * @author
 */
@ApiModel("案件流转记录")
@Data
public class TurnRecordRequest extends BaseSearchRequest {

    @ApiModelProperty("案件编号")
    @NotNull(message = "{case.number.required}")
    private String caseNumber;

    @ApiModelProperty("流转时间起")
    private Date caseTurnTimeStart;

    @ApiModelProperty("流转时间止")
    private Date caseTurnTimeEnd;

    @ApiModelProperty(value = "逾期期数")
    private String overduePeriod;

    @ApiModelProperty("案件类型")
    private CaseType caseType;

    @ApiModelProperty("触发动作")
    private TriggerAction triggerAction;

    @ApiModelProperty("催收员或受托方名称")
    private String name;

    @ApiModelProperty("操作人")
    private String operatorRealName;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        queryBuilder.and(QTurnRecord.turnRecord.caseNumber.eq(caseNumber));
        if (Objects.nonNull(caseTurnTimeStart)) {
            queryBuilder.and(QTurnRecord.turnRecord.caseTurnTime.after(caseTurnTimeStart));
        }
        if (Objects.nonNull(caseTurnTimeEnd)) {
            queryBuilder.and(QTurnRecord.turnRecord.caseTurnTime.after(caseTurnTimeEnd));
        }
        if (Objects.nonNull(overduePeriod)) {
            queryBuilder.and(QTurnRecord.turnRecord.overduePeriod.eq(overduePeriod));
        }
        if (Objects.nonNull(triggerAction)) {
            queryBuilder.and(QTurnRecord.turnRecord.triggerAction.eq(triggerAction));
        }
        if (Objects.nonNull(caseType)) {
            queryBuilder.and(QTurnRecord.turnRecord.caseType.eq(caseType));
        }
        if (Objects.nonNull(name)) {
            queryBuilder.and(QTurnRecord.turnRecord.name.startsWith(name));
        }
        if (Objects.nonNull(operatorRealName)) {
            queryBuilder.and(QTurnRecord.turnRecord.operatorRealName.startsWith(operatorRealName));
        }
        return queryBuilder;
    }
}

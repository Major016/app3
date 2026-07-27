package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseTurnRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

/**
 * Created by liang on 2020/11/28.
 */
@Data
public class CaseHistoryTrackQueryRequest extends BaseCommonSearchRequest {

    @ApiModelProperty("账户号")
    @NotNull(message = "{caseNumber.is.required}")
    private String caseNumber;

    @ApiModelProperty(notes = "分案类型")
    private TurnType turnType;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty(value = "分案时间-最小值")
    private Date distributeDateMin;

    @ApiModelProperty(value = "分案时间-最大值")
    private Date distributeDateMax;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder queryBuilder = new BooleanBuilder();
        QCaseTurnRecord qCaseTurnRecord = QCaseTurnRecord.caseTurnRecord;
        queryBuilder.and(qCaseTurnRecord.caseNumber.eq(this.caseNumber));
        if (Objects.nonNull(this.turnType)) {
            queryBuilder.and(qCaseTurnRecord.turnType.eq(this.turnType));
        }
        if (Objects.nonNull(this.distributeDateMax)) {
            queryBuilder.and(qCaseTurnRecord.caseTurnTime.before(this.distributeDateMax));
        }
        if (Objects.nonNull(this.distributeDateMin)) {
            queryBuilder.and(qCaseTurnRecord.caseTurnTime.after(this.distributeDateMin));
        }
        return queryBuilder;
    }
}

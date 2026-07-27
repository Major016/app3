package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseTurnRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Objects;

/**
 *  @author: qijigui
 * @Date: 2018-11-02 10:13
 * @Description:
 */
@Data
public class CaseTurnRecordRequestBase extends BaseCommonSearchRequest {

    public static final int OVER_DUE = 37;
    @ApiModelProperty("案件Id")
    @NotNull(message = "{id.is.required}")
    private Long caseId;

    @ApiModelProperty(notes = "逾期阶段")
    private Integer overduePeriod;

    @ApiModelProperty(notes = "流转方式")
    private TurnType turnType;

    @Override
    public BooleanBuilder generateQueryBuilder() {

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseTurnRecord qCaseTurnRecord = QCaseTurnRecord.caseTurnRecord;

        if (Objects.nonNull(turnType)) {
            booleanBuilder.and(qCaseTurnRecord.turnType.eq(turnType));
        }
        return booleanBuilder;

    }
}

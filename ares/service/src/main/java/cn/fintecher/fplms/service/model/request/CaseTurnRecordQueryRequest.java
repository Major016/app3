package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.entity.domain.QCaseTurnRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;
import java.util.Objects;

/**
 * 综合管理-案件流水查询
 */

@Data
public class CaseTurnRecordQueryRequest {

    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("案件属性")
    @Enumerated(EnumType.STRING)
    private TurnProperty turnProperty;

    @ApiModelProperty("操作开始时间")
    private Date createdAtStart;

    @ApiModelProperty("操作结束时间")
    private Date createdAtEnd;

    @ApiModelProperty("租户标识")
    private String tenantCode;


    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseTurnRecord qCaseTurnRecord = QCaseTurnRecord.caseTurnRecord;
        if (StringUtils.isNotBlank(caseNumber)) {
            booleanBuilder.and(qCaseTurnRecord.caseNumber.eq(this.caseNumber));
        }
        if (Objects.nonNull(turnProperty)) {
            booleanBuilder.and(qCaseTurnRecord.turnProperty.eq(turnProperty));
        }
        if (Objects.nonNull(createdAtStart)) {
            booleanBuilder.and(qCaseTurnRecord.createdAt.after(createdAtStart));
        }
        if (Objects.nonNull(createdAtEnd)) {
            booleanBuilder.and(qCaseTurnRecord.createdAt.before(createdAtEnd));
        }

        return booleanBuilder;
    }

}

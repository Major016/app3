package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TurnSource;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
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
 *  @author
 */
@Data
public class CaseTurnRecordQueryRequestBase extends BaseCommonSearchRequest {

    @ApiModelProperty(notes = "申请号")
    private String caseNumber;

    @ApiModelProperty(notes = "案件类型")
    @Enumerated(EnumType.STRING)
    private TurnSource turnSource;

    @ApiModelProperty(notes = "流转方式")
    @Enumerated(EnumType.STRING)
    private TurnType turnType;

    @ApiModelProperty(notes = "案件流转时间最小")
    private Date caseTurnTimeMin;

    @ApiModelProperty(notes = "案件流转时间最大")
    private Date caseTurnTimeMax;

    @ApiModelProperty("上一个催收员姓名")
    private String lastCollectorName;

    @ApiModelProperty("催收员姓名")
    private String currentCollectorName;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseTurnRecord qCaseTurnRecord = QCaseTurnRecord.caseTurnRecord;
        if (StringUtils.isNotEmpty(this.caseNumber)) {
            booleanBuilder.and(qCaseTurnRecord.caseNumber.in(splitValue(this.caseNumber)));
        }

        if (Objects.nonNull(this.turnType)) {
            booleanBuilder.and(qCaseTurnRecord.turnType.eq(this.turnType));
        }
        if (Objects.nonNull(this.turnType)) {
            booleanBuilder.and(qCaseTurnRecord.turnType.eq(this.turnType));
        }
        if (Objects.nonNull(this.caseTurnTimeMax)) {
            booleanBuilder.and(qCaseTurnRecord.caseTurnTime.loe(this.caseTurnTimeMax));
        }
        if (Objects.nonNull(this.caseTurnTimeMin)) {
            booleanBuilder.and(qCaseTurnRecord.caseTurnTime.goe(this.caseTurnTimeMin));
        }

        if (StringUtils.isNotEmpty(this.currentCollectorName)) {
            booleanBuilder.and(qCaseTurnRecord.currentCollectorName.eq(this.currentCollectorName));
        }
        return booleanBuilder;
    }
}

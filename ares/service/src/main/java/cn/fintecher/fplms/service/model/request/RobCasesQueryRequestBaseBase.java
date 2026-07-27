package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Objects;

/**
 * @author
 */
@Data
public class RobCasesQueryRequestBaseBase extends BaseCommonCaseBaseSearchRequest {

    @ApiModelProperty("永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

    @ApiModelProperty("行动代码")
    private FollowupBack followupBack;

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder boolQueryBuilder = generateQueryBuilder();
        //boolQueryBuilder.and(QCaseInfoRecord.caseInfoRecord.isRobShare.eq(CommonState.ENABLED));
        if (Objects.nonNull(this.currentCollectorRealName)) {
            boolQueryBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorRealName.eq(this.currentCollectorRealName));
        }
        if (Objects.nonNull(this.turnSource)) {
//            boolQueryBuilder.and(QCaseInfoRecord.caseInfoRecord.turnSource.eq(this.turnSource));
        }
        return boolQueryBuilder;
    }
}

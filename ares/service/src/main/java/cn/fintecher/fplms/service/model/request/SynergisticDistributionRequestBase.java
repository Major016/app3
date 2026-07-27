package cn.fintecher.fplms.service.model.request;


import cn.fintecher.fplms.common.enums.AssistType;
import cn.fintecher.fplms.entity.domain.QCaseAssist;
import com.querydsl.core.BooleanBuilder;
import lombok.Data;

/**
 * @Author: lei.huang
 * @Date: 2018/9/29 19:25
 * @Description:
 */
@Data
public class SynergisticDistributionRequestBase extends BaseCommonCaseAssistRequest {

    public BooleanBuilder generateQuery() {
        BooleanBuilder booleanBuilder = generateQueryBuilder();
        QCaseAssist caseAssist = QCaseAssist.caseAssist;
        booleanBuilder.and(caseAssist.assistType.eq(AssistType.LAWER));
        booleanBuilder.and(caseAssist.assistCollector.isNull());
        booleanBuilder.and(caseAssist.departId.isNull());
        return booleanBuilder;
    }
}

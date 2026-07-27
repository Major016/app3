package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import lombok.Data;

import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 电催案件管理结清案件池查询Request
 * @Date 2018/9/27
 */
@Data
public class TelSettleCasePoolRequestBaseBase extends BaseCommonAllCaseBaseSearchRequest {

    private RuleCategory ruleCategory;

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {

        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 电催结清案件
        // queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.eq(CollectionStatus.INNER_PAYOFF));
        //催收方式为电催
        if (Objects.nonNull(ruleCategory)) {
            queryBuilder.and(QCaseInfo.caseInfo.ruleCategory.eq(this.ruleCategory));
        } else {
            queryBuilder.and(QCaseInfo.caseInfo.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST, RuleCategory.AI));
        }
        //催收状态为入催
        queryBuilder.and(QCaseInfo.caseInfo.collectionStatus.eq("出催"));
        //过滤停催
        queryBuilder.and(QCaseInfo.caseInfo.stopCollectionStatus.isNull().or(QCaseInfo.caseInfo.stopCollectionStatus.eq("NO")));
        return queryBuilder;
    }
}

package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import lombok.Data;

import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 电催团队案件查询Request
 * @Date 2018/9/26
 */
@Data
public class TelAllCasePoolRequestBaseBase extends BaseCommonAllCaseBaseSearchRequest {

    private RuleCategory ruleCategory;

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 电催团队案件池查询催收中的和停催的案件
        //queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.in(CollectionStatus.INNER_COLLECTING, CollectionStatus.INNER_PAUSE));
        //催收方式为电催
        if (Objects.nonNull(ruleCategory)) {
            queryBuilder.and(QCaseInfo.caseInfo.ruleCategory.eq(this.ruleCategory));
        } else {
            queryBuilder.and(QCaseInfo.caseInfo.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST, RuleCategory.AI).or(QCaseInfo.caseInfo.ruleCode.isNull()));
        }
        //过滤停催
        queryBuilder.and(QCaseInfo.caseInfo.stopCollectionStatus.eq("NO"));
        return queryBuilder;
    }

    public BooleanBuilder generateCaseSearchForUrgingBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        //催收方式为电催
        if (Objects.nonNull(ruleCategory)) {
            queryBuilder.and(QCaseInfo.caseInfo.ruleCategory.eq(this.ruleCategory));
        } else {
            queryBuilder.and(QCaseInfo.caseInfo.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST, RuleCategory.AI).or(QCaseInfo.caseInfo.ruleCode.isNull()));
        }
        return queryBuilder;
    }
}

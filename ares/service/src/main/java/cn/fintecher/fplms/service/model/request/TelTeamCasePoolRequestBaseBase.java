package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 电催团队案件查询Request
 * @Date 2018/9/26
 */
@Data
public class TelTeamCasePoolRequestBaseBase extends BaseCommonCaseBaseSearchRequest {

    private RuleCategory ruleCategory;

    @ApiModelProperty(value = "催收达成 N-未完成 Y-已完成")
    private String collectionAchieve;

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 电催团队案件池查询催收中的和停催的案件
        //催收方式为电催
        if (Objects.nonNull(ruleCategory)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.ruleCategory.eq(this.ruleCategory));
        } else {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST, RuleCategory.AI));
        }
        //催收状态为入催
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.caseInfo.collectionStatus.eq("入催"));
        //停催状为NO
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.caseInfo.stopCollectionStatus.eq("NO"));
        return queryBuilder;
    }

    public BooleanBuilder generateCaseSearchForUrgingBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 电催团队案件池查询催收中的和停催的案件
        //催收方式为电催
        if (Objects.nonNull(ruleCategory)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.ruleCategory.eq(this.ruleCategory));
        } else {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.ruleCategory.in(RuleCategory.TEL, RuleCategory.FORECAST, RuleCategory.AI));
        }
        //催收状态为入催
        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.caseInfo.collectionStatus.eq("入催"));

        return queryBuilder;
    }
}

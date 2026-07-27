package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.common.enums.TurnSource;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.Objects;

/**
 * @Author: chengyuanbo
 * @Description: 法务案件管理结清案件池查询Request
 * @Date 2020/3/9
 */
@Data
public class LegalSettleCasePoolRequestBase extends BaseCommonCaseBaseSearchRequest {

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {

        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 电催结清案件
       // queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.eq(CollectionStatus.INNER_PAYOFF));
//        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionType.eq(DepartmentType.LEGAL));
        return queryBuilder;
    }
}

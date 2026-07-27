package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import lombok.Data;

/**
 * @Author: SunHao
 * @Description: 外访团队案件查询Request
 * @Date 2018/9/27
 */

@Data
public class VisitTeamCasePoolRequestBaseBase extends BaseCommonCaseBaseSearchRequest {

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
      //  queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.eq(CollectionStatus.INNER_COLLECTING));
//        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionType.eq(DepartmentType.VISIT));
        return queryBuilder;
    }
}

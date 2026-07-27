package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import lombok.Data;

/**
 * @Author: SunHao
 * @Description: 外访案件管理的回收案件查询Request
 * @Date 2018/9/28
 */

@Data
public class VisitRecoverCasePoolRequestBaseBase extends BaseCommonCaseBaseSearchRequest {
    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 外访回收
        //queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.eq(CollectionStatus.INNER_RETURN));
//        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionType.eq(DepartmentType.VISIT));
        return queryBuilder;
    }
}

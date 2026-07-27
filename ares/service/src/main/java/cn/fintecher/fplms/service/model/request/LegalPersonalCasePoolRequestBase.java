package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import lombok.Data;

/**
 * @Author: chengyaunbo
 * @Description: 诉讼个人案件池的查询Request
 * @Date 2020/03/09
 */
@Data
public class LegalPersonalCasePoolRequestBase extends BaseCommonCaseBaseSearchRequest {

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 诉讼个人案件
       // queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.in(CollectionStatus.INNER_COLLECTING, CollectionStatus.INNER_PAUSE));
//        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionType.eq(DepartmentType.LEGAL));
        return queryBuilder;
    }
}

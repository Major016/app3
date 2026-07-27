package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import lombok.Data;

/**
 * @Author: chengyuanbo
 * @Description: 法务团队案件查询Request
 * @Date 2020/3/9
 */
@Data
public class LegalTeamCasePoolRequestBase extends BaseCommonCaseBaseSearchRequest {

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 法催
        //queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.in(CollectionStatus.INNER_COLLECTING, CollectionStatus.INNER_PAUSE));
//        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionType.eq(DepartmentType.LEGAL));
        return queryBuilder;
    }
}

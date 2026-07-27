package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.QCaseInfo;
import com.querydsl.core.BooleanBuilder;
import lombok.Data;

/**
 * @Author: jian.li
 * @Description: 电催团队案件查询Request
 * @Date 2018/9/26
 */
@Data
public class TelStopCasePoolRequestBaseBase extends BaseCommonAllCaseBaseSearchRequest {

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 电催团队案件池查询催收中的和停催的案件
        queryBuilder.and(QCaseInfo.caseInfo.stopCollectionStatus.eq("YES"));
        return queryBuilder;
    }
}

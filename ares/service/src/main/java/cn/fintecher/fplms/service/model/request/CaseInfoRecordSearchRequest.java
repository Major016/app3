package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import lombok.Data;

import java.util.List;

/**
 * @Author: chengyuanbo
 * @Description: 分配案件查找的Request
 * @Date 2019/3/19
 */
@Data
public class CaseInfoRecordSearchRequest extends BaseCommonCaseBaseSearchRequest {

    private List<Long> caseIds;

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        return  generateQueryBuilder();
    }
}

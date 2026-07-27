package cn.fintecher.fplms.service.model.request;

import com.querydsl.core.BooleanBuilder;
import lombok.Data;

/**
 * @Author: qijigui
 * @CreateDate: 2019/3/14 16:40
 * @Description:
 */
@Data
public class SmartCollectionRequestBaseBase extends BaseCommonCaseBaseSearchRequest {

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        return generateQueryBuilder();
    }
}

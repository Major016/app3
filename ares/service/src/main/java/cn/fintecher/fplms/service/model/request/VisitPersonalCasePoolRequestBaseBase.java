package cn.fintecher.fplms.service.model.request;


import cn.fintecher.fplms.common.enums.CollectionStatus;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.enums.FollowupBack;
import cn.fintecher.fplms.entity.domain.QCaseInfoRecord;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * @Author: SunHao
 * @Description:
 * @Date 2018/9/27
 */
@Data
public class VisitPersonalCasePoolRequestBaseBase extends BaseCommonCaseBaseSearchRequest {

    @ApiModelProperty(value = "催收反馈")
    private FollowupBack followupBack;

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder queryBuilder = generateQueryBuilder();
       // queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.eq(CollectionStatus.INNER_COLLECTING));
//        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionType.eq(DepartmentType.VISIT));
        return queryBuilder;
    }
}

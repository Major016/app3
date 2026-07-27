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
 * @Author: SunHao
 * @Description: 外访案件管理结清案件池查询Request
 * @Date 2018/9/28
 */

@Data
public class VisitSettleCasePoolRequestBaseBase extends BaseCommonCaseBaseSearchRequest {
    @ApiModelProperty(value = "永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "催收反馈")
    private FollowupBack followupBack;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

    @ApiModelProperty(value = "案件记录流入时间")
    private Date recordFollowInTimeMax;

    @ApiModelProperty(value = "案件记录流入时间")
    private Date recordFollowInTimeMin;

    @ApiModelProperty(value = "案件分配时间")
    private Date distributeTimeMax;

    @ApiModelProperty(value = "案件分配时间")
    private Date distributeTimeMin;

    @ApiModelProperty(value = "最新跟进时间")
    private Date followupTimeMax;

    @ApiModelProperty(value = "最新跟进时间")
    private Date followupTimeMin;


    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {

        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 电催结清案件
        //queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.eq(CollectionStatus.INNER_PAYOFF));
//        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionType.eq(DepartmentType.VISIT));

        if (Objects.nonNull(this.currentCollectorRealName)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorRealName.eq(this.currentCollectorRealName));
        }
        if (Objects.nonNull(this.turnSource)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.turnSource.eq(this.turnSource));
        }
//        if (Objects.nonNull(this.recordFollowInTimeMax)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.followInTime.loe(this.recordFollowInTimeMax));
//        }
//        if (Objects.nonNull(this.recordFollowInTimeMin)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.followInTime.goe(this.recordFollowInTimeMin));
//        }
        if (Objects.nonNull(this.distributeTimeMax)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.distributeTime.loe(this.distributeTimeMax));
        }
        if (Objects.nonNull(this.distributeTimeMin)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.distributeTime.goe(this.distributeTimeMin));
        }
//        if (Objects.nonNull(this.followupTimeMax)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.followupTime.loe(this.followupTimeMax));
//        }
//        if (Objects.nonNull(this.followupTimeMin)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.followupTime.goe(this.followupTimeMin));
//        }

        return queryBuilder;
    }
}

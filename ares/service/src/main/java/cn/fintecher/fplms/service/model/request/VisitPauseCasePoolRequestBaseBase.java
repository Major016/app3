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
 * @Description: 外访案件管理的暂停催收案件查询Request
 * @Date 2018/9/28
 */
@Data
public class VisitPauseCasePoolRequestBaseBase extends BaseCommonCaseBaseSearchRequest {
    @ApiModelProperty(value = "永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "催收反馈")
    private FollowupBack followupBack;

    @ApiModelProperty(value = "流转来源")
    private TurnSource turnSource;

    @ApiModelProperty(value = "案件分配时间")
    private Date distributeTimeMax;

    @ApiModelProperty(value = "案件分配时间")
    private Date distributeTimeMin;

    @ApiModelProperty(value = "最新跟进时间")
    private Date followupTimeMax;

    @ApiModelProperty(value = "最新跟进时间")
    private Date followupTimeMin;

    @ApiModelProperty(value = "停催时间")
    private Date pauseTimeMax;

    @ApiModelProperty(value = "停催时间")
    private Date pauseTimeMin;

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {

        BooleanBuilder queryBuilder = generateQueryBuilder();
        // 外访个人案件
        //queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionStatus.eq(CollectionStatus.INNER_PAUSE));
//        queryBuilder.and(QCaseInfoRecord.caseInfoRecord.collectionType.eq(DepartmentType.VISIT));

        if (Objects.nonNull(this.currentCollectorRealName)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorRealName.eq(this.currentCollectorRealName));
        }
        if (Objects.nonNull(this.turnSource)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.turnSource.eq(this.turnSource));
        }
        if (Objects.nonNull(this.distributeTimeMax)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.distributeTime.before(this.distributeTimeMax));
        }
        if (Objects.nonNull(this.distributeTimeMin)) {
            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.distributeTime.after(this.distributeTimeMin));
        }
//        if (Objects.nonNull(this.followupTimeMax)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.followupTime.before(this.followupTimeMax));
//        }
//        if (Objects.nonNull(this.followupTimeMin)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.followupTime.after(this.followupTimeMin));
//        }
//        if (Objects.nonNull(this.pauseTimeMax)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.pauseTime.after(this.pauseTimeMax));
//        }
//        if (Objects.nonNull(this.pauseTimeMin)) {
//            queryBuilder.and(QCaseInfoRecord.caseInfoRecord.pauseTime.after(this.pauseTimeMin));
//        }
        return queryBuilder;
    }
}

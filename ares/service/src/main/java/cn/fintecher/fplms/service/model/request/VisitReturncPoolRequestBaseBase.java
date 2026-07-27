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
 * @Description: 外访案件管理归C案件池Request
 * @Date 2018/9/28
 */

@Data
public class VisitReturncPoolRequestBaseBase extends BaseCommonCaseBaseSearchRequest {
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

    @ApiModelProperty("最近还款日最小")
    private Date latelyPayDateMin;

    @ApiModelProperty("最近还款日最大")
    private Date latelyPayDateMax;

    @Override
    public BooleanBuilder generateCaseSearchQueryBuilder() {
        BooleanBuilder builder =  generateQueryBuilder();
        QCaseInfoRecord qCaseInfoRecord = QCaseInfoRecord.caseInfoRecord;
        // 电催归C
     //   builder.and(qCaseInfoRecord.collectionStatus.eq(CollectionStatus.INNER_BANKC));
//        builder.and(qCaseInfoRecord.collectionType.eq(DepartmentType.VISIT));

        if (Objects.nonNull(this.currentCollectorRealName)) {
            builder.and(qCaseInfoRecord.currentCollectorRealName.eq(this.currentCollectorRealName));
        }
        if (Objects.nonNull(this.turnSource)) {
//            builder.and(qCaseInfoRecord.turnSource.eq(this.turnSource));
        }
//        if (Objects.nonNull(this.recordFollowInTimeMax)) {
//            builder.and(qCaseInfoRecord.followInTime.loe(this.recordFollowInTimeMax));
//        }
//        if (Objects.nonNull(this.recordFollowInTimeMin)) {
//            builder.and(qCaseInfoRecord.followInTime.goe(this.recordFollowInTimeMin));
//        }
        if (Objects.nonNull(this.distributeTimeMax)) {
            builder.and(qCaseInfoRecord.distributeTime.loe(this.distributeTimeMax));
        }
        if (Objects.nonNull(this.distributeTimeMin)) {
            builder.and(qCaseInfoRecord.distributeTime.goe(this.distributeTimeMin));
        }
//        if (Objects.nonNull(this.followupTimeMax)) {
//            builder.and(qCaseInfoRecord.followupTime.loe(this.followupTimeMax));
//        }
//        if (Objects.nonNull(this.followupTimeMin)) {
//            builder.and(qCaseInfoRecord.followupTime.goe(this.followupTimeMin));
//        }
        if (Objects.nonNull(this.latelyPayDateMax)) {
//            builder.and(qCaseInfoRecord.caseInfo.latelyPayDate.loe(this.latelyPayDateMax));
        }
        if (Objects.nonNull(this.latelyPayDateMin)) {
//            builder.and(qCaseInfoRecord.caseInfo.latelyPayDate.goe(this.latelyPayDateMin));
        }
        return builder;
    }
}

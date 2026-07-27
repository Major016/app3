package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.web.BaseCommonSearchRequest;
import cn.fintecher.fplms.entity.domain.QCaseApplyRecord;
import cn.fintecher.fplms.entity.domain.QCaseApplyRecordHistory;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @Author: jian.li
 * @Description: 执行页的申请历史
 * @Date 2018/10/24
 */
@Data
public class CaseApplyHistoryRequestBase extends BaseCommonSearchRequest {

    @ApiModelProperty(value = "案件ID")
    private Long caseId;

    @ApiModelProperty("案件编号")
    private String caseNumber;

    @ApiModelProperty(value = "申请类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "审核状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "申请人真实姓名")
    private String applyRealName;

    @ApiModelProperty(value = "审批人姓名")
    private String approvalRealName;


    @Override
    public BooleanBuilder generateQueryBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseApplyRecordHistory qCaseApplyRecordHistory = QCaseApplyRecordHistory.caseApplyRecordHistory;
        if (Objects.nonNull(this.caseId)) {
        }
        if (StringUtils.isNotBlank(this.caseNumber)) {
        }
        if (Objects.nonNull(this.applyCategory)) {
            booleanBuilder.and(qCaseApplyRecordHistory.applyCategory.eq(this.applyCategory));
        }
        if (Objects.nonNull(this.applyStatus)) {
            booleanBuilder.and(qCaseApplyRecordHistory.applyStatus.eq(this.applyStatus));
        }
        if (StringUtils.isNotBlank(this.applyRealName)) {
            booleanBuilder.and(qCaseApplyRecordHistory.applyRealName.contains(this.applyRealName));
        }
        if (StringUtils.isNotBlank(this.approvalRealName)) {
            booleanBuilder.and(qCaseApplyRecordHistory.approvalRealName.contains(this.approvalRealName));
        }
        return booleanBuilder;
    }

    public BooleanBuilder generateRecordBuilder() {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QCaseApplyRecord qCaseApplyRecord = QCaseApplyRecord.caseApplyRecord;
        if (Objects.nonNull(this.caseId)) {
        }
        if (StringUtils.isNotBlank(this.caseNumber)) {
        }
        if (Objects.nonNull(this.applyCategory)) {
            booleanBuilder.and(qCaseApplyRecord.applyCategory.eq(this.applyCategory));
        }
        if (Objects.nonNull(this.applyStatus)) {
            booleanBuilder.and(qCaseApplyRecord.applyStatus.eq(this.applyStatus));
        }
        if (StringUtils.isNotBlank(this.applyRealName)) {
            booleanBuilder.and(qCaseApplyRecord.applyRealName.contains(this.applyRealName));
        }
        if (StringUtils.isNotBlank(this.approvalRealName)) {
        }
        return booleanBuilder;
    }
}

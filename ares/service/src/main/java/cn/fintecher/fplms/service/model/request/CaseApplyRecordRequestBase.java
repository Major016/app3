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

import java.util.Date;
import java.util.Objects;

/**
 * @Author: qijigui
 * @Date: 2018-10-10 20:20
 * @Description:
 */
@Data
public class CaseApplyRecordRequestBase extends BaseCommonSearchRequest {

    @ApiModelProperty(value = "关联ID")
    private String relationId;

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("批次号")
    private String batchNumber;

    @ApiModelProperty("客户姓名")
    private String personalName;

    @ApiModelProperty("申请类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty("审核状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty("申请人")
    private String applyRealName;

    @ApiModelProperty("审核人")
    private String checkRealName;

    @ApiModelProperty("申请时间开始")
    private Date applyTimeStart;

    @ApiModelProperty("申请时间开始")
    private Date applyTimeEnd;

    @ApiModelProperty("查询类型 \n" +
            "1：所有\n" +
            "2：我的申请\n" +
            "3、我的审批")
    private String type;

    @ApiModelProperty("申请时间")
    private Date applyTime;

    @ApiModelProperty("申请号")
    private String applyNo;

    @Override
    public BooleanBuilder generateQueryBuilder() {
        QCaseApplyRecord qCaseApplyRecord = QCaseApplyRecord.caseApplyRecord;
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (Objects.nonNull(this.batchNumber)) {
        }
        if (StringUtils.isNotBlank(this.caseNumber)) {
            booleanBuilder.and(qCaseApplyRecord.caseNumber.eq(this.caseNumber));
        }
        if (Objects.nonNull(this.applyCategory)) {
            booleanBuilder.and(qCaseApplyRecord.applyCategory.eq(this.applyCategory));
        }
        if (Objects.nonNull(this.applyStatus)) {
            booleanBuilder.and(qCaseApplyRecord.applyStatus.eq(this.applyStatus));
        }
        if (StringUtils.isNoneBlank(this.applyRealName)) {
            booleanBuilder.and(qCaseApplyRecord.applyRealName.eq(this.applyRealName));
        }
        if (Objects.nonNull(this.applyTimeStart)) {
            booleanBuilder.and(qCaseApplyRecord.applyTime.goe(this.applyTimeStart));
        }
        if (Objects.nonNull(this.applyTimeEnd)) {
            booleanBuilder.and(qCaseApplyRecord.applyTime.loe(this.applyTimeEnd));
        }
        if (StringUtils.isNoneBlank(this.checkRealName)) {
        }
        return booleanBuilder;
    }

    public BooleanBuilder generateHistoryQueryBuilder() {
        QCaseApplyRecordHistory qCaseApplyRecordHistory = QCaseApplyRecordHistory.caseApplyRecordHistory;
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if(Objects.nonNull(this.getApplyCategory())){
            booleanBuilder.and(qCaseApplyRecordHistory.applyCategory.eq(this.getApplyCategory()));
        }
        if(Objects.nonNull(this.getApplyCategory())){
            booleanBuilder.and(qCaseApplyRecordHistory.applyCategory.eq(this.getApplyCategory()));
        }
        if(Objects.nonNull(this.getApplyRealName())){
            booleanBuilder.and(qCaseApplyRecordHistory.applyRealName.eq(this.getApplyRealName()));
        }
        if(Objects.nonNull(this.getCheckRealName())){
            booleanBuilder.and(qCaseApplyRecordHistory.approvalRealName.eq(this.getCheckRealName()));
        }
        return booleanBuilder;
    }
}

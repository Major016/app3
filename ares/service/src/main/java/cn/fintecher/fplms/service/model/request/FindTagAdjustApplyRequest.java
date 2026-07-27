package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.entity.domain.QCaseTagAdjustApply;
import cn.fintecher.fplms.entity.domain.QPersonalTagAdjustApply;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description: 查询标签调整请求参数
 * @Date: 4:05 下午 2020/11/21
 */

@Data
public class FindTagAdjustApplyRequest {
    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户Id")
    private String personalId;

    @ApiModelProperty(value = "修改人")
    private String agentName;

    @ApiModelProperty(value = "复核人员")
    private String reviewerName;

    @ApiModelProperty(value = "审批状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "申请号")
    private List<String> applyNo;

    @ApiModelProperty(value = "渠道编码")
    private String tenantCode;



    public BooleanBuilder getCaseBuilder() {
        QCaseTagAdjustApply qCaseTagAdjustApply = QCaseTagAdjustApply.caseTagAdjustApply;
        BooleanBuilder builder = new BooleanBuilder();
        if (StringUtils.isNoneBlank(this.caseNumber)) {
            if(caseNumber.trim().contains(",") && !caseNumber.trim().startsWith(",")){
                String[] split = caseNumber.split(",");
                builder.and(qCaseTagAdjustApply.caseNumber.in(split));
            }else{
                builder.and(qCaseTagAdjustApply.caseNumber.eq(this.caseNumber));
            }
        }
        if (StringUtils.isNoneBlank(this.agentName)) {
            builder.and(qCaseTagAdjustApply.agentName.like(this.agentName + "%"));
        }
        if (StringUtils.isNoneBlank(this.reviewerName)) {
            builder.and(qCaseTagAdjustApply.reviewerName.like(this.reviewerName + "%"));
        }
        if (Objects.nonNull(this.applyStatus)) {
            builder.and(qCaseTagAdjustApply.applyStatus.eq(this.applyStatus));
        }
        if (CollectionUtils.isNotEmpty(this.applyNo)) {
            if (this.applyNo.size() == 1) {
                builder.and(qCaseTagAdjustApply.applyNo.eq(this.applyNo.get(0)));
            } else {
                builder.and(qCaseTagAdjustApply.applyNo.in(this.applyNo));
            }
        }

        if(StringUtils.isNotEmpty(this.tenantCode)){
            builder.and(qCaseTagAdjustApply.tenantCode.eq(this.tenantCode));
        }
        return builder;
    }

    public BooleanBuilder getPersonalBuilder() {
        QPersonalTagAdjustApply qPersonalTagAdjustApply = QPersonalTagAdjustApply.personalTagAdjustApply;
        BooleanBuilder builder = new BooleanBuilder();
        if (Objects.nonNull(this.personalId)) {
            builder.and(qPersonalTagAdjustApply.personalId.eq(this.personalId));
        }
        if (StringUtils.isNoneBlank(this.agentName)) {
            builder.and(qPersonalTagAdjustApply.agentCode.like(this.agentName + "%"));
        }
        if (StringUtils.isNoneBlank(this.reviewerName)) {
            builder.and(qPersonalTagAdjustApply.reviewerCode.like(this.reviewerName + "%"));
        }
        if (Objects.nonNull(this.applyStatus)) {
            builder.and(qPersonalTagAdjustApply.applyStatus.eq(this.applyStatus));
        }
        return builder;
    }
}

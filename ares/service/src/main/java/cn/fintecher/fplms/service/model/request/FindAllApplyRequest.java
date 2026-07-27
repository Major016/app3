package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.entity.domain.QCaseTagTypeApply;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description: 案件类型调整申请查询请求参数
 * @Date: 2:15 下午 2020/11/21
 */

@Data
public class FindAllApplyRequest {
    @ApiModelProperty(value = "类型名称")
    private String typeName;

    @ApiModelProperty(value = "修改人")
    private String agentName;

    @ApiModelProperty(value = "复核人员")
    private String reviewerName;

    @ApiModelProperty(value = "审批状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty(value = "渠道编码")
    private String tenantCode;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    public BooleanBuilder getBuilder() {
        QCaseTagTypeApply qCaseTagTypeApply = QCaseTagTypeApply.caseTagTypeApply;
        BooleanBuilder builder = new BooleanBuilder();
        if (StringUtils.isNoneBlank(this.typeName)) {
            builder.and(qCaseTagTypeApply.typeName.like(this.typeName + "%"));
        }
        if (StringUtils.isNoneBlank(this.agentName)) {
            builder.and(qCaseTagTypeApply.agentName.like(this.agentName + "%"));
        }
        if (StringUtils.isNoneBlank(this.reviewerName)) {
            builder.and(qCaseTagTypeApply.reviewerName.like(this.reviewerName + "%"));
        }
        if (Objects.nonNull(this.applyStatus)) {
            builder.and(qCaseTagTypeApply.applyStatus.eq(this.applyStatus));
        }
        if(StringUtils.isNotEmpty(this.tenantCode)){
            builder.and(qCaseTagTypeApply.tenantCode.eq(this.tenantCode));
        }
        if(StringUtils.isNotEmpty(this.caseNumber)){
            builder.and(qCaseTagTypeApply.caseNumber.eq(this.caseNumber));
        }
        return builder;
    }
}

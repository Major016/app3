package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.TagStatus;
import cn.fintecher.fplms.entity.domain.QCaseAdjustType;
import cn.hutool.core.util.ObjectUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description: 查询调整类型请求参数
 * @Date: 2:58 下午 2020/11/20
 */

@Data
public class FindAllTypeRequest {
    @ApiModelProperty(value = "类型名称")
    private String name;

    @ApiModelProperty(value = "修改人")
    private String agentName;

    @ApiModelProperty(value = "复核人员")
    private String reviewerName;

    @ApiModelProperty(value = "状态")
    private CommonState status;

    @ApiModelProperty(value = "开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty(value = "渠道编码")
    private String tenantCode;

    public BooleanBuilder getBuilder() {
        QCaseAdjustType qCaseAdjustType = QCaseAdjustType.caseAdjustType;
        BooleanBuilder builder = new BooleanBuilder();
        if (StringUtils.isNoneBlank(this.name)) {
            builder.and(qCaseAdjustType.name.like(this.name + "%"));
        }
        if (StringUtils.isNoneBlank(this.agentName)) {
            builder.and(qCaseAdjustType.agentName.like(this.agentName + "%"));
        }
        if (StringUtils.isNoneBlank(this.reviewerName)) {
            builder.and(qCaseAdjustType.reviewerName.like(this.reviewerName + "%"));
        }
        if (Objects.nonNull(this.status)) {
            builder.and(qCaseAdjustType.status.eq(status));
        }
        if (Objects.nonNull(this.startTime) && Objects.nonNull(this.endTime)){
            builder.and(qCaseAdjustType.maintainDate.between(this.startTime,this.endTime));
        }
        if(ObjectUtil.isNotEmpty(this.tenantCode)){
            builder.and(qCaseAdjustType.tenantCode.eq(this.tenantCode));
        }
        return builder;
    }
}

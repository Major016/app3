package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.entity.domain.QUserTag;
import cn.hutool.core.util.ObjectUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description: 查询标签请求参数
 * @Date: 4:08 下午 2020/11/18
 */

@Data
public class FindAllTagsRequest {
    @ApiModelProperty(value = "代码编号")
    private String code;

    @ApiModelProperty(value = "状态")
    private CommonState tagStatus;

    @ApiModelProperty(value = "优先级")
    private Integer priority;

    @ApiModelProperty(value = "所属组别")
    private SystemGroup systemGroup;

    @ApiModelProperty(value = "标签性质")
    private CommonFlag property;

    @ApiModelProperty(value = "是否可维护")
    private CommonFlag isMaintain;

    @ApiModelProperty(value = "所属层级")
    private TagLevel tagLevel;

    @ApiModelProperty(value = "维护经办")
    private String agentName;

    @ApiModelProperty(value = "审核人")
    private String reviewerName;

    @ApiModelProperty(value = "最小维护时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date minMaintainDate;

    @ApiModelProperty(value = "最大维护时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxMaintainDate;

    @ApiModelProperty(value = "标签来源")
    @NotNull(message = "tagSource.is.not.null")
    private TagSourceCategory tagSource;

    @ApiModelProperty(value = "渠道编码")
    private String tenantCode;

    public BooleanBuilder getBuilder() {
        QUserTag qUserTag = QUserTag.userTag;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(qUserTag.isSystem.eq(CommonFlag.YES));
//        builder.and(qUserTag.expirationDate.isNull().or(qUserTag.expirationDate.goe(new Date())));
        if (StringUtils.isNoneBlank(this.code)) {
            builder.and(qUserTag.code.eq(this.code));
        }
        if (Objects.nonNull(this.tagStatus)) {
            builder.and(qUserTag.tagStatus.eq(this.tagStatus));
        }
        if (Objects.nonNull(this.priority)) {
            builder.and(qUserTag.priority.eq(this.priority));
        }
        if (Objects.nonNull(this.systemGroup)) {
            builder.and(qUserTag.systemGroup.eq(this.systemGroup));
        }
        if (Objects.nonNull(this.property)) {
            builder.and(qUserTag.property.eq(this.property));
        }
        if (Objects.nonNull(this.isMaintain)) {
            builder.and(qUserTag.isMaintain.eq(this.isMaintain));
        }
        if (Objects.nonNull(this.tagLevel)) {
            builder.and(qUserTag.tagLevel.eq(this.tagLevel));
        }
        if (StringUtils.isNoneBlank(this.agentName)) {
            builder.and(qUserTag.agentName.like(this.agentName + "%"));
        }
        if (StringUtils.isNoneBlank(this.reviewerName)) {
            builder.and(qUserTag.reviewerName.like(this.reviewerName + "%"));
        }
        if (Objects.nonNull(this.minMaintainDate)) {
            builder.and(qUserTag.maintainDate.goe(this.minMaintainDate));
        }
        if (Objects.nonNull(this.maxMaintainDate)) {
            builder.and(qUserTag.maintainDate.loe(this.maxMaintainDate));
        }
        if (Objects.nonNull(this.tagSource)) {
            builder.and(qUserTag.tagSource.eq(this.tagSource));
        }
        if(ObjectUtil.isNotEmpty(this.tenantCode)){
            builder.and(qUserTag.tenantCode.eq(this.tenantCode));
        }
        return builder;
    }
}

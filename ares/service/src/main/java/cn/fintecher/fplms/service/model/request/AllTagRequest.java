package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TagSourceCategory;
import cn.fintecher.fplms.entity.domain.QCaseInfo;
import cn.fintecher.fplms.entity.domain.QPersonal;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @Auther: xiaqun
 * @Description: 标签请求参数
 * @Date: 4:51 下午 2020/11/21
 */

@Data
public class AllTagRequest {
    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "产品类型")
    private String productType;

    @ApiModelProperty(value = "客户ID")
    private String personalId;

    @ApiModelProperty(value = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "标签ID")
    private String tagName;

    @ApiModelProperty(value = "最小标记时间")
    private Date minReviewerDate;

    @ApiModelProperty(value = "最大标记时间")
    private Date maxReviewerDate;

    @ApiModelProperty(value = "最小失效时间")
    private Date minExpirationDate;

    @ApiModelProperty(value = "最大失效时间")
    private Date maxExpirationDate;

    @ApiModelProperty(value = "max")
    private String max;

    @ApiModelProperty(value = "标签来源")
    private TagSourceCategory tagSource;

    public BooleanBuilder getCaseBuilder() {
        QCaseInfo qCaseInfo = QCaseInfo.caseInfo;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(qCaseInfo.userTags.isNotEmpty());
        if (StringUtils.isNoneBlank(this.caseNumber)) {
            if(caseNumber.trim().contains(",") && !caseNumber.trim().startsWith(",")){
                String[] split = caseNumber.split(",");
                builder.and(qCaseInfo.caseNumber.in(split));
            }else{
                builder.and(qCaseInfo.caseNumber.eq(this.caseNumber));
            }
        }
        if (StringUtils.isNoneBlank(this.productType)) {
        }
        if (StringUtils.isNoneBlank(this.tagName)) {
            builder.and(qCaseInfo.userTags.any().description.eq(this.tagName).or(qCaseInfo.userTags.any().code.eq(this.tagName)));
        }
        if (StringUtils.isNoneBlank(this.customerName)) {
            builder.and(qCaseInfo.customerName.like(this.customerName + "%"));
        }
        if (Objects.nonNull(this.minReviewerDate)) {
            builder.and(qCaseInfo.userTags.any().reviewerDate.goe(this.minReviewerDate));
        }
        if (Objects.nonNull(this.maxReviewerDate)) {
            builder.and(qCaseInfo.userTags.any().reviewerDate.loe(this.maxReviewerDate));
        }
        if (Objects.nonNull(this.minExpirationDate)) {
        }
        if (Objects.nonNull(this.maxExpirationDate)) {
        }
        return builder;
    }

    public BooleanBuilder getPersonalBuilder() {
        QPersonal qPersonal = QPersonal.personal;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(qPersonal.userTags.isNotEmpty());
        if (Objects.nonNull(this.personalId)) {
            builder.and(qPersonal.personalNo.eq(this.personalId));
        }
        if (StringUtils.isNoneBlank(this.customerName)) {
            builder.and(qPersonal.personalName.like(this.customerName + "%"));
        }
        if (StringUtils.isNoneBlank(this.tagName)) {
            builder.and(qPersonal.userTags.any().description.eq(this.tagName).or(qPersonal.userTags.any().code.eq(this.tagName)));
        }
        if (Objects.nonNull(this.minReviewerDate)) {
            builder.and(qPersonal.userTags.any().reviewerDate.goe(this.minReviewerDate));
        }
        if (Objects.nonNull(this.maxReviewerDate)) {
            builder.and(qPersonal.userTags.any().reviewerDate.loe(this.maxReviewerDate));
        }
        if (Objects.nonNull(this.minExpirationDate)) {
            builder.and(qPersonal.userTags.any().expirationDate.goe(this.minExpirationDate));
        }
        if (Objects.nonNull(this.maxExpirationDate)) {
            builder.and(qPersonal.userTags.any().expirationDate.loe(this.maxExpirationDate));
        }
        return builder;
    }
}

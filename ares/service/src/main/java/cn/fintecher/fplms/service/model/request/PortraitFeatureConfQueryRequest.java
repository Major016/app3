package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.QPortraitFeatureConf;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @author wdy
 * @date 2022-09-09
 */
@Data
public class PortraitFeatureConfQueryRequest {

    @ApiModelProperty(value = "特征代码")
    private String featureKey;

    @ApiModelProperty(value = "特征名称")
    private String featureName;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "客户画像特征类型")
    private String featureType;

    @ApiModelProperty(value = "特征来源")
    private String featureSource;

    @ApiModelProperty(value = "操作人")
    private String updatedBy;

    @ApiModelProperty("操作时间开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operationTimeBegin;

    @ApiModelProperty("操作时间结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operationTimeEnd;

    @ApiModelProperty(value = "特征场景",required = true)
    private String featureScene;

    /**
     * 构建请求
     *
     * @param userModel userModel
     * @return BooleanBuilder
     */
    public BooleanBuilder generateQueryBuilder(UserModel userModel) {
        BooleanBuilder builder = new BooleanBuilder();
        QPortraitFeatureConf featureConf = QPortraitFeatureConf.portraitFeatureConf;

        //特征代码
        if (!StringUtils.isEmpty(featureKey)) {
            builder.and(featureConf.featureKey.eq(featureKey));
        }
        //特征名称
        if (!StringUtils.isEmpty(featureName)) {
            builder.and(featureConf.featureName.like(this.featureName + "%"));
        }
        //状态
        if (!StringUtils.isEmpty(status)) {
            builder.and(featureConf.status.eq(status));
        }
        //特征类型
        if (!StringUtils.isEmpty(featureType)) {
            builder.and(featureConf.featureType.eq(featureType));
        }
        //特征来源
        if (!StringUtils.isEmpty(featureSource)) {
            builder.and(featureConf.featureSource.eq(featureSource));
        }
        //操作人
        if (!StringUtils.isEmpty(updatedBy)) {
            builder.and(featureConf.updatedBy.like(this.updatedBy + "%"));
        }
        //操作时间开始
        if (!Objects.isNull(operationTimeBegin)) {
            builder.and(featureConf.updatedAt.goe(operationTimeBegin));
        }
        //操作时间结束
        if (!Objects.isNull(operationTimeEnd)) {
            builder.and(featureConf.updatedAt.loe(operationTimeEnd));
        }

        //特征场景
        if (!StringUtils.isEmpty(featureScene)) {
            builder.and(featureConf.featureScene.eq(this.featureScene));
        }
        // 租户Code
        String selectTenantCode = userModel.getSelectTenantCode();
        builder.and(featureConf.tenantCode.eq(selectTenantCode));
        return builder;
    }
}

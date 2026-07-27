package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author wdy
 * @date 2022-09-09
 */
@Data
public class PortraitFeatureConfUpdateRequest {

    @ApiModelProperty(value = "id",required = true)
    @NotNull(message = "id is not null")
    private Long id;

    @ApiModelProperty(value = "特征代码",required = true)
    @NotEmpty(message = "featureKey is not null")
    @Length(max = 100,message = "特征代码上限100")
    private String featureKey;

    @ApiModelProperty(value = "特征名称",required = true)
    @NotEmpty(message = "featureName is not null")
    @Length(max = 50,message = "特征代码上限50")
    private String featureName;

    @ApiModelProperty(value = "状态",required = true)
    @NotEmpty(message = "status is not null")
    private String status;

    @ApiModelProperty(value = "客户画像特征类型",required = true)
    @NotEmpty(message = "featureType is not null")
    private String featureType;

    @ApiModelProperty(value = "特征来源",required = true)
    @NotEmpty(message = "featureSource is not null")
    private String featureSource;

    @ApiModelProperty(value = "特征说明")
    private String featureState;

    @ApiModelProperty(value = "特征场景",required = true)
    @NotEmpty(message = "featureScene is not null")
    private String featureScene;
}

package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.validation.constraints.NotEmpty;
import java.util.Date;

/**
 * @author wdy
 * @date 2022-09-09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryPortraitResponse {

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "特征代码")
    private String featureKey;

    @ApiModelProperty(value = "特征名称")
    private String featureName;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "客户画像特征类型")
    private String featureType;

    @ApiModelProperty(value = "客户画像特征类型名称")
    private String featureTypeName;

    @ApiModelProperty(value = "特征来源")
    private String featureSource;

    @ApiModelProperty(value = "特征说明")
    private String featureState;

    @ApiModelProperty(value = "操作人")
    private String updatedBy;

    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty(value = "特征场景",required = true)
    private String featureScene;

}

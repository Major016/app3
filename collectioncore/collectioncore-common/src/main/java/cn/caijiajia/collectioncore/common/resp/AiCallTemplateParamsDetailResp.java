package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xiongzixuan
 * @date 2021/7/12 4:31 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiCallTemplateParamsDetailResp",description = "单个模版参数详情")
public class AiCallTemplateParamsDetailResp {

    /**
     * id，主键
     */
    @ApiModelProperty("id")
    private Long id;

    /**
     * api标识符
     */
    @ApiModelProperty("api标识符")
    private String apiField;

    /**
     * 字段名，中文
     */
    @ApiModelProperty("字段名")
    private String fieldName;

    /**
     * 标签key,key是标签平台或者魔方平台
     */
    @ApiModelProperty("标签key")
    private String featureKey;

    /**
     * 取数来源
     */
    @ApiModelProperty("取数来源")
    private String fetchValueSource;

    /**
     * 支持前台展示，0不支持，1支持
     */
    @ApiModelProperty("支持前台展示，0不支持，1支持")
    private String visible;

    @ApiModelProperty("是否强校验")
    private Boolean required;

    @ApiModelProperty("异常默认值")
    private String defaultValue;


}

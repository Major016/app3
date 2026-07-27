package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author xiongzixuan
 * @date 2021/7/12 11:27 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallTemplateParamsAddReq", description = "模板管理添加请求体")
public class AiCallTemplateParamsAddReq {

    /**
     * api标识符
     */
    @ApiModelProperty("api标识符")
    @NotBlank(message = "apiField not null")
    private String apiField;

    /**
     * 字段名，中文
     */
    @ApiModelProperty("字段名称")
    @NotBlank(message = "fieldName not null")
    private String fieldName;

    /**
     * 标签key,key是标签平台或者魔方平台
     */
    @ApiModelProperty("标签key")
    @NotBlank(message = "featureKey not null")
    private String featureKey;

    /**
     * 取数来源
     */
    @ApiModelProperty("取数来源")
    @NotBlank(message = "fetchValueSource not null")
    private String fetchValueSource;

    /**
     * 支持前台展示，0不支持，1支持
     */
    @ApiModelProperty("支持前台展示，0不支持，1支持")
    @NotBlank(message = "visible not null")
    private String visible;


    @ApiModelProperty("是否强校验")
    @NotNull(message = "required字段不能为空")
    private Boolean required;

    @ApiModelProperty("非强校验时兜底默认值")
    private String defaultValue;


}

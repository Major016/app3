package cn.caijiajia.collectioncore.common.vo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author xiongzixuan
 * @date 2021/7/12 5:33 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiCallTemplateParamsVo",description = "模版参数查询单个返回体")
public class AiCallTemplateParamsVo {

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

    /**
     * 操作人
     */
    @ApiModelProperty("操作人")
    private String updatedBy;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("是否强校验")
    private Boolean required;

    @ApiModelProperty("异常默认值")
    private String defaultValue;

}

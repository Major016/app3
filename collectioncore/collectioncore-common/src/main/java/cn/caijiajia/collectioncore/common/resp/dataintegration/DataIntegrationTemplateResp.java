package cn.caijiajia.collectioncore.common.resp.dataintegration;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 数据集成模板 RESP
 *
 * @author zengfan
 * @date 2024/10/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("数据集成模版返回参数")
public class DataIntegrationTemplateResp {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("应用名称")
    private String context;

    @ApiModelProperty("模版key")
    private String templateKey;

    @ApiModelProperty("模版名称")
    private String templateName;

    @ApiModelProperty("模版描述")
    private String templateDescription;

    @ApiModelProperty("模版规则")
    private String templateRule;

    @ApiModelProperty("版本")
    private Integer version;

    @ApiModelProperty("是否生效，0:下线|1:上线")
    private Integer status;

    @ApiModelProperty("删除标识")
    private Integer deletedFlag;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改时间")
    private Date updatedAt;

    @ApiModelProperty("删除时间")
    private Date deletedAt;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("更新人")
    private String updatedBy;

    @ApiModelProperty("删除者")
    private String deletedBy;
}

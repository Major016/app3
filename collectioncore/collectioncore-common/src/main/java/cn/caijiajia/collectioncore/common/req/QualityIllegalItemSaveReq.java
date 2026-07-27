package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityIllegalItemSaveReq", description = "违规项新增编辑的请求实体")
public class QualityIllegalItemSaveReq {

    @ApiModelProperty(value = "业务场景",required = true)
    @NotBlank(message = "业务场景不能为空")
    private String bizSceneCode;

    @ApiModelProperty(value = "质检项代码",required = true)
    @NotBlank(message = "质检项代码不能为空")
    private String illegalItemCode;

    @ApiModelProperty(value = "质检项名称",required = true)
    @NotBlank(message = "质检项名称不能为空")
    private String illegalItemName;

    @ApiModelProperty(value = "违规分类编码",required = true)
    @NotBlank(message = "违规分类编码不能为空")
    private String classifyCode;

    @ApiModelProperty(value = "违规等级",required = true)
    @NotNull(message = "违规等级不能为空")
    private Integer illegalLevel;

    @ApiModelProperty(value = "启用状态",required = true)
    @NotNull(message = "启用状态不能为空")
    private Integer enabledStatus;

}
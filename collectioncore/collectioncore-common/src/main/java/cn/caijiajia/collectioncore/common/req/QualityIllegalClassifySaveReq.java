package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityIllegalClassifySaveReq", description = "违规分类添加请求实体")
public class QualityIllegalClassifySaveReq {

    @ApiModelProperty("编辑时主键非空")
    private Long id;

    @NotBlank(message = "业务场景不能为空")
    @ApiModelProperty(value = "业务场景",required = true)
    private String bizSceneCode;

    @NotBlank(message = "违规分类名称不能为空")
    @ApiModelProperty(value = "违规分类名称",required = true)
    private String classifyName;

    @ApiModelProperty("父违规分类编码")
    private String parentClassifyCode;

}
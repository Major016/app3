package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiParam;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author wdy
 * @date 2022-02-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityIllegalItemDefineQueryReq", description = "违规项查询请求")
public class QualityIllegalItemDefineQueryReq{

    @ApiModelProperty("违规项编码")
    private String illegalItemCode;

    @ApiModelProperty("违规项名称")
    private String illegalItemName;

    @ApiModelProperty(value = "业务场景编码",required = true)
    @NotBlank(message="业务场景编码不能为空")
    private String sceneCode;

    @ApiModelProperty("违规分类")
    private List<String> classifyCodes;

    @ApiModelProperty(value = "页码",required = true)
    @NotNull(message = "pageNum not null")
    private Integer pageNum=1;

    @ApiModelProperty(value = "页面大小",required = true)
    @NotNull(message = "pageSize not null")
    private Integer pageSize=10;
}

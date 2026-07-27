package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author wdy
 * @date 2022-02-14
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityIllegalItemDefineQueryResp", description = "违规项响应实体")
public class QualityIllegalItemDefineQueryResp implements Serializable {

    private static final long serialVersionUID = -2957337878128741412L;

    @ApiModelProperty("违规项编码")
    private String illegalItemCode;

    @ApiModelProperty("违规项名称")
    private String illegalItemName;

    @ApiModelProperty("违规等级")
    private Integer illegalLevel;

    @ApiModelProperty("违规分类编码")
    private String classifyCode;

    @ApiModelProperty("违规分类名称")
    private String classifyName;
}

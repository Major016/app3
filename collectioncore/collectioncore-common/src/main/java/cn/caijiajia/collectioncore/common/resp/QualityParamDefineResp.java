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
 * @date 2022-02-15
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QualityParamDefineResp", description = "质检项添加违规项响应实体")
public class QualityParamDefineResp implements Serializable {

    private static final long serialVersionUID = 3438778493410434645L;

    @ApiModelProperty("参数代码")
    private String selfParamCode;

    @ApiModelProperty("参数名称")
    private String selfParamName;

    @ApiModelProperty("参数类型")
    private String selfParamType;

    @ApiModelProperty("自定义参数是否绑定true是，false否")
    private Boolean isExist;
}

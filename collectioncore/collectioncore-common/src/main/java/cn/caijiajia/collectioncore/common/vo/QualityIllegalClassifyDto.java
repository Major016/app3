package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QualityIllegalClassifyDto {

    @ApiModelProperty("违规分类")
    private String classifyCode;

    @ApiModelProperty("违规名称")
    private String classifyName;

    @ApiModelProperty("违规名称路径名称")
    private String classifyNamePath;

    @ApiModelProperty("上级违规分类")
    private String parentClassifyCode;

}
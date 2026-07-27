package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QualityIllegalClassifyQueryReq", description = "违规分类查询请求")
public class QualityIllegalClassifyQueryReq {

    @ApiModelProperty("业务场景列表")
    private List<String> bizSceneCodes;

    @ApiModelProperty("违规分类名称")
    private String classifyName;

}

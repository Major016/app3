package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @description: 获取指标代码集合所有子指标(包含自己)的请求
 * @author Vinson
 * @date 2023/7/18 20:45
 */
@Data
@ApiModel(value = "IndexInfoAllListReq", description = "获取指标代码集合所有子指标请求")
public class IndexInfoAllListReq {

    @ApiModelProperty("指标代码集合")
    @NotNull(message = "指标代码集合不能为空")
    private List<String> indexCodes;

}

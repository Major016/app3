package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @description: 表达式编译或执行请求
 * @author Vinson
 * @date 2023/7/18 20:45
 */
@Data
@ApiModel(value = "ComputeExpressionInfoReq", description = "表达式编译或执行请求")
public class ComputeExpressionInfoReq {

    @ApiModelProperty(name = "表达式字符串", required=true)
    @NotBlank(message = "表达式字符串不能为空")
    private String expressionStr;

    @ApiModelProperty(name = "表达式的子指标代码集合，有值会强校验")
    List<String> subIndexCodes;
}

package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
@ApiModel(value = "QueueChooseListReq", description = "指标范围队列的列表选择请求")
public class QueueChooseListReq {
    private static final long serialVersionUID = 38377423466924123L;


    @ApiModelProperty(name = "指标代码", required=true)
    @NotBlank(message = "加工的指标代码不能为空")
    private String indexCode;

}

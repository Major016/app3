package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: Vinson
 * @Description: 队列响应结果
 * @Date: 15:57 2024/03/15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "QueueObjectResp", description = "队列响应实体")
public class QueueObjectResp {

    @ApiModelProperty("队列编码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;
}

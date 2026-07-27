package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: Vinson
 * @Description: 队列集合响应结果
 * @Date: 15:57 2024/03/15
 */

@Data
@ApiModel(value = "QueueObjectListResp", description = "队列集合响应实体")
public class QueueObjectListResp {

    @ApiModelProperty("队列集合")
    private List<QueueObjectResp> queueList = new ArrayList<>();

}

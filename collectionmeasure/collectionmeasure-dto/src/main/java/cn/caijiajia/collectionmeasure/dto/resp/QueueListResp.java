package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * QueueListResp
 *
 * @author shijianpeng
 */
@ApiModel(value = "QueueListResp", description = "队列响应实体")
@Data
public class QueueListResp implements Serializable {
    private static final long serialVersionUID = -7611220165576732055L;
    @ApiModelProperty("队列名称")
    private List<String> queueNames;
}

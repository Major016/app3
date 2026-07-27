package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 任务结果指标响应
 *
 * @author shijianpeng
 */
@Data
public class TaskResultIndexResp {
    @ApiModelProperty("指标code")
    private String indexCode;
    @ApiModelProperty("指标名称")
    private String indexName;
    @ApiModelProperty("排序")
    private Integer sort;
}

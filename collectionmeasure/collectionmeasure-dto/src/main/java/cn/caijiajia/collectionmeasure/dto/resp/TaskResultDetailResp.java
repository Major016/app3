package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 任务结果明细
 *
 * @author duanchengmin
 * @version 1.0
 */
@Data
public class TaskResultDetailResp {
    @ApiModelProperty("指标code")
    private String indexCode;
    @ApiModelProperty("指标名称")
    private String indexName;
    @ApiModelProperty("排序")
    private Integer sort;
    @ApiModelProperty("指标结果")
    private String result;
}

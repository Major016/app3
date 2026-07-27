package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 任务结果明细分页响应
 *
 * @author shijianpeng
 */
@Data
public class TaskResultDetailPageResp<T> {
    @ApiModelProperty("表头")
    private List<TaskResultIndexResp> tableTitle;
    @ApiModelProperty("表体")
    private PageResponse<T> tableBody;
}

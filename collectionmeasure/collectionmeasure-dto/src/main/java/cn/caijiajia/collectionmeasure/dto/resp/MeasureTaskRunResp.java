package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 绩效详单执法结果返回
 * @author qiumingli
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeasureTaskRunResp {

    @ApiModelProperty("任务Id")
    private String taskId;

}

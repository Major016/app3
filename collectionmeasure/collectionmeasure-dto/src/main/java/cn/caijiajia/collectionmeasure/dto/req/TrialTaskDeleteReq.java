package cn.caijiajia.collectionmeasure.dto.req;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * TrialTaskDeleteReq
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "TrialTaskDeleteReq", description = "方案试跑任务删除")
public class TrialTaskDeleteReq implements Serializable {
    private static final long serialVersionUID = 4155742145749457697L;
    @ApiModelProperty(value = "任务Id", required = true)
    @NotBlank(message = "任务Id不能为空")
    private String taskId;
}

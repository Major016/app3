package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * 重跑任务req
 *  @author qiumingli
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RerunTaskReq implements Serializable {

    @ApiModelProperty(value = "任务Id", required = true)
    @NotEmpty(message = "任务Id不能为空")
    private String taskId;
}

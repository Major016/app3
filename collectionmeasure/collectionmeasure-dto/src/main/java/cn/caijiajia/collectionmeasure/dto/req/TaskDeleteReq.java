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
 * TaskDeleteReq
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "TaskDeleteReq", description = "方案实跑任务删除")
public class TaskDeleteReq implements Serializable {
    private static final long serialVersionUID = 93110042336099359L;
    @ApiModelProperty(value = "任务Id", required = true)
    @NotBlank(message = "任务Id不能为空")
    private String taskId;
}

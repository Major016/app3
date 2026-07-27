package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * MeasurePlanTaskResultDownloadReq
 *
 * @author shijianpeng
 */
@Data
public class TaskResultDownloadReq implements Serializable {
    private static final long serialVersionUID = 6553547445897208751L;
    @ApiModelProperty(value = "任务Id", required = true)
    @NotBlank(message = "任务Id不能为空")
    private String taskId;
}

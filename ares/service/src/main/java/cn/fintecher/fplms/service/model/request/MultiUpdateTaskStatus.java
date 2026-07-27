package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * The type MultiUpdate task status.
 */
@Data
public class MultiUpdateTaskStatus {
    @ApiModelProperty(value = "任务ID")
    private String batchRequestId;
}

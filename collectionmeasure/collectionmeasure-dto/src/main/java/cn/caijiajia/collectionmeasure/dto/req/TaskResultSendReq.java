package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * MeasurePlanTaskResultSendReq
 *
 * @author shijianpeng
 */
@Data
public class TaskResultSendReq implements Serializable {
    private static final long serialVersionUID = -997600836888337032L;
    @ApiModelProperty(value = "任务Id", required = true)
    @NotEmpty(message = "任务Id不能为空")
    private List<String> taskIds;
    @ApiModelProperty(value = "邮箱", required = true)
    @NotEmpty(message = "邮箱不能为空")
    private List<String> emails;
}

package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/28 15:29
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskDetailQueryReq extends PageRequest {
    private static final long serialVersionUID = 233469730420259360L;
    @ApiModelProperty(value = "任务Id", required = true)
    @NotBlank(message = "任务Id不能为空")
    private String taskId;
    @ApiModelProperty("用户账号")
    private String userName;
    @ApiModelProperty("员工工号")
    private String employeeNo;
}

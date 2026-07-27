package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.*;
import java.util.List;

/**
 * @Author: jian.li
 * @Description: 审批流更新Request
 * @Date 2018/10/18
 */
@Data
public class FlowTaskUpdateRequest {

    @ApiModelProperty(value = "审批流ID")
    private Long id;

    @ApiModelProperty(notes = "任务名称")
    @NotBlank(message = "{flowTask.taskName.is.required}")
    private String taskName;

    @ApiModelProperty(notes = "任务类型")
    @NotNull(message = "{flowTask.applyCategory.is.required}")
    private ApplyCategory applyCategory;

    @ApiModelProperty(value = "状态")
    @NotNull(message = "{flowTask.commonState.is.required}")
    private CommonState commonState;

    @ApiModelProperty(value = "过期时效")
    @NotNull(message = "{flowTask.overdueNum.is.required}")
    @Min(value = 0, message = "{flowTask.overdueNum.is.wrong}")
    private Integer overdueNum;

    @ApiModelProperty(value = "备注")
    @Length(max = 100, message = "{flowTask.remark.is.wrong}")
    private String remark;

    @ApiModelProperty(value = "审批节点")
    @NotEmpty(message = "{flowTask.flowNode.is.required}")
    @Size(min = 1, max = 15, message = "{flowTask.flowNode.is.wrong}")
    private List<FlowNodeModel> flowNodeModels;
}

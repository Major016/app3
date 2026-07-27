package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.CommonState;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: jian.li
 * @Description: 审批流Response
 * @Date 2018/10/23
 */
@Data
public class FlowTaskResponse {

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(notes = "任务名称")
    private String taskName;

    @ApiModelProperty(notes = "任务类型")
    private ApplyCategory applyCategory;

    @ApiModelProperty("审批流程节点设置")
    private List<FlowNodeResponse> flowNodes;

    @ApiModelProperty(value = "状态")
    private CommonState commonState;

    @ApiModelProperty(value = "过期时效")
    private Integer overdueNum;

    @ApiModelProperty(value = "备注")
    private String remark;
}

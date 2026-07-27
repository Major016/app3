package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.ApplyAuth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Author: jian.li
 * @Description: 审批节点model
 * @Date 2018/10/18
 */
@Data
public class FlowNodeModel {

    @ApiModelProperty(notes = "当前步数")
    @NotNull(message = "{flowNode.step.is.required}")
    private Integer step;

    @ApiModelProperty("审批对象：ROLE-角色,SYSTEM-系统")
    private String type;

    @ApiModelProperty(notes = "角色Id数组")
    private List<Long> roleIds;

    @ApiModelProperty(notes = "审批权限")
    @NotNull(message = "{flowNode.applyAuth.is.required}")
    private ApplyAuth applyAuth;

}



package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyAuth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: jian.li
 * @Description: 审批节点Response
 * @Date 2018/10/23
 */
@Data
public class FlowNodeResponse {
    @ApiModelProperty(notes = "当前步数")
    private Integer step;

    @ApiModelProperty("审批对象：ROLE-角色,SYSTEM-系统")
    private String type;

    @ApiModelProperty(notes = "角色Id数组")
    private List<Long> roleIds;

    @ApiModelProperty(notes = "审批权限")
    private ApplyAuth applyAuth;
}

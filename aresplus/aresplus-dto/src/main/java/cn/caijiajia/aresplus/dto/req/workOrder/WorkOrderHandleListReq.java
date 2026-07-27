package cn.caijiajia.aresplus.dto.req.workOrder;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * 工单处理历史请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "工单处理历史请求")
@Data
public class WorkOrderHandleListReq extends PageRequest {
    private static final long serialVersionUID = 6918530463358322220L;
    @ApiModelProperty(value = "工单号")
    private String bpmNo;
    @ApiModelProperty("当前用户")
//    @NotNull(message = "当前用户不为空")
    private CurrentUserReq currentUserReq;
}

package cn.caijiajia.aresplus.dto.req.workOrder;

import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 工单详情请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单详情请求")
@Data
public class WorkOrderDetailReq implements Serializable {
    private static final long serialVersionUID = -8495530563722284236L;
    @ApiModelProperty("工单号")
    @NotBlank(message = "工单号不为空")
    private String bpmNo;
    @ApiModelProperty("当前用户")
//    @NotNull(message = "当前用户不为空")
    private CurrentUserReq currentUserReq;
}

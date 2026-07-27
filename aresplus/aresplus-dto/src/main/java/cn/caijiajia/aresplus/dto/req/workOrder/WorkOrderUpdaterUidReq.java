package cn.caijiajia.aresplus.dto.req.workOrder;

import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * WorkOrderUpdaterUidReq
 * @author shijianpeng
 */
@Data
public class WorkOrderUpdaterUidReq implements Serializable {
    private static final long serialVersionUID = 1540633628470226156L;
    @ApiModelProperty(value = "工单编号", required = true)
    @NotBlank(message = "工单编号必填")
    private String bpmNo;
    @ApiModelProperty(value = "Uid", required = true)
    @NotBlank(message = "Uid必填")
    private String uid;
    @ApiModelProperty(value = "当前登录用户", required = true)
    private CurrentUserReq currentUserReq;
}
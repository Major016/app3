package cn.caijiajia.aresplus.dto.req.workOrder;


import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 工单敏感信息详情请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单敏感信息详情请求")
@Data
public class WorkOrderSensitiveDetailReq implements Serializable {
    private static final long serialVersionUID = 6348462962978823753L;
    @ApiModelProperty(value = "工单编号", required = true)
    @NotBlank(message = "工单编号必填")
    private String bpmNo;
    @ApiModelProperty(value = "Ip", required = true)
    @NotBlank(message = "Ip必填")
    private String ip;
    @ApiModelProperty("当前用户")
    @NotNull(message = "当前用户不为空")
    private CurrentUserReq currentUserReq;
}
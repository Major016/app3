package cn.caijiajia.themis.dto.req.workOrder;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 工单处理历史请求
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "工单处理历史请求")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderHandleListReq extends PageReq {
    private static final long serialVersionUID = 5124736305003453897L;
    @ApiModelProperty(value = "工单编号", required = true)
    @NotBlank(message = "工单编号必填")
    private String bpmNo;
}

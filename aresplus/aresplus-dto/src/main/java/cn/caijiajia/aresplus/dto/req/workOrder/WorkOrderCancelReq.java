package cn.caijiajia.aresplus.dto.req.workOrder;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 工单取消请求
 * @author qiumingli3368
 */
@Data
public class WorkOrderCancelReq {

    @ApiModelProperty("bpmNo工单号")
    @NotNull(message = "工单号不能为空")
    private String bpmNo;

}

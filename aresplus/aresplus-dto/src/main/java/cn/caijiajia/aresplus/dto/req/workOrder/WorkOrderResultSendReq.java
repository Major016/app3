package cn.caijiajia.aresplus.dto.req.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 工单结果发送请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单结果发送请求")
@Data
public class WorkOrderResultSendReq {
    @ApiModelProperty(value = "工单号")
    private String bpmNo;
    @ApiModelProperty(value = "工单号")
    private List<String> bpmNos;
}

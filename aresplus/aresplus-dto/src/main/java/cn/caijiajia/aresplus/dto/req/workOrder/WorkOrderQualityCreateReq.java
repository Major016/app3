package cn.caijiajia.aresplus.dto.req.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 创建质检单请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "创建质检单请求")
@Data
public class WorkOrderQualityCreateReq {
    @ApiModelProperty(value = "工单号")
    private String bpmNo;
    @ApiModelProperty(value = "工单号")
    private List<String> bpmNos;
}
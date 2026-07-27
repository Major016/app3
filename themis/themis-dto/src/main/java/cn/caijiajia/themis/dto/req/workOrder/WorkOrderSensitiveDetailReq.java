package cn.caijiajia.themis.dto.req.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 工单敏感信息详情请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单敏感信息详情请求")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderSensitiveDetailReq implements Serializable {
    private static final long serialVersionUID = 1937326476410919132L;
    @ApiModelProperty(value = "工单编号", required = true)
    @NotBlank(message = "工单编号必填")
    private String bpmNo;
}

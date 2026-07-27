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
 * 工单Uid编辑
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单Uid编辑")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderUpdateUidReq implements Serializable {
    private static final long serialVersionUID = 5447962986022972344L;
    @ApiModelProperty(value = "工单编号", required = true)
    @NotBlank(message = "工单编号必填")
    private String bpmNo;
    @ApiModelProperty(value = "Uid", required = true)
    @NotBlank(message = "Uid必填")
    private String uid;
}
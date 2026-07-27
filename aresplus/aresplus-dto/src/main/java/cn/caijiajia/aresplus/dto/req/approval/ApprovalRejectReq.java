package cn.caijiajia.aresplus.dto.req.approval;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 审批过期
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalRejectReq {
    private static final long serialVersionUID = -23410955679560597L;
    @ApiModelProperty(notes = "审批号")
    @NotBlank(message = "审批号不能为空")
    private String applyNo;
}

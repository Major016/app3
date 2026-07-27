package cn.caijiajia.aresplus.dto.req.approval;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 自动审批
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalAutoReq implements Serializable {
    private static final long serialVersionUID = 7048003396107561023L;
    @ApiModelProperty(notes = "审批号")
    @NotBlank
    private String applyNo;
    @ApiModelProperty(value = "审批人")
    @NotNull
    private Long approvalUserId;
}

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
 * 审批
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalReq implements Serializable {
    private static final long serialVersionUID = -226619549475147856L;
    @ApiModelProperty(notes = "审批号")
    @NotBlank
    private String applyNo;
    @ApiModelProperty(notes = "当前步骤")
    @NotNull
    private Integer step;
    @ApiModelProperty(notes = "审核结果")
    @NotNull
    private String applyStatus;
    @ApiModelProperty(notes = "审批意见")
    private String approvalOpinion;
}

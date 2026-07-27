package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.*;
import java.util.List;

/**
 * 协商还款更新
 *
 * @author shijianpeng
 */
@Data
public class ConsultRepaymentUpdateReq {
    @ApiModelProperty("协商还款记录主键id")
    @NotNull(message = "id不能为空")
    private String id;
    @ApiModelProperty("分期明细")
    @NotEmpty(message = "分期明细列表不能为空")
    private List<StageInfo> stageInfos;
    @ApiModelProperty(value = "当前用户信息", hidden = true)
    private BaseUserModel baseUserModel;

    /**
     * 分期
     */
    @Data
    public static class StageInfo {
        @ApiModelProperty("分期明细记录主键")
        @NotNull(message = "分期明细记录主键不能为空")
        private String detailId;
        @ApiModelProperty("还款状态:UNDER_APPROVAL-审批中,APPROVAL_REJECTION-审批拒绝,REPAYMENT_IN_PROGRESS-还款中,SETTLED-已结清")
        @NotBlank(message = "还款状态字段不能为空")
        private String repayStatus;
    }
}

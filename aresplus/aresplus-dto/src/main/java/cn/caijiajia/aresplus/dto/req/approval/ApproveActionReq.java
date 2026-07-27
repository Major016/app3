package cn.caijiajia.aresplus.dto.req.approval;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


/**
 * ApproveActionReq
 *
 * @author shijianpeng
 */
@Data
public class ApproveActionReq {
    // 公共参数
    @ApiModelProperty(value = "taskId", required = true)
    private String taskId;
    @ApiModelProperty(value = "业务流流水号", required = true)
    private String bizSerial;
    @ApiModelProperty(value = "动作执行流水号", required = true)
    private String actionSerial;
    // 业务参数
    @ApiModelProperty(value = "申请号", required = true)
    private String applyNo;
    @ApiModelProperty(value = "审批结果:PASS-审批通过,REJECT-审批拒绝,TO_MANUAL-转人工审批", required = true)
    private String actionType;
    @ApiModelProperty("审批意见:最多100个字")
    private String approvalOpinion;
}
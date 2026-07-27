package cn.caijiajia.aresplus.dto.req.workOrder;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * WorkOrderTransferReq
 * @author shijianpeng
 */
@Data
public class WorkOrderTransferReq {
    @ApiModelProperty("bpmNo工单号")
    @NotNull(message = "工单号不能为空")
    private List<String> bpmNos;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("用户名")
    private String userName;
    @ApiModelProperty("转派至投诉处理专员")
    private String transferToComplaint;
    @ApiModelProperty(value = "当前登录用户", hidden = true)
    private BaseUserModel baseUserModel;
}
package cn.caijiajia.aresplus.dto.resp.approval;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 审批流程
 *
 * @author shijianpeng
 */
@Data
public class ApprovalFlowResp implements Serializable {
    private static final long serialVersionUID = -482468628585060203L;
    @ApiModelProperty(notes = "序号")
    private Integer step;
    @ApiModelProperty("审批对象：ROLE-角色,SYSTEM-系统")
    private String type;
    @ApiModelProperty(notes = "审批角色")
    private List<String> roleNames;
    @ApiModelProperty(notes = "审批角色Id")
    private List<Long> roleIds;
    @ApiModelProperty(notes = "操作人")
    private String operatorRealName;
    @ApiModelProperty(notes = "操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
    @ApiModelProperty(notes = "审批状态")
    private String applyStatus;
    @ApiModelProperty(notes = "审批状态描述")
    private String applyStatusDesc;
    @ApiModelProperty(notes = "审批意见")
    private String approvalOpinion;
}

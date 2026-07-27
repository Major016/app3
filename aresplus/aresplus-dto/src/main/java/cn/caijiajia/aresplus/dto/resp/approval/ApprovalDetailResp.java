package cn.caijiajia.aresplus.dto.resp.approval;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 审批申请详情
 *
 * @author shijianpneg
 */
@Data
public class ApprovalDetailResp implements Serializable {
    private static final long serialVersionUID = -6257680809481340675L;
    @ApiModelProperty(value = "申请号")
    private String applyNo;
    @ApiModelProperty(value = "申请人")
    private Long applyUserId;
    @ApiModelProperty(value = "审批类型")
    private String applyCategory;
    @ApiModelProperty(value = "审批类型描述")
    private String applyCategoryDesc;
    @ApiModelProperty(value = "申请人")
    private String applyRealName;
    @ApiModelProperty(value = "申请时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date applyTime;
    @ApiModelProperty(value = "业务数据,通常为Json")
    private String data;
    @ApiModelProperty(value = "文件信息")
    private List<FileInfo> files;
    @ApiModelProperty("申请原因")
    private String applyDescription;
    @ApiModelProperty(value = "审批流程")
    private List<ApprovalFlowResp> applyFlows;
    @ApiModelProperty(value = "组织机构")
    private String applyUserDynamicDeptName;
    @ApiModelProperty(value = "操作人")
    private Long operatorId;
}

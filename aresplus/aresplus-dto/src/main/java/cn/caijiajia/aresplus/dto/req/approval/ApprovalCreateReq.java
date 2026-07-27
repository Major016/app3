package cn.caijiajia.aresplus.dto.req.approval;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 创建审批
 *
 * @author shijianpeng
 */
@ApiModel(description = "创建审批")
@Data
public class ApprovalCreateReq implements Serializable {
    private static final long serialVersionUID = 5001447297355408860L;
    @ApiModelProperty(value = "申请类型")
    @NotBlank
    private String applyCategory;
    @ApiModelProperty("申请说明")
    private String applyDescription;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "申请人")
    @NotNull
    private Long applyUserId;
    @ApiModelProperty(value = "文件Id：文件存储在plc_collection_file_info即可")
    private List<Long> fileIdList;
    @ApiModelProperty(value = "申请数据[Json]")
    private String data;
    @ApiModelProperty(value = "申请敏感数据[Json]")
    private String sensitiveData;
    /**
     * extra额外历史审批字段:非必填
     */
    @ApiModelProperty(value = "客户号", hidden = true)
    private String caseNumber;
    @ApiModelProperty(value = "工单号", hidden = true)
    private String bpmNo;
}

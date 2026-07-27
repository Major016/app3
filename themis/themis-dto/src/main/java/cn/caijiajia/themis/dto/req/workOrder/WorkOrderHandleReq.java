package cn.caijiajia.themis.dto.req.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;

/**
 * 工单处理请求
 *
 * @author shijianpeng
 */
@ApiModel(description = "工单处理请求")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderHandleReq implements Serializable {
    private static final long serialVersionUID = -1636389956909001129L;
    @ApiModelProperty(value = "工单编号", required = true)
    @NotBlank(message = "工单编号必填")
    private String bpmNo;
    @ApiModelProperty(value = "处理类型")
    @NotBlank(message = "处理类型必填")
    private String handleType;
    @ApiModelProperty(value = "处理结果")
    private String handleResult;
    @ApiModelProperty(value = "沟通号码")
    private String contactPhone;
    @ApiModelProperty(value = "电话流水id")
    private String callId;
    @ApiModelProperty(value = "上传附件文件Id")
    private String fileIdEn;

    // 投诉处理-start
    @ApiModelProperty(value = "疑似黑产标记")
    private String darkIndustryMark;
    @ApiModelProperty(value = "处理方式")
    private String dealType;
    @ApiModelProperty(value = "结案类型")
    private String closureType;
    @ApiModelProperty(value = "责任人")
    private String liableStaffId;
    @ApiModelProperty(value = "投诉归属日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date complaintAttributionDate;
    @ApiModelProperty(value = "催收阶段")
    private String collectionStage;
    @ApiModelProperty(value = "机构名称")
    private String deptName;
    // 投诉处理-end
    @ApiModelProperty("9号文")
    private Integer involvesDocument9;
}

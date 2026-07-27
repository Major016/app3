package cn.caijiajia.aresplus.dto.resp.reduction;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 减免记录列表响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionRecordResponse", description = "减免记录列表响应")
@Data
public class ReductionRecordResponse implements Serializable {
    private static final long serialVersionUID = -7782491742940461502L;
    @ApiModelProperty(value = "申请号")
    private String applyNo;
    @ApiModelProperty(value = "BPM单号")
    private String bpmNo;
    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "状态")
    private String status;
    @ApiModelProperty(value = "调整范围")
    private String adjustmentRange;
    @ApiModelProperty(value = "调整分类")
    private String adjustmentCategory;
    @ApiModelProperty(value = "调整金额(单位：元)")
    private BigDecimal adjustmentAmount;
    @ApiModelProperty(value = "发起时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @ApiModelProperty(value = "发起人")
    private String operatorName;
    @ApiModelProperty(value = "失败原因")
    private String failReason;
}


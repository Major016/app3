package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.service.utils.DateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.NumberFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 减免记录列表请求
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionRecordRequest", description = "减免记录列表请求")
@Data
public class ReductionRecordRequest implements Serializable {
    private static final long serialVersionUID = 1329328728176351733L;
    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "调整范围")
    private String adjustmentRange;
    @ApiModelProperty(value = "调整分类")
    private String adjustmentCategory;
    @ApiModelProperty(value = "BPM单号")
    private String bpmNo;
    @ApiModelProperty(value = "调整金额最小(单位：元)")
    private Integer adjustmentAmountMin;
    @ApiModelProperty(value = "调整金额最大(单位：元)")
    private Integer adjustmentAmountMax;
    @ApiModelProperty(value = "状态")
    private String status;
    @ApiModelProperty(value = "发起时间开始")
    @DateTimeFormat(pattern = DateUtils.YMDHMS2)
    private Date createdAtStart;
    @ApiModelProperty(value = "发起时间结束")
    @DateTimeFormat(pattern = DateUtils.YMDHMS2)
    private Date createdAtEnd;

    @ApiModelProperty(value = "发起人")
    private String operatorName;
}

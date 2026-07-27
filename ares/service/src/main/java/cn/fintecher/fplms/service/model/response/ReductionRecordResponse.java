package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.serializer.PriceSerializer;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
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
    @JSONField(serializeUsing = PriceSerializer.class)
    private Integer adjustmentAmount;
    @ApiModelProperty(value = "发起时间")
    @JSONField(format = DateUtils.YMDHMS2)
    private Date createdAt;
    @ApiModelProperty(value = "发起人")
    private String operatorName;

}


package cn.caijiajia.aresplus.dto.req.reduction;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class ApplyRecordReq extends PageRequest {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "uid")
    private String uid;
    @ApiModelProperty(value = "调整范围")
    private String adjustmentRange;
    @ApiModelProperty(value = "调整分类")
    private String adjustmentCategory;
    @ApiModelProperty(value = "BPM单号")
    private String bpmNo;
    @ApiModelProperty(value = "调整金额最小(单位：元)")
    private BigDecimal adjustmentAmountMin;
    @ApiModelProperty(value = "调整金额最大(单位：元)")
    private BigDecimal adjustmentAmountMax;
    @ApiModelProperty(value = "状态")
    private List<String> status;
    @ApiModelProperty(value = "发起时间开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtStart;
    @ApiModelProperty(value = "发起时间结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAtEnd;
    @ApiModelProperty(value = "发起人")
    private String operatorName;




}

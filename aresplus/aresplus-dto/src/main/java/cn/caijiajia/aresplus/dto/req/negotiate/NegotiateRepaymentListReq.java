package cn.caijiajia.aresplus.dto.req.negotiate;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class NegotiateRepaymentListReq extends PageRequest {
    private static final long serialVersionUID = 4612850187458645070L;
    @ApiModelProperty(value = "发起人姓名")
    private List<String> applyNames;
    @ApiModelProperty(value = "客户号")
    private List<String> caseNumbers;
    @ApiModelProperty(value = "客户姓名")
    private String name;
    @ApiModelProperty(value = "订单号")
    private String orderNo;
    @ApiModelProperty(value = "bpm订单号")
    private String bpmNo;
    @ApiModelProperty(value = "申请开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyStartTime;
    @ApiModelProperty(value = "申请结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date applyEndTime;
    @ApiModelProperty(value = "状态")
    private String status;
}

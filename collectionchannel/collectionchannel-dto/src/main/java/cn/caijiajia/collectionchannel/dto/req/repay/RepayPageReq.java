package cn.caijiajia.collectionchannel.dto.req.repay;

import cn.caijiajia.collectionchannel.dto.req.PageBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

/**
 * 还款分页
 *
 * @author shijianpeng
 */
@ApiModel("还款分页请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class RepayPageReq extends PageBaseReq {
    private static final long serialVersionUID = 7072617308684636687L;
    @ApiModelProperty("uid")
    @NotBlank
    private String uid;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("还款状态")
    private List<String> repayStatusList;
    @ApiModelProperty("还款时间-开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date repayStartTime;
    @ApiModelProperty("还款时间-结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date repayEndTime;
}

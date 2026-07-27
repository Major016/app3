package cn.caijiajia.themis.dto.req.sms;

import cn.caijiajia.themis.dto.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * SmsRecordQueryReq
 *
 * @author dengyuanshuai
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "SmsRecordQueryReq", description = "短信发送记录查询请求")
public class SmsRecordQueryReq extends PageReq {
    private static final long serialVersionUID = -5625936494958686L;
    @ApiModelProperty("流水号")
    private String bizNo;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("公司简称")
    private String companyShortName;

    @ApiModelProperty("债权主体")
    private String transferSubject;

    @ApiModelProperty("受让主体")
    private String assignedSubject;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("短信类型")
    private String smsType;

    @ApiModelProperty("发送状态")
    private String smsStatus;

    @ApiModelProperty("发送开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("发送结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}

package cn.caijiajia.aresplus.dto.req.sms;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * QuerySmsRecordRequest
 */
@Data
public class QuerySmsRecordRequest extends PageRequest {

    private static final long serialVersionUID = 12323312323L;

    @ApiModelProperty("客户号")
    private List<String> caseNumbers;
    @ApiModelProperty(value = "发送时间--开始时间")
    private Date startTime;

    @ApiModelProperty(value = "发送时间--结束时间")
    private Date endTime;

    @ApiModelProperty(value = "短信类型")
    private String smsType;

    @ApiModelProperty(value = "短信状态")
    private List<Integer> sendStatuss;

    @ApiModelProperty(value = "客户姓名")
    private String customerName;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorRealName;

    @ApiModelProperty(value = "操作人id集合")
    private List<Long> operatorIds;

    @ApiModelProperty(value = "发送渠道")
    private String channel;
}

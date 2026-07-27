package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author tzl
 * @Date 2021/6/24 14:19
 * @Desc
 */
@Data
public class CallRecordResponse {

    @ApiModelProperty(value = "通话ID")
    private String callId;

    @ApiModelProperty(value = "联系人表唯一主键")
    private long contId;

    @ApiModelProperty(value = "虚拟码")
    private String virtualCode;

    @ApiModelProperty(value = "外显号码")
    private String callingNumber;

    @ApiModelProperty(value = "业务场景码")
    private String businessCode;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty(value = "消息")
    private String msg;

    @ApiModelProperty(value = "是否需要发送闪信：YES-是，NO-否")
    private String isNeedSendFlashLetter;

    @ApiModelProperty(value = "闪信短信模板")
    private String flashLetterTemplateNo;
}

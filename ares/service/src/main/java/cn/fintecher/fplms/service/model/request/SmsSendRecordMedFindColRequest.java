package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 *记录短信查询--调解案件查询催收记录
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SmsSendRecordMedFindColRequest extends SmsSendRecordRequest{
    @NotNull
    @ApiModelProperty("渠道客户唯一标识")
    private String channelCustNo;

}

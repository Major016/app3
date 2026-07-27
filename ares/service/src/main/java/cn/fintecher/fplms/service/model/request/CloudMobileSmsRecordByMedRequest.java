package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 * The type Cloud mobile sms record by med request.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CloudMobileSmsRecordByMedRequest extends CloudMobileSmsRecordRequest{

    @NotNull
    @ApiModelProperty("渠道客户唯一标识")
    private String channelCustNo;
}

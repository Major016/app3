package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;

/**
 * 短信查询(调解案件查询催收记录)
 */
@Data
@Component
public class SmsQueryRecordMedFindColRequest extends SmsQueryRecordRequest{

    @NotNull(message = "渠道客户唯一标识不能为空")
    @ApiModelProperty("渠道客户唯一标识")
    private String channelCustNo;

}

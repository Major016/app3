package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

/**
 *电话记录查询--调解案件查询催收记录
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FollowupRecordMedFindColRequest extends FollowupRecordRequest{
    @NotNull
    @ApiModelProperty("渠道客户唯一标识")
    private String channelCustNo;

}

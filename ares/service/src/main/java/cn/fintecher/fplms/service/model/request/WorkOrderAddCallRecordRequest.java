package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
public class WorkOrderAddCallRecordRequest extends AddCallRecordRequest {

    @ApiModelProperty("bpmNo")
    @NotNull(message = "工单号不能为空")
    String bpmNo;

    @ApiModelProperty("联系人关系")
    String contactRelation;

    @ApiModelProperty("手机号-1，可联号码-2")
    @NotBlank
    private String workOrderCall;

}

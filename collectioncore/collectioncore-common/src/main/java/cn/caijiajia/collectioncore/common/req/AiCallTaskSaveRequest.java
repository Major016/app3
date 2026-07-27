package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;


/**
 * @author andone1024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallTaskSaveRequest", description = "批量外呼请求实体")
public class AiCallTaskSaveRequest {

    @NotNull
    @ApiModelProperty("经营计划流水")
    private String bizSerial;

    @NotNull
    @ApiModelProperty("外呼动作流水，全局唯一,作为aicallRecord表主键")
    private String actionSerial;

    @NotNull
    @ApiModelProperty("经营引擎活动id")
    private String taskId;

    @NotNull
    @ApiModelProperty("模板code")
    private String templateCode;

    @NotNull
    @ApiModelProperty("用户id")
    private String uid;


    @ApiModelProperty("客户号")
    private String caseNumber;
}

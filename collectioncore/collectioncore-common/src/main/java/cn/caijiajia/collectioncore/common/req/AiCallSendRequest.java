package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/12 14:26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiCallSendRequest", description = "外呼模板添加请求实体")
public class AiCallSendRequest {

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

    @ApiModelProperty("手机号")
    private String phoneNumber;
}

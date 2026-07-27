package cn.caijiajia.collectioncore.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/13 17:26
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AiCallTemplateResp", description = "模板查询返回实体")
public class AiCallSendResp {

    @ApiModelProperty("流水号，全局唯一")
    private String bizserial;

    @ApiModelProperty("模板code")
    private String templateCode;

    @ApiModelProperty("用户id")
    private String uid;

    @ApiModelProperty("经营任务id")
    private String taskId;

    @ApiModelProperty("执行状态")
    private Integer execStatus;

    @ApiModelProperty("外呼状态")
    private Integer callStatus;

    @ApiModelProperty("状态明细")
    private Integer statusDetail;

    @ApiModelProperty("接通状态")
    private Integer answerStatus;
}

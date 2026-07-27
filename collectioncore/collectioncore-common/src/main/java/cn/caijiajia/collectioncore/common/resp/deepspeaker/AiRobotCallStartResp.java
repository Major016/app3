package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * 外呼机器人测试呼叫发起响应
 * 创建日期：2026/04/09
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotCallStartResp", description = "外呼机器人测试呼叫发起响应")
public class AiRobotCallStartResp {

    @ApiModelProperty(value = "外呼任务流水号")
    private String taskRecordNo;

}

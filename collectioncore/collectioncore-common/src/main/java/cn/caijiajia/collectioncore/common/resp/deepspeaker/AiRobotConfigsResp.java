package cn.caijiajia.collectioncore.common.resp.deepspeaker;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 机器人相关配置信息
 * 创建日期：2026/03/30
 * 作者：pf
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AiRobotConfigsResp", description = "机器人相关配置信息")
public class AiRobotConfigsResp {

    /**
     * 对话模型配置数据
     */
    @ApiModelProperty("对话模型配置数据")
    private List<AiRobotConfigsOptionsResp> llmId;
    /**
     * 总结模型配置数据
     */
    @ApiModelProperty("总结模型配置数据")
    private  List<AiRobotConfigsOptionsResp> summaryId;
    /**
     * 供应商配置数据
     */
    @ApiModelProperty("供应商配置数据")
    private  List<AiRobotConfigsOptionsResp>  platform;
    /**
     * 智能体配置数据
     */
    @ApiModelProperty("智能体配置数据")
    private Map<String,List<AiRobotConfigsOptionsResp>> agentId;



}

package cn.caijiajia.collectioncore.feign;

import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotConfigsOptionsResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotLlmConfigsResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.RobotPromptInfoV2Resp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * textengine feign客户端
 * @Author: pf
 * @Date: 2026/3/30 17:30
 * @Version 1.0.0
 */
@FeignClient(name = "textengine", path = "/textengine")
public interface TextEngineFeignClient {
    /**
     * 获取对话模型下拉框数据
     *
     * @param relationType 租户 DH DX KF
     * @param businessType 业务场景:DHS3BR、DHS3SF、DHS1BR、DHS1SF等
     * @return AiRobotConfigsOptionsResp 模型配置数据 key就是relation id
     */
    @GetMapping("/inner/robot/manager/get_robot_relation")
    ResultDto<List<AiRobotConfigsOptionsResp>> llmConfigs(@RequestParam("relationType") String relationType, @RequestParam("businessType") String businessType);

    /**
     * 根据模型关系id获取模型对应的提示词
     *
     * @param robotRelationUuid 模型关系id（即页面模型id）
     * @return AiRobotConfigsOptionsResp 模型配置数据 key就是relation id
     */
    @GetMapping("/inner/robot/manager/get_robot_prompt")
    ResultDto<AiRobotLlmConfigsResp> llmConfigsPrompt(@RequestParam("robotRelationUuid") String robotRelationUuid);


    /**
     * 根据类型获取机器人与模型的关系列表V2
     *
     * @param relationType relationType 关系类型:DH、DX、KF
     * @param businessType businessType 业务场景:DHS3BR、DHS3SF、DHS1BR、DHS1SF等等
     * @return 关系列表
     */
    @GetMapping(value = "/inner/robot/manager/v2/get_robot_relation")
    ResultDto<List<AiRobotConfigsOptionsResp>> getRobotRelationV2(@RequestParam("relationType") String relationType,@RequestParam("businessType") String businessType);


    /**
     * 获取模型的提示词信息V2
     *
     * @param robotRelationUuid robotRelationUuid 机器人与模型的关系uuid
     * @return 提示词信息
     */
    @GetMapping(value = "/inner/robot/manager/v2/get_robot_prompt")
    ResultDto<RobotPromptInfoV2Resp> getRobotPromptInfoV2(@RequestParam("robotRelationUuid") String robotRelationUuid);
}

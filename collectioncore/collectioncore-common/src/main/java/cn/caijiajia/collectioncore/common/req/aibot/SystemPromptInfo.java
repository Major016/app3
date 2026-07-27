package cn.caijiajia.collectioncore.common.req.aibot;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 系统提示词
 * 创建日期：2026/05/21
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "SystemPromptInfo", description = "系统提示词")
public class SystemPromptInfo {
    /**
     * 开场白
     */
    private String openingSpeech;

    /**
     * 分段flag 0: 不分段 1: 分段
     */
    private String stageFlag;

    /**
     * 分段配置
     * eg：
     * [
     *    {
     *       "stageType": "stage 1:开场确认身份",
     *       "stageDesc": "确认接听者为目标本人"
     *    },
     *    {
     *       "stageType": "stage 2:说明来电目的",
     *       "stageDesc": "说明来电目的引起客户对权益的兴趣"
     *    }
     *  ]
     */
    private List<Stage> stageConf;

    /**
     * 对话流程提示词
     */
    private String processPrompt;
}

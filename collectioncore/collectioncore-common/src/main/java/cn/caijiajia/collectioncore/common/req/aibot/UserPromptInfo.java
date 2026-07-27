package cn.caijiajia.collectioncore.common.req.aibot;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 用户提示词
 * 创建日期：2026/05/21
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "UserPromptInfo", description = "用户提示词")
public class UserPromptInfo {
    /**
     * 用户参数
     *
     */
    private List<String> userData;

    /**
     * 开场白
     */
    private String openingSpeech;

    /**
     * 对话流程
     */
    private String dialogueProcess;
}

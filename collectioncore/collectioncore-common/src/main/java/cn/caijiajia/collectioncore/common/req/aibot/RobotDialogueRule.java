package cn.caijiajia.collectioncore.common.req.aibot;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 对话规则
 * 创建日期：2026/03/26
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "RobotDialogueRule", description = "对话规则")
public class RobotDialogueRule {
    /**
     * 挂机条件
     */
    private String hangup;

    /**
     * 对话策略
     */
    private String dialogueRule;

    /**
     * 其他规则
     */
    private String otherRule;
}

package cn.caijiajia.collectioncore.common.req.deepspeaker;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件名：AiRobotDialogueStep
 * 创建日期：2025/10/27
 * 作者：guorenjie
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AiRobotDialogueStep {

    private String step;

    private String stepContent;
}

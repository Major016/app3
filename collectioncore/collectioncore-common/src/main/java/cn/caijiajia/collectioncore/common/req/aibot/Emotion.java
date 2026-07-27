package cn.caijiajia.collectioncore.common.req.aibot;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 情绪
 * 创建日期：2026/03/26
 * 作者：pf
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "Emotion", description = "情绪")
public class Emotion {
    /**
     * 情绪类型
     */
    private String emotionType;

    /**
     * 情绪code
     */
    private String emotionCode;

    /**
     * 适用场景
     */
    private String emotionScene;
}

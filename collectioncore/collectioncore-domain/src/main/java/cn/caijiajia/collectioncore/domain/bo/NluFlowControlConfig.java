package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * NluFlowControlConfig
 * @author liuxiang2640
 * @date 2024/4/30
 * description: nlu流控配置 X时间Y条
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NluFlowControlConfig {
    /**
     * nlu延迟时间（相对）
     */
    private Long delayMillis;
    /**
     * nlu限制短信条数
     */
    private Integer nluLimitCount;
    /**
     * 调用nlu接口方式，single(单条),batch（批量）
     */
    private String invokeNluType;
}

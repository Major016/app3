package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The type Asr completed bo.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AsrCompletedBo {
    /**
     * 话务流水号
     */
    private String qualitySourceKey;
    /**
     * 渠道
     */
    private String source;
}

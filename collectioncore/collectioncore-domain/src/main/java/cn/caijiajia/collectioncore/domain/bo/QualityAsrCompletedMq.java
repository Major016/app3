package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liuxiang2640
 * @date 2025/3/10
 * description: AI质检ASR结果消息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityAsrCompletedMq {

    private String qualitySourceKey;

    private String source;



}

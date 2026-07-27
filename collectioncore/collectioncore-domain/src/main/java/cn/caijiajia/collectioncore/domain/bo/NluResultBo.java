package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * NluResultBo
 * @author liuxiang2640
 * @date 2024/6/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NluResultBo {

    private List<String> lastHitConditions;

    private List<String> lastHitIds;
}

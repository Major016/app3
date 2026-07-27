package cn.caijiajia.collectioncore.common.req.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liuxiang2640
 * @date 2022/3/31
 * description: 获取质检结果请求实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityResultInfoRequest {

    private String checklist_id;

}

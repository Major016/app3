package cn.caijiajia.collectioncore.common.req.cycle;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liuxiang2640
 * @date 2022/3/31
 * description: 获取质检结果请求实体（调用循环1.0版本的质检查询接口）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityResultRequest {

    private String source_id;

}

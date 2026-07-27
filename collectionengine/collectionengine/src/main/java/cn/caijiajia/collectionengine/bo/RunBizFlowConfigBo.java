package cn.caijiajia.collectionengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/9/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RunBizFlowConfigBo {
    /**
     * 业务流key
     */
    private String bizKey;

    /**
     * 限流的重试间隔
     */
    private Integer rateLimitRetryInterval=2000;
}

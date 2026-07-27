package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallStrategyRunAgainReq {

    /**
     * 全部策略时，strategyCode值为空
     */
    private String strategyCode;

    /**
     * 补跑批次号
     */
    private String newBatchNo;

}

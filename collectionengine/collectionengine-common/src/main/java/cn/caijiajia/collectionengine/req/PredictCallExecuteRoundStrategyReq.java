package cn.caijiajia.collectionengine.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallExecuteRoundStrategyReq {

    /**
     * 全部策略时，strategyCode值为空
     */
    private String strategyCode;

    private String batchNo;

}
package cn.caijiajia.collectioncore.domain.bo;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.predictcall.PredictCallPushCaseInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallPushCaseContext {


    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 是否可执行
     */
    private boolean isExecute;

    /**
     * 推送队列
     */
    private ConcurrentLinkedQueue<PredictCallPushCaseInfo> pushQueue;

    /**
     * 推送案件的id集合
     */
    private List<Long> pushCaseIds;




}

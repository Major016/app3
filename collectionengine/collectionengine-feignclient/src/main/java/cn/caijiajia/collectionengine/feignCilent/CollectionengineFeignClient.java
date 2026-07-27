package cn.caijiajia.collectionengine.feignCilent;

import cn.caijiajia.collectionengine.req.*;
import cn.caijiajia.collectionengine.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "collectionengine" , path = "/collectionengine")
public interface CollectionengineFeignClient {

    /**
     * 获取跑批job状态
     *
     * @param currentDate
     * @param jobType
     * @return
     */
    @GetMapping("/batch/job")
    BatchJobStatusResp getBatchJobStatus(@RequestParam(value = "currentDate") String currentDate, @RequestParam(value = "jobType") String jobType);


    /**
     * 保存job
     */
    @PostMapping("/batch/job")
    void saveBatchJobStatus(@RequestBody BatchJobStatusAddReq batchJobStatusAddReq);

    /**
     * 更新job状态
     *
     * @param batchJobStatusAddReq
     */
    @PutMapping("/batch/job")
    void updateBatchJobStatus(@RequestBody BatchJobStatusAddReq batchJobStatusAddReq);


    /**
     * 执行预测外呼轮次策略
     *
     * @param predictCallExecuteRoundStrategyReq
     */
    @PostMapping("/predict/call/execute/round/strategy")
    void executePredictCallRoundStrategy(@RequestBody PredictCallExecuteRoundStrategyReq predictCallExecuteRoundStrategyReq);

    /**
     * 策略执行接口
     * @param runBizFlowReq
     */
    @PostMapping("/runbizflow")
    RunBizFlowResp runBizFlow(@RequestBody RunBizFlowReq runBizFlowReq);

    /**
     * 案件推荐接口
     *
     * @param collectorId 催收员id
     * @return CaseRecommendResp
     */
    @GetMapping("/case/recommend/{collectorId}")
    CaseRecommendResp getCaseRecommend(@PathVariable("collectorId") Long collectorId);

    /**
     * 根据caseNumber查询RecommendCaseInfo
     * @param caseNumber 案件号
     * @return RecommendCaseInfo
     */
    @GetMapping("/recommend/caseinfo")
    RecommendCaseInfoResp selectByCaseNumber(@RequestParam(value = "caseNumber") String caseNumber);

    /**
     * 根据caseNumber更新RecommendCaseInfo
     * @param recommendCaseInfoUpdateReq
     *
     */
    @PutMapping("/recommend/caseinfo")
    UpdateRecommendCaseInfoResp updateRecommendCaseInfo(@RequestBody RecommendCaseInfoUpdateReq recommendCaseInfoUpdateReq);

    /**
     * 推荐案件心跳
     *
     * @param recommendCaseHeartbeatReq req
     */
    @PutMapping("/case/recommend/heartbeat/")
    void caseRecommendHeartbeat(@RequestBody RecommendCaseHeartbeatReq recommendCaseHeartbeatReq);

    /**
     * 执行云微信策略
     *
     * @param cloudMobileWechatExecStrategyReq 包含执行策略所需信息的请求对象
     * @return 包含执行策略结果的响应对象
     */
    @PostMapping("/cloud/wechat/strategy")
     CloudMobileWechatExecStrategyResp cloudMobileWechatExecStrategy(@RequestBody CloudMobileWechatExecStrategyReq cloudMobileWechatExecStrategyReq);
}

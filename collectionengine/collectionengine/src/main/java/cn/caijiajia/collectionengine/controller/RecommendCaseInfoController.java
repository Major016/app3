package cn.caijiajia.collectionengine.controller;

import cn.caijiajia.collectionengine.req.RecommendCaseHeartbeatReq;
import cn.caijiajia.collectionengine.req.RecommendCaseInfoUpdateReq;
import cn.caijiajia.collectionengine.resp.CaseRecommendResp;
import cn.caijiajia.collectionengine.resp.RecommendCaseInfoResp;
import cn.caijiajia.collectionengine.resp.UpdateRecommendCaseInfoResp;
import cn.caijiajia.collectionengine.service.RecommendCaseInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/12
 */
@RestController
public class RecommendCaseInfoController {
    @Autowired
    private RecommendCaseInfoService recommendCaseInfoService;

    /**
     * 根据caseNumber查询RecommendCaseInfo
     * @param caseNumber 案件号
     * @return RecommendCaseInfo
     */
    @GetMapping("/recommend/caseinfo")
    public RecommendCaseInfoResp selectByCaseNumber(@RequestParam(value = "caseNumber") String caseNumber) {
        return recommendCaseInfoService.selectByCaseNumber(caseNumber);
    }

    /**
     * 根据caseNumber更新RecommendCaseInfo
     * @param recommendCaseInfoUpdateReq
     *
     */
    @PutMapping("/recommend/caseinfo")
    public UpdateRecommendCaseInfoResp updateRecommendCaseInfo(@RequestBody @Valid RecommendCaseInfoUpdateReq recommendCaseInfoUpdateReq) {
       return recommendCaseInfoService.updateRecommendCaseInfo(recommendCaseInfoUpdateReq);
    }

    /**
     * 案件推荐接口
     *
     * @param collectorId 催收员id
     * @return CaseRecommendResp
     */
    @GetMapping("/case/recommend/{collectorId:\\d+}")
    public CaseRecommendResp getCaseRecommend(@PathVariable("collectorId") Long collectorId) {
        return recommendCaseInfoService.getCaseRecommend(collectorId);
    }

    /**
     * 推荐案件心跳
     *
     * @param recommendCaseHeartbeatReq req
     */
    @PutMapping("/case/recommend/heartbeat")
    public void caseRecommendHeartbeat(@Valid @RequestBody RecommendCaseHeartbeatReq recommendCaseHeartbeatReq) {
        recommendCaseInfoService.caseRecommendHeartbeat(recommendCaseHeartbeatReq);
    }

}

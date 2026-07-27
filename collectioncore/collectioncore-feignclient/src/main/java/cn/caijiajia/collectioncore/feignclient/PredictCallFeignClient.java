package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.req.PredictCallPushCaseInfoAddReq;
import cn.caijiajia.collectioncore.common.req.PredictSaveStrategyReq;
import cn.caijiajia.collectioncore.common.req.PredictUpdateStrategyReq;
import cn.caijiajia.collectioncore.common.resp.PredictListStrategyResp;
import cn.caijiajia.collectioncore.common.resp.PredictStrategyDetailResp;
import cn.caijiajia.collectioncore.common.vo.PredictCallRoundStrategyVo;
import cn.caijiajia.collectioncore.common.vo.PredictCallStrategyVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface PredictCallFeignClient {

    /**
     * 查询启用状态的策略
     * @return
     */
    @GetMapping("/predict/call/enabled/strategyList")
    List<PredictCallStrategyVo> listEnabledStrategy(@RequestParam(value = "strategyCode") String strategyCode);

    /**
     * 保存预测外呼推送推送案件
     * @param predictCallPushCaseInfoAddReqs
     */
    @PostMapping("/predict/call/push/case/info")
    void saveCase(@RequestBody List<PredictCallPushCaseInfoAddReq> predictCallPushCaseInfoAddReqs);


    /**
     * 查询轮次策略
     * @param strategyCode
     * @return
     */
    @GetMapping("/predict/call/round/strategyList")
    List<PredictCallRoundStrategyVo> listRoundStrategy(@RequestParam(value = "strategyCode") String strategyCode);

    /**
     * 查询策略列表
     *
     * @param strategyName 策略名称
     * @param ruleCode     规则码
     * @param status       状态
     * @param tenantCode   渠道编码
     * @param pageNum      页码
     * @param pageSize     每页大小
     * @return PredictListStrategyResp
     */
    @GetMapping("/predict/call/strategyList")
    PredictListStrategyResp listStrategy(@RequestParam(value = "strategyName", required = false) String strategyName,
                                         @RequestParam(value = "ruleCode", required = false) String ruleCode,
                                         @RequestParam(value = "status", required = false) String status,
                                         @RequestParam(value = "tenantCode", required = false) String tenantCode,
                                         @RequestParam(value = "pageNum") Integer pageNum,
                                         @RequestParam(value = "pageSize") Integer pageSize);

    /**
     * 预测外呼策略新增
     *
     * @param predictSaveStrategyReq predictSaveStrategyReq
     */
    @PostMapping("/predict/call/strategy")
    void saveStrategy(@RequestBody PredictSaveStrategyReq predictSaveStrategyReq);

    /**
     * 预测外呼策略更新
     *
     * @param predictUpdateStrategyReq predictUpdateStrategyReq
     */
    @PutMapping("/predict/call/strategy")
    void updateStrategy(@RequestBody PredictUpdateStrategyReq predictUpdateStrategyReq);

    /**
     * 预测外呼查询策略详情
     *
     * @param id id
     * @return PredictStrategyDetailResp
     */
    @GetMapping("/predict/call/strategy/detail/{id}")
    PredictStrategyDetailResp getStrategyDetail(@PathVariable("id") Long id);

}

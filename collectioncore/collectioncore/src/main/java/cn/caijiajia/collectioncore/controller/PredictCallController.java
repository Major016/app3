package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.common.resp.PredictListStrategyResp;
import cn.caijiajia.collectioncore.common.resp.PredictStrategyDetailResp;
import cn.caijiajia.collectioncore.common.vo.PredictCallRoundStrategyVo;
import cn.caijiajia.collectioncore.common.vo.PredictCallStrategyVo;
import cn.caijiajia.collectioncore.service.predictcall.PredictCallRoundStrategyService;
import cn.caijiajia.collectioncore.service.predictcall.PredictCallService;
import cn.caijiajia.collectioncore.service.predictcall.PredictCallStopStrategyService;
import cn.caijiajia.collectioncore.service.predictcall.PredictCallStrategyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/predict/call")
public class PredictCallController {

    @Autowired
    private PredictCallService predictCallService;

    @Autowired
    private PredictCallStrategyService predictCallStrategyService;

    @Autowired
    private PredictCallRoundStrategyService predictCallRoundStrategyService;

    @Autowired
    private PredictCallStopStrategyService predictCallStopStrategyService;


    /**
     * 查询启用状态的策略
     * @return
     */
    @GetMapping("/enabled/strategyList")
    public List<PredictCallStrategyVo> listEnabledStrategy(@RequestParam("strategyCode") String strategyCode){
        return predictCallStrategyService.listEnabledStrategy(strategyCode);
    }


    /**
     * 查询策略列表
     * @param predictCallStrategyReq
     */
    @GetMapping("/strategyList")
    public PredictListStrategyResp listStrategy(PredictCallStrategyReq predictCallStrategyReq){
        return predictCallStrategyService.listStrategy(predictCallStrategyReq);
    }

    /**
     * 保存预测外呼推送推送案件
     *
     * @param predictCallPushCaseInfoAddReqs predict call push case info 添加请求
     */
    @PostMapping("/push/case/info")
    public void saveCase(@RequestBody List<PredictCallPushCaseInfoAddReq> predictCallPushCaseInfoAddReqs){
        predictCallService.saveCase(predictCallPushCaseInfoAddReqs);
    }

    /**
     * 查询轮次策略
     * @param strategyCode
     * @return
     */
    @GetMapping("/round/strategyList")
    public List<PredictCallRoundStrategyVo> listRoundStrategy(@RequestParam(value = "strategyCode") String strategyCode){
        return predictCallRoundStrategyService.listRoundStrategy(strategyCode);
    }

    /**
     * 预测外呼策略新增
     * @param predictSaveStrategyReq
     * @return
     */
    @PostMapping("/strategy")
    public void saveStrategy(@RequestBody PredictSaveStrategyReq predictSaveStrategyReq){
        predictCallStrategyService.saveStrategy(predictSaveStrategyReq);
    }

    /**
     * 预测外呼策略更新
     *
     * @param PredictUpdateStrategyReq
     */
    @PutMapping("/strategy")
    public void updateStrategy(@RequestBody @Validated PredictUpdateStrategyReq PredictUpdateStrategyReq){
        predictCallStrategyService.updateStrategy(PredictUpdateStrategyReq);
    }

    /**
     * 预测外呼查询策略详情
     *
     * @param id
     * @return
     */
    @GetMapping("/strategy/detail/{id}")
    public PredictStrategyDetailResp getStrategyDetail(@PathVariable("id") Long id){
        return predictCallStrategyService.getStrategyDetail(id);
    }

    /**
     * 再次运行 Predict 调用策略
     *
     * @param predictCallStrategyRunAgainReq 预测调用策略 run again req
     */
    @PostMapping("/run/again/strategy")
    public void runAgainPredictCallStrategy(@RequestBody PredictCallStrategyRunAgainReq predictCallStrategyRunAgainReq){
        predictCallService.runAgainPredictCallStrategy(predictCallStrategyRunAgainReq.getStrategyCode(), predictCallStrategyRunAgainReq.getNewBatchNo());
    }


    /**
     * 获取停止类型
     *
     * @param ruleCode  规则代码
     * @param phoneCode 电话代码
     * @return 字符串
     */
    @GetMapping("/getPredictCallStopStrategyConf")
    public String getStopType(@RequestParam("ruleCode") String ruleCode, @RequestParam("phoneCode") String phoneCode){
        return predictCallStopStrategyService.getStopType(ruleCode, phoneCode);
    }

}

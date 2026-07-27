package cn.fintecher.fplms.service.feign;

import cn.caijiajia.collectioncore.common.req.aisms.AiSmsRecordQueryRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordDetailResp;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsRecordListResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.fintecher.fplms.common.model.request.PredictCallStrategyRunAgainReq;
import cn.fintecher.fplms.common.model.request.PredictStopCallReq;
import cn.fintecher.fplms.common.model.response.PredictStopCallResp;
import cn.fintecher.fplms.service.model.request.AiCallRecordOutRequest;
import cn.fintecher.fplms.service.model.request.SendWorkPhoneMsgRequest;
import cn.fintecher.fplms.service.model.response.AiCallRecordOutResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "collectioncore", path = "collectioncore")
public interface CollectionCoreFeignClient {

    @PostMapping("/predict/call/run/again/strategy")
    public void runAgainPredictCallStrategy(@RequestBody PredictCallStrategyRunAgainReq predictCallStrategyRunAgainReq);


    @GetMapping("/predict/call/getPredictCallStopStrategyConf")
    public String getStopType(@RequestParam("ruleCode") String ruleCode, @RequestParam("phoneCode") String phoneCode);


    @PostMapping("/predict/stopCall")
    public PredictStopCallResp dealStopCall(@RequestBody List<PredictStopCallReq> reqList);

    @PostMapping("workphone/msg")
    void sendWorkPhoneMsg(@RequestBody SendWorkPhoneMsgRequest request);

    /**
     * 查询Ai催记
     *
     * @param aiCallRecordOutRequest req
     * @return AiCallRecordOutResponse res
     */
    @PostMapping("/aiCallRecord/getRecord")
    AiCallRecordOutResponse getAiCallRecord(@RequestBody AiCallRecordOutRequest aiCallRecordOutRequest);

    /**
     * 交互短信流水查询
     * @param condition req
     * @return 短信流水
     */
    @PostMapping("/ai/sms/record/page")
    public ResultDto<PageBean<AiSmsRecordListResp>> getRecord(@RequestBody @Validated AiSmsRecordQueryRequest condition);

    /**
     * 查询交互短信详细信息以及会话上下文数据
     * @param id id
     * @return 数据
     */
    @GetMapping("/ai/sms/record/detail")
    public ResultDto<AiSmsRecordDetailResp> getRecordDetail(@RequestParam(value = "id", required = true) Long id);
}

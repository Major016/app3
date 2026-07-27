package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.req.AsrTextReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordByUidsReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordReq;
import cn.caijiajia.collectioncore.common.resp.AsrText;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.SmsRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface QualityFeignClient {

    @PostMapping(value = "/quality/asr/result")
    ResultDto<List<AsrText>> asrTextResult(@RequestBody AsrTextReq req);

    @PostMapping(value = "/quality/sms/result")
    ResultDto<PageBean<SmsRecordResp>> smsRecordQuery(@RequestBody SmsRecordReq req);

    /**
     * 根据uids获取短信记录查询
     *
     * @param req SmsRecordByUidsReq
     * @return ResultDto<PageBean<SmsRecordResp>
     */
    @PostMapping(value = "/quality/sms/result/byuids")
    ResultDto<PageBean<SmsRecordResp>> smsRecordByUidsQuery(@RequestBody SmsRecordByUidsReq req);
}

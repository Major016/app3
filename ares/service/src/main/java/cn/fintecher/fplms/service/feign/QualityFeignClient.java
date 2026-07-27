package cn.fintecher.fplms.service.feign;

import cn.caijiajia.collectioncore.common.req.SmsRecordByUidsReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordReq;
import cn.caijiajia.collectioncore.common.resp.SmsRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.fintecher.fplms.service.model.response.ResultDto;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import cn.fintecher.fplms.service.model.AsrText;
import cn.fintecher.fplms.service.model.request.AsrTextReq;

import java.util.List;

/**
 * @author liuyafei
 */
@FeignClient(name = "collectioncore", path = "/collectioncore")
public interface QualityFeignClient {

    @PostMapping(value = "/quality/asr/result")
    ResultDto<List<AsrText>> asrTextResult(@RequestBody AsrTextReq req);

    @PostMapping("/quality/sms/result")
    public ResultDto<PageBean<SmsRecordResp>> smsRecordQuery(@RequestBody@Validated SmsRecordReq req);

    @PostMapping(value = "/quality/sms/result/byuids")
    ResultDto<PageBean<SmsRecordResp>> smsRecordByUidsQuery(@RequestBody SmsRecordByUidsReq req);
}

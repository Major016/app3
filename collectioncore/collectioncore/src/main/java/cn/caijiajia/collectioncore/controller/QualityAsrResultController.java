package cn.caijiajia.collectioncore.controller;

import cn.caijiajia.collectioncore.common.req.AsrTextReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordByUidsReq;
import cn.caijiajia.collectioncore.common.req.SmsRecordReq;
import cn.caijiajia.collectioncore.common.resp.AsrText;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.SmsRecordResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.service.quality.QualityAsrResultService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @author liuxiang2640
 * @date 2022/4/15
 * description: 录音ASR文本查询服务
 */
@Api(tags = "录音ASR文本查询服务")
@RequestMapping("/quality")
@RestController
public class QualityAsrResultController {

    @Autowired
    private QualityAsrResultService qualityResultService;


    @PostMapping("/asr/result")
    @ApiOperation("asr文本查询")
    public ResultDto<List<AsrText>> asrTextResult(@RequestBody AsrTextReq req) {
        return new ResultDto().setData(qualityResultService.queryAsrResult(req));
    }

    @PostMapping("/sms/result")
    @ApiOperation("短信记录查询")
    public ResultDto<PageBean<SmsRecordResp>> smsRecordQuery(@RequestBody@Validated SmsRecordReq req) {
        return new ResultDto().setData(qualityResultService.smsRecordQuery(req));
    }

    /**
     * 根据uids查询短信记录
     * @param req SmsRecordByUidsReq
     * @return  ResultDto<PageBean<SmsRecordResp>>
     */
    @PostMapping("/sms/result/byuids")
    @ApiOperation("根据uids获取短信记录查询")
    public ResultDto<PageBean<SmsRecordResp>> smsRecordByUidsQuery(@RequestBody@Validated SmsRecordByUidsReq req) {
        return new ResultDto().setData(qualityResultService.smsRecordQuery(req));
    }


}

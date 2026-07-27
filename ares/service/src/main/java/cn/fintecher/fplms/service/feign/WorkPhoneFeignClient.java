package cn.fintecher.fplms.service.feign;

import cn.caijiajia.collectioncore.common.req.MsgInfoReq;
import cn.caijiajia.collectioncore.common.req.cycle.CallInfoReq;
import cn.caijiajia.collectioncore.common.resp.PcPhoneMsgResp;
import cn.caijiajia.collectioncore.common.resp.PcPhoneRecordingResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.fintecher.fplms.common.model.request.WorkPhoneFeignClientRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * WorkPhoneFeignClient
 */
@FeignClient(name = "collectioncore", path = "/collectioncore")
public interface WorkPhoneFeignClient {

    /**
     * 拨打电话
     * @param request
     */
    @PostMapping("/workphone/call")
    void call(@RequestBody WorkPhoneFeignClientRequest request);

    /**
     * 获取短信记录
     * @param var1
     * @return
     */
    @PostMapping({"/workphone/msg/list"})
    ResultDto<List<PcPhoneMsgResp>> getPhoneMsgList(@RequestBody MsgInfoReq var1);

    /**
     * 获取通话记录
     * @param var1
     * @return
     */
    @PostMapping({"/workphone/call/list"})
    ResultDto<List<PcPhoneRecordingResp>> getCallList(@RequestBody CallInfoReq var1);
}

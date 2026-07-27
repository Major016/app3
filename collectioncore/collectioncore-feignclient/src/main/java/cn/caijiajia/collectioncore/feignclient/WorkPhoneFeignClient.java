package cn.caijiajia.collectioncore.feignclient;

import cn.caijiajia.collectioncore.common.ServiceConstant;
import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.common.req.cycle.CallInfoReq;
import cn.caijiajia.collectioncore.common.resp.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

/**
 * @author admin
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface WorkPhoneFeignClient {

    @PostMapping("/workphone/shutdownOrRestart")
    ResultDto shutdownOrRestart(@RequestBody WorkPhoneShutdownOrRestartReq shutdownOrRestartReq);

    /**
     * 工作手机输入项
     * http://wiki.caijj.net/pages/viewpage.action?pageId=255765327
     *
     * @return 工作手机，当日客户最后一次回复后经办发送短信的次数
     */
    @GetMapping("/workphone/msg/replyCount/{phone}")
    String replyCount(@PathVariable("phone") String phone);

    @PostMapping("/workphone/msg/list")
    public ResultDto<List<PcPhoneMsgResp>> getPhoneMsgList(@RequestBody MsgInfoReq req);

    @PostMapping("/workphone/call/list")
    public ResultDto<List<PcPhoneRecordingResp>> getCallList(@RequestBody CallInfoReq req);

    /**
     * 奥创工作手机云短信会话推送接口
     * @param req 参数
     * @return ResultDto
     */
    @PostMapping("/workphone/cloud/msg/session")
    ResultDto pushMsgSession(@RequestBody @Valid CloudWorkPhoneMsgSessionReq req);

    /**
     * 查询通话记录
     *
     * @param req 要求
     * @return 列表<工作电话记录>
     */
    @GetMapping("/workphone/call/record")
    List<WorkPhoneCallRecordResp> queryCallRecords(@SpringQueryMap WorkPhoneCallRecordReq req);

    /**
     * 工作手机外呼
     *
     * @param workPhoneCallReq 请求体
     * @return 奥创taskId
     */
    @PostMapping("/workphone/call")
    String call(@RequestBody @Valid WorkPhoneCallReq workPhoneCallReq);

    /**
     * 统计当日工作手机发送的短信计费
     *
     * @param req req
     * @return WorkPhoneSmsCountResp
     */
    @ApiOperation("统计当日工作手机发送的短信计费")
    @PostMapping("/workphone/sms/today/count")
    WorkPhoneSmsCountResp getWorkPhoneSmsTodayCount(@RequestBody @Valid WorkPhoneSmsCountReq req);
}

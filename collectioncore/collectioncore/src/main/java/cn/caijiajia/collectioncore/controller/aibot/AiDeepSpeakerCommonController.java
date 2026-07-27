package cn.caijiajia.collectioncore.controller.aibot;

import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiDeepSpeakerCallNumberResp;
import cn.caijiajia.collectioncore.service.deepspeaker.AiDeepSpeakerCommonService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文件名：AiDeepSpeakerCommonController
 * 创建日期：2025/5/15
 * 作者：wangtianqi
 */
@RestController
@RequestMapping("/deepspeaker")
@Api(tags = "DeepSpeaker基础服务")
public class AiDeepSpeakerCommonController {

    @Autowired
    private AiDeepSpeakerCommonService aiDeepSpeakerCommonService;

    /**
     * 获取软电话分机号码
     * @return AiDeepSpeakerCallNumberResp 分机号码
     */
    @GetMapping("/call_number")
    public ResultDto<AiDeepSpeakerCallNumberResp> callNumber() {
        AiDeepSpeakerCallNumberResp callNumber = aiDeepSpeakerCommonService.callNumber();
        return ResultDto.success(callNumber);
    }




}
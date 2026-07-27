package cn.caijiajia.collectioncore.controller.aisms;

import cn.caijiajia.collectioncore.common.req.aisms.AiSmsDoSendRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsSendRequest;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.vo.KeyValueItem;
import cn.caijiajia.collectioncore.domain.bo.AiCallMobileInfoBo;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.aisms.AiSmsActionService;
import cn.caijiajia.messagecenterconf.common.response.sms.SmsTemplateInfoResp;
import cn.caijiajia.messagecenterconf.feignclient.MessagecenterconfSmsFeignClient;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 交互式短信交互模块接口
 *
 * @author liuxiang2640
 * @date 2024/4/24
 * description: 交互式短信交互模块接口
 */
@RestController
@Slf4j
@Api(tags = "交互式短信交互模块接口")
@RequestMapping("/ai/sms/action")
public class AiSmsActionController {

    @Resource
    private AiSmsActionService aiSmsActionService;
    @Resource
    private CollectionCoreService collectionCoreService;
    @Resource
    private MessagecenterconfSmsFeignClient messagecenterconfSmsFeignClient;

    /**
     * 短信发送触发接口，上游调用触发
     *
     * @param aiSmsSendRequest req
     * @return 会话结果
     */
    @ApiOperation("短信发送触发接口，上游调用触发")
    @PostMapping(value = "/send")
    public ResultDto<String> send(@RequestBody @Validated AiSmsSendRequest aiSmsSendRequest) {
        log.info("aiSmsSendRequest:{}", JSON.toJSONString(aiSmsSendRequest));
        String sessionId = aiSmsActionService.send(aiSmsSendRequest);
        return new ResultDto().setData(sessionId);
    }

    /**
     * 短信发送接口，交互式短信的经营计划调
     *
     * @param aiSmsDoSendRequest req
     * @return result
     */
    @ApiOperation("短信发送接口，交互式短信的经营计划调用")
    @PostMapping(value = "/dosend")
    public ResultDto doSend(@RequestBody @Validated AiSmsDoSendRequest aiSmsDoSendRequest) {
        log.info("aiSmsDoSendRequest:{}", JSON.toJSONString(aiSmsDoSendRequest));
        aiSmsActionService.doSend(aiSmsDoSendRequest);
        return new ResultDto();
    }


    /**
     * 通知中心短信模板列表查询接口（交互式短信经营计划使用doSend动作接口使用）
     *
     * @return 通知中心短信模板列表
     */
    @ApiOperation("通知中心短信模板列表查询接口")
    @GetMapping(value = "/template/list")
    public ResultDto templateList() {
        return new ResultDto().setData(messagecenterconfSmsFeignClient.listOnlineTemplates());
    }

    /**
     * 通知中心短信模板参数查询接口（交互式短信经营计划使用doSend动作接口使用）
     *
     * @param templateCode 短信模板号
     * @return 该模板下的参数
     */
    @ApiOperation("通知中心短信模板参数查询接口")
    @GetMapping(value = "/template/param")
    public ResultDto templateParam(@RequestParam String templateCode) {
        ResultDto result = new ResultDto();
        SmsTemplateInfoResp templateDetail = messagecenterconfSmsFeignClient.getTemplateByCode(templateCode);
        log.info("templateCode:{},templateDetail:{}",templateCode,JSON.toJSONString(templateDetail));
        if (templateDetail == null) {
            return result;
        }
        List<KeyValueItem> keys = aiSmsActionService.convertSmsParams(templateDetail.getParamsList(), templateDetail.getContent());
        return result.setData(keys);
    }

    /**
     * 查询该uid下手机号信息
     * @param uid uid
     * @param outboundTarget cn.caijiajia.collectioncore.domain.enums.AiTaskOutboundObjectTypeEnum
     * @return 手机号
     */
    @ApiOperation("查询该uid下手机号信息")
    @GetMapping(value = "/getPhone")
    public ResultDto getPhone(@RequestParam String uid,@RequestParam String outboundTarget) {
        ResultDto result = new ResultDto();
        AiCallMobileInfoBo mobileInfo = collectionCoreService.getMobileInfo(uid, outboundTarget);
        return result.setData(mobileInfo.getMobile());
    }


}

package cn.caijiajia.aresplus.controller.sms;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.sms.SmsSendService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.sms.SendFlashLetterRequest;
import cn.caijiajia.aresplus.dto.req.sms.SendSmsRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/8
 */
@Slf4j
@RestController
@RequestMapping("/api/smsTemplate")
@Api(value = "短信模板和发送")
public class SmsSendController {

    @Autowired
    private SmsSendService smsSendService;

    @PostMapping("/sendSms")
    @ApiOperation(value = "执行页中发送短信的功能", notes = "执行页中发送短信的功能")
    public CommonResult sendSms(@RequestBody SendSmsRequest smsTemplateRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        log.debug("REST request to sendSms,{}", smsTemplateRequest);
        return smsSendService.sendMessageRecord(smsTemplateRequest, userModel);
    }

    /**
     * 发送闪信
     *
     * @param req req
     * @return CommonResult<?>
     */
    @ApiOperation(value = "发送闪信", notes = "发送闪信")
    @PostMapping("/sendFlashLetter")
    public CommonResult<?> sendFlashLetter(@Valid @RequestBody SendFlashLetterRequest req) {
        return smsSendService.sendFlashLetter(req);
    }
}

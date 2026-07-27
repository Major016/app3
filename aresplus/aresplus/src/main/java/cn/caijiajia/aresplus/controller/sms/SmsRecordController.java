package cn.caijiajia.aresplus.controller.sms;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.sms.SmsSendService;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.sms.QuerySmsRecordRequest;
import cn.caijiajia.aresplus.dto.req.sms.SendFlashLetterRequest;
import cn.caijiajia.aresplus.dto.req.sms.SendSmsRequest;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.sms.QuerySmsRecordResp;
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
 * 短信
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/8/8
 */
@Slf4j
@RestController
@RequestMapping("/api/smsRecord")
@Api(value = "短信模板和发送")
public class SmsRecordController {

    @Autowired
    private SmsSendService smsSendService;

    /**
     * 获取短信流水记录
     * @param req QuerySmsRecordRequest
     * @return PageResponse<QuerySmsRecordResp>
     */
    @PostMapping("/querySms")
    @ApiOperation(value = "获取短信流水记录", notes = "获取短信流水记录")
    public PageResponse<QuerySmsRecordResp> querySms(@RequestBody QuerySmsRecordRequest req) {
        return smsSendService.querySms(req);
    }

}

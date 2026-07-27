package cn.caijiajia.themis.controller.sms;

import cn.caijiajia.themis.application.service.sms.SmsService;
import cn.caijiajia.themis.dto.req.sms.SmsRecordQueryReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.sms.SmsRecordResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * SmsController
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/sms")
@Api(value = "短信相关接口")
public class SmsController {
    @Resource
    private SmsService smsService;

    /**
     * 短信记录分页查询
     *
     * @param req req
     * @return CommonResp<PageResp<SmsRecordResp>>
     */
    @PostMapping("/record")
    @ApiOperation(value = "短信记录分页查询", notes = "短信记录分页查询")
    public CommonResp<PageResp<SmsRecordResp>> querySmsRecordPage(@RequestBody SmsRecordQueryReq req) {
        return CommonResp.ok(smsService.querySmsRecordPage(req));
    }

}

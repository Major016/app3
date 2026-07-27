package cn.caijiajia.aresplus.controller.sms;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.service.sms.SmsTemplateService;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.sms.SmsTemplateResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

@RestController
@RequestMapping("/api/smsTemplate")
public class SmsTemplateController {


    @Autowired
    private SmsTemplateService smsService;



    @ApiOperation(value = "by渠道查出所有可以使用短信模板信息", notes = "查出所有的短信模板信息")
    @GetMapping(value = "/getOriginalSmsTemplate")
    public CommonResult getOriginalSmsTemplate(@RequestParam("overDueDays") Integer overDueDays,
                                               @RequestParam("mobileType") String mobileType,
                                               @RequestParam("contId") Long contId,
                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        return CommonResultUtil.success(smsService.getOriginalSmsTemplate(overDueDays, mobileType, contId, userModel));
    }


    @ApiOperation(value = "查出当前用户私有短信模板信息", notes = "查出所有的短信模板信息")
    @GetMapping(value = "/getAoChuangSmsTemplate")
    public CommonResult getAoChuangSmsTemplate(@RequestParam("overDueDays") Integer overDueDays,
                                               @RequestParam("mobileType") String mobileType,
                                               @RequestParam("contId") Long contId,
                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        return CommonResultUtil.success(smsService.getAoChuangSmsTemplate(overDueDays, mobileType, contId, userModel));
    }


    /**
     * 获取当前用户云手机短信模板信息
     * 该接口用于查询所有与当前用户相关的短信模板信息，可以根据逾期天数和合同ID进行筛选
     *
     * @param overDueDays 逾期天数，用于筛选短信模板
     * @param contId 合同ID，用于进一步筛选短信模板
     * @param userModel 当前操作者用户模型，通过此参数获取当前用户信息，用于查询与用户相关的短信模板
     * @return 返回一个CommonResult对象，其中包含SmsTemplateResponse类型的对象，用于表示查询结果
     */
    @ApiOperation(value = "查出当前用户云手机短信模板信息", notes = "查出所有的短信模板信息")
    @GetMapping(value = "/getCloudMobileSmsTemplate")
    public CommonResult<SmsTemplateResponse> getCloudMobileSmsTemplate(@RequestParam("overDueDays") Integer overDueDays,
                                                                       @RequestParam("contId") Long contId,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        return CommonResultUtil.success(smsService.getCloudMobileSmsTemplate(overDueDays, contId, userModel));
    }

}

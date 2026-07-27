package cn.caijiajia.themis.controller.law;

import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.job.law.impl.LawSmsSendStatusCheckService;
import cn.caijiajia.themis.application.service.law.LawSmsService;
import cn.caijiajia.themis.domain.config.SmsTemplateConfig;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.vo.law.SmsTemplateVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * The type Law sms controller.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /10/8
 */
@Slf4j
@RestController
@RequestMapping("/sms")
@Api(value = "短信相关接口")
public class LawSmsController {
    @Resource
    private LawSmsService lawSmsService;

    @Resource
    private LawSmsSendStatusCheckService lawSmsSendStatusCheckService;

    /**
     * Query template common resp.
     *
     * @param batchNo the batch no
     * @return the common resp
     */
    @GetMapping("/template")
    @ApiOperation(value = "批次模板查询", notes = "批次模板查询")
    public CommonResp<List<SmsTemplateConfig>> queryTemplate(@RequestParam("batchNo") String batchNo){
        return CommonResp.ok(lawSmsService.getSmsTemplateByBatchNo(batchNo));
    }

    /**
     * Query template by order no common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @GetMapping("/case/template")
    @ApiOperation(value = "案件模板查询", notes = "案件模板查询")
    public CommonResp<SmsTemplateVO> queryTemplateByOrderNo(@RequestParam("orderNo") String orderNo){
        return CommonResp.ok(lawSmsService.getSmsTemplateByOrderNo(orderNo));
    }

    /**
     * Send batch sms common resp.
     *
     * @param batchNo the batch no
     * @return the common resp
     */
    @ApiOperation(value = "批次短信发送", notes = "批次短信发送")
    @ResourceAuth(resourceId = 806)
    @PostMapping("/send/batch")
    public CommonResp<?> sendBatchSms(@RequestParam("batchNo") String batchNo) {
        lawSmsService.sendBatchSms(batchNo);
        return CommonResp.ok();
    }

    /**
     * Send case sms common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ApiOperation(value = "案件短信发送", notes = "案件短信发送")
    @ResourceAuth(resourceId = 851)
    @PostMapping("/send/case")
    public CommonResp<?> sendCaseSms(@RequestParam("orderNo") String orderNo) {
        lawSmsService.sendCaseSms(orderNo);
        return CommonResp.ok();
    }

    /**
     * 案件短信重新发送
     *
     * @param createdAtStr 创建时间
     * @return CommonResp<?>
     */
    @ApiOperation(value = "案件短信重新发送", notes = "案件短信重新发送")
    @ResourceAuth(resourceId = 851)
    @PostMapping("/resend/case")
    public CommonResp<?> resendCaseSms(@RequestParam("createdAtStr") String createdAtStr) {
        lawSmsService.resendCaseSms(createdAtStr);
        return CommonResp.ok();
    }

    /**
     * Check status common resp.
     *
     * @param shardingTotal the sharding total
     * @param shardingItem  the sharding item
     * @return the common resp
     */
    @GetMapping("/send/check")
    @ApiOperation(value = "发送结果check", notes = "发送结果check")
    public CommonResp checkStatus(@RequestParam("shardingTotal") Integer shardingTotal,@RequestParam("shardingItem") Integer shardingItem){
        lawSmsSendStatusCheckService.run(ShardingContext.builder().shardingTotal(shardingTotal).shardingItem(shardingItem).build());
        return CommonResp.ok();
    }

}

package cn.caijiajia.themis.controller.asset;

import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.asset.AssetSmsService;
import cn.caijiajia.themis.dto.req.asset.AssetBatchNoReq;
import cn.caijiajia.themis.dto.req.asset.AssetCaseInfoQueryReq;
import cn.caijiajia.themis.dto.req.asset.AssetCaseSendSmsReq;
import cn.caijiajia.themis.dto.req.asset.AssetOrderNoReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.asset.AssetSendMultipleCaseSmsCountResp;
import cn.caijiajia.themis.dto.vo.law.SmsTemplateVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 资产包短信相关接口
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/asset/sms")
@Api(value = "资产包短信相关接口")
public class AssetSmsController {
    @Resource
    private AssetSmsService assetSmsService;

    /**
     * 资产包模板查询
     *
     * @param batchNo the batch no
     * @return the common resp
     */
    @ApiOperation(value = "资产包模板查询", notes = "资产包模板查询")
    @GetMapping("/batch/template")
    public CommonResp<List<SmsTemplateVO>> queryTemplate(@RequestParam("batchNo") String batchNo) {
        return CommonResp.ok(assetSmsService.getSmsTemplateByBatchNo(batchNo));
    }

    /**
     * 案件模板查询
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ApiOperation(value = "案件模板查询", notes = "案件模板查询")
    @GetMapping("/case/template")
    public CommonResp<SmsTemplateVO> queryTemplateByOrderNo(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetSmsService.getSmsTemplateByOrderNo(orderNo));
    }

    /**
     * 资产包短信发送
     *
     * @param req req
     * @return the common resp
     */
    @ApiOperation(value = "资产包短信发送", notes = "资产包短信发送")
    @ResourceAuth(resourceId = 1055)
    @PostMapping("/send/batch")
    public CommonResp<?> sendBatchSms(@Valid @RequestBody AssetBatchNoReq req) {
        assetSmsService.sendBatchSms(req.getBatchNo());
        return CommonResp.ok();
    }

    /**
     * Send case sms common resp.
     *
     * @param req req
     * @return the common resp
     */
    @ApiOperation(value = "案件短信发送", notes = "案件短信发送")
    @ResourceAuth(resourceId = 1071)
    @PostMapping("/send/case")
    public CommonResp<?> sendCaseSms(@Valid @RequestBody AssetOrderNoReq req) {
        assetSmsService.sendCaseSms(req);
        return CommonResp.ok(null);
    }

    /**
     * 案件批量发送短信统计
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "案件批量发送短信统计", notes = "案件批量发送短信统计")
    @ResourceAuth(resourceId = 1071)
    @PostMapping("/send/multiple/case/count")
    public CommonResp<AssetSendMultipleCaseSmsCountResp> sendMultipleCaseCount(@Valid @RequestBody AssetCaseInfoQueryReq req) {
        return CommonResp.ok(assetSmsService.sendMultipleCaseCount(req));
    }

    /**
     * 案件批量发送短信
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "案件批量发送短信", notes = "案件批量发送短信")
    @ResourceAuth(resourceId = 1071)
    @PostMapping("/send/multiple/case")
    public CommonResp<?> sendMultipleCase(@Valid @RequestBody AssetCaseSendSmsReq req) {
        assetSmsService.sendMultipleCase(req);
        return CommonResp.ok(null);
    }

}

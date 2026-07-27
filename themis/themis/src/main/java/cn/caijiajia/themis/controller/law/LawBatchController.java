package cn.caijiajia.themis.controller.law;

import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.law.*;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.service.tag.TagService;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.SmsStatus;
import cn.caijiajia.themis.domain.enums.SmsType;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.LawBatchEntrustReq;
import cn.caijiajia.themis.dto.req.law.LawBatchInfoQueryReq;
import cn.caijiajia.themis.dto.req.law.LawBatchRecycleReq;
import cn.caijiajia.themis.dto.req.law.LawTagBatchReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.LawBatchInfoResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * The type Law batch controller.
 *
 * @Author dengyuanshuai
 * @Description 批次管理相关接口
 * @Date 2023 /9/6
 */
@Slf4j
@RestController
@RequestMapping("/batch")
@Api(value = "批次管理相关接口")
public class LawBatchController {
    @Resource
    private LawBatchService lawBatchService;

    @Resource
    private LawSftpPushService lawSftpPushService;

    @Resource
    private LawSmsService lawSmsService;

    @Resource
    private LawContractService lawContractService;

    @Resource
    private TagService tagService;

    /**
     * Batch info list common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 802)
    @PostMapping("/list")
    @ApiOperation(value = "批次列表分页查询", notes = "批次列表分页查询")
    public CommonResp<PageResp<LawBatchInfoResp>> batchInfoList(@Valid @RequestBody LawBatchInfoQueryReq req) {
        return CommonResp.ok(lawBatchService.queryLawBatchInfoPage(req));
    }

    /**
     * Batch manual recycle common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "批次回收操作", notes = "批次回收操作")
    @ResourceAuth(resourceId = 852)
    @PostMapping("/manual/recycle")
    public CommonResp<?> batchManualRecycle(@Valid @RequestBody LawBatchRecycleReq req) {
        String batchNo = req.getBatchNo();
        lawBatchService.tryBatchManualRecycle(batchNo);
        return CommonResp.ok();
    }

    /**
     * Batch entrust common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "批次委案操作", notes = "批次委案操作")
    @ResourceAuth(resourceId = 804)
    @PostMapping("/entrust")
    public CommonResp batchEntrust(@Valid @RequestBody LawBatchEntrustReq req) {
        SysUserBO sysUserBO = UserContext.get();
        lawBatchService.batchEntrust(req,sysUserBO);
        return CommonResp.ok();
    }

    /**
     * Law sftp push common resp.
     *
     * @param batchNo the batch no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1106)
    @GetMapping("/lawSftpPushByBatchNo")
    @ApiOperation(value = "sftp推送详情", notes = "sftp推送")
    public CommonResp lawSftpPushByBatchNo(@RequestParam("batchNo") String batchNo) {
        lawSftpPushService.lawSftpPushByBatchNo(batchNo);
        return CommonResp.ok();
    }

    /**
     * Gets sms send count by batch no and status.
     *
     * @param batchNo the batch no
     * @return the sms send count by batch no and status
     */
    @GetMapping("/smsResult")
    @ApiOperation(value = "批次短信发送结果查询", notes = "批次短信发送结果查询")
    public CommonResp<?> getSmsSendCountByBatchNoAndStatus(@RequestParam("batchNo") String batchNo){
        return CommonResp.ok(lawSmsService.getSmsSendCountByBatchNoAndStatus(batchNo, SmsStatus.SUCCESS, SmsType.SELL));
    }

    /**
     * Batch sms receipt common resp.
     *
     * @param batchNo the batch no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 807)
    @PostMapping("/smsReceipt")
    @ApiOperation(value = "生成短信回执", notes = "生成短信回执")
    public CommonResp batchSmsReceipt(@RequestParam("batchNo") String batchNo){
        lawContractService.generateSmsReceipt(batchNo);
        return CommonResp.ok();
    }

    /**
     * 初始化债转协议
     *
     * @param batchNo the batch no
     * @return the common resp
     */
    @ApiOperation(value = "初始化债转协议", notes = "初始化债转协议")
    @PostMapping("/debtContract/init")
    public CommonResp<?> initDebtContract(@RequestParam("batchNo") String batchNo) {
        lawContractService.initDebtContract(batchNo);
        return CommonResp.ok();
    }

    /**
     * 生成债转协议
     *
     * @param batchNo 批次号
     * @return CommonResp
     */
    @PostMapping("/debtContract")
    @ApiOperation(value = "生成债转协议", notes = "生成债转协议")
    public CommonResp<?> batchDebtReceipt(@RequestParam("batchNo") String batchNo) {
        lawContractService.generateDebtContract(batchNo);
        return CommonResp.ok();
    }

    /**
     * 批次打标
     *
     * @param req 请求
     * @return the common resp
     */
    @ApiOperation(value = "批次打标", notes = "批次打标")
    @PostMapping("/tag")
    public CommonResp<?> tagBatch(@RequestBody LawTagBatchReq req) {
        // 获取操作人
        SysUserBO sysUserBO = UserContext.get();
        // 默认系统
        String operator = sysUserBO == null ? Constants.SYSTEM : sysUserBO.getRealName();
        // 打标
        tagService.tagLawBatch(req.getBatchNo(), req.getTagType(), operator);
        return CommonResp.ok();
    }

}

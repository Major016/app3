package cn.caijiajia.themis.controller.asset;

import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.asset.AssetBatchService;
import cn.caijiajia.themis.application.service.asset.AssetContractService;
import cn.caijiajia.themis.application.service.asset.AssetSftpPushService;
import cn.caijiajia.themis.application.service.asset.AssetSmsService;
import cn.caijiajia.themis.dto.req.asset.*;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.asset.AssetBatchInfoResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Map;

/**
 * 资处
 *
 * @author shijianpegn
 */
@Slf4j
@RestController
@RequestMapping("/asset/batch")
@Api(value = "资产包管理相关接口")
public class AssetBatchController {
    @Resource
    private AssetBatchService assetBatchService;
    @Resource
    private AssetSmsService assetSmsService;
    @Resource
    private AssetSftpPushService assetSftpPushService;
    @Resource
    private AssetContractService assetContractService;

    /**
     * 资产包列表分页查询
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "资产包列表分页查询", notes = "资产包列表分页查询")
    @ResourceAuth(resourceId = 1051)
    @PostMapping("/list")
    public CommonResp<PageResp<AssetBatchInfoResp>> getBatchInfoList(@Valid @RequestBody AssetBatchInfoQueryReq req) {
        return CommonResp.ok(assetBatchService.getBatchInfoList(req));
    }

    /**
     * 资产包封包操作
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "资产包封包操作", notes = "资产包封包操作")
    @ResourceAuth(resourceId = 1053)
    @PostMapping("/packet")
    public CommonResp<?> batchPacket(@Valid @RequestBody AssetBatchPacketReq req) {
        assetBatchService.tryBatchPacket(req);
        return CommonResp.ok();
    }

    /**
     * 资产包出让操作
     *
     * @param req the req
     * @return CommonResp
     */
    @ApiOperation(value = "资产包出让操作", notes = "资产包出让操作")
    @ResourceAuth(resourceId = 1054)
    @PostMapping("/sold")
    public CommonResp<?> batchSold(@Valid @RequestBody AssetBatchSoldReq req) {
        assetBatchService.tryBatchSold(req);
        return CommonResp.ok();
    }

    /**
     * 材料推送-重新推送所有材料（案件、还款、证据材料）
     *
     * @param req req
     * @return CommonResp
     */
    @ApiOperation(value = "材料推送-重新推送所有材料（案件、还款、证据材料）", notes = "材料推送-重新推送所有材料（案件、还款、证据材料）")
    @ResourceAuth(resourceId = 1056)
    @PostMapping("/sftp/push")
    public CommonResp<?> batchSftpPush(@Valid @RequestBody AssetBatchNoReq req) {
        assetSftpPushService.batchSftpPush(req.getBatchNo());
        return CommonResp.ok();
    }

    /**
     * 材料推送-推送未推送过的证据材料（证据材料）
     *
     * @param req req
     * @return CommonResp
     */
    @ApiOperation(value = "材料推送-推送未推送过的证据材料（证据材料）", notes = "材料推送-推送未推送过的证据材料（证据材料）")
    @ResourceAuth(resourceId = 1056)
    @PostMapping("/sftp/push/evidence")
    public CommonResp<?> batchSftpPushEvidence(@Valid @RequestBody AssetBatchNoReq req) {
        assetSftpPushService.batchSftpPushSupplementEvidence(req.getBatchNo());
        return CommonResp.ok();
    }

    /**
     * 生成债转协议
     *
     * @param req req
     * @return CommonResp
     */
    @ApiOperation(value = "生成债转协议", notes = "生成债转协议")
    @ResourceAuth(resourceId = 1057)
    @PostMapping("/debt/contract/generate")
    public CommonResp<?> batchDebtContractGenerate(@Valid @RequestBody AssetBatchNoReq req) {
        assetContractService.batchDebtContractGenerate(req.getBatchNo());
        return CommonResp.ok();
    }

    /**
     * 生成短信回执-短信发送结果查询
     *
     * @param batchNo batchNo
     * @return CommonResp
     */
    @ApiOperation(value = "生成短信回执-短信发送结果查询", notes = "生成短信回执-短信发送结果查询")
    @ResourceAuth(resourceId = 1059)
    @GetMapping("/sms/contract/count")
    public CommonResp<Integer> getSmsContractCount(@RequestParam("batchNo") String batchNo) {
        return CommonResp.ok(assetSmsService.getSmsContractCount(batchNo));
    }

    /**
     * 生成短信回执
     *
     * @param req req
     * @return CommonResp
     */
    @ApiOperation(value = "生成短信回执", notes = "生成短信回执")
    @ResourceAuth(resourceId = 1059)
    @PostMapping("/sms/contract/generate")
    public CommonResp<?> batchSmsContractGenerate(@Valid @RequestBody AssetBatchNoReq req) {
        assetContractService.batchSmsContractGenerate(req.getBatchNo());
        return CommonResp.ok();
    }

    /**
     * 查询待封包批次列表
     *
     * @param transferSubject 转让主体
     * @return CommonResp 批次号与批次名称的映射
     */
    @ApiOperation(value = "查询待封包列表", notes = "查询待封包列表")
    @GetMapping("/select/list/wait")
    public CommonResp<Map<String, String>> selectListByWaitPacket(@RequestParam("transferSubject") String transferSubject) {
        return CommonResp.ok(assetBatchService.selectListByWaitPacket(transferSubject));
    }

    /**
     * 更新资产包APP还款支持开关
     *
     * @param req 更新请求
     * @return CommonResp
     */
    @ApiOperation(value = "APP还款开关操作", notes = "APP还款开关操作")
    @ResourceAuth(resourceId = 1184)
    @PostMapping("/support-app-repay/update")
    public CommonResp<?> updateSupportAppRepay(@Valid @RequestBody AssetBatchUpdateSupportAppRepayReq req) {
        assetBatchService.updateSupportAppRepay(req.getBatchNo(), req.getSupportAppRepay());
        return CommonResp.ok();
    }

}

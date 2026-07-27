package cn.caijiajia.themis.controller.asset;


import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.asset.AssetCaseInfoService;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.domain.enums.CaseListType;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.dto.req.asset.*;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.asset.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * @Author qiumingli3368
 * @Description 资处案件（订单）相关接口
 * @Date 2024/6/7
 */
@Slf4j
/**
 * 资处案件（订单）相关接口控制器
 */
@RestController
@RequestMapping("/asset")
@Api(value = "资处案件（订单）相关接口")
public class AssetCaseInfoController {

    @Resource
    private AssetCaseInfoService assetCaseInfoService;

    /**
     * 资处管理全部案件池分页查询
     * @param caseQueryReq  caseQueryReq
     * @return CommonResp<PageResp<AssetCaseInfoResp>>
     */
    @ResourceAuth(resourceId = 890)
    @PostMapping("/list/all")
    @ApiOperation(value = "资处管理全部案件池分页查询", notes = "资处管理全部案件池分页查询")
    public CommonResp<PageResp<AssetCaseInfoResp>> listAll(@Valid @RequestBody AssetCaseInfoQueryReq caseQueryReq) {
        return CommonResp.ok(assetCaseInfoService.queryCaseInfoPage(caseQueryReq, CaseListType.ALL));
    }

    /**
     * 资处管理待出让案件池分页查询
     * @param req  req
     * @return CommonResp<PageResp<AssetCaseInfoResp>>
     */
    @ResourceAuth(resourceId = 1060)
    @PostMapping("/list/wait")
    @ApiOperation(value = "资处管理待出让案件池分页查询", notes = "资处管理待出让案件池分页查询")
    public CommonResp<PageResp<AssetCaseInfoResp>> listWait(@Valid @RequestBody AssetCaseInfoQueryReq req) {
        return CommonResp.ok(assetCaseInfoService.queryCaseInfoPage(req, CaseListType.WAIT));
    }

    /**
     * 资处管理我的案件池分页查询
     * @param req  req
     * @return CommonResp<PageResp<AssetCaseInfoResp>>
     */
    @ResourceAuth(resourceId = 1064)
    @PostMapping("/list/my")
    @ApiOperation(value = "资处管理我的案件池分页查询", notes = "资处管理我的案件池分页查询")
    public CommonResp<PageResp<AssetCaseInfoResp>> listMy(@Valid @RequestBody AssetCaseInfoQueryReq req) {
        return CommonResp.ok(assetCaseInfoService.queryCaseInfoPage(req, CaseListType.MY));
    }

    /**
     * 资处管理我的案件池导出
     * @param response  response
     * @param req  req
     */
    @ResourceAuth(resourceId = 1066)
    @PostMapping("/list/my/export")
    @ApiOperation(value = "资处管理我的案件池导出", notes = "资处管理我的案件池导出")
    public void exportCsvMy(HttpServletResponse response, @Valid @RequestBody AssetCaseInfoQueryReq req) {
        assetCaseInfoService.exportCsv(response, req, CaseListType.MY, LogOperation.ASSET_CASE_EXPORT_MY);
    }

    /**
     * 资处管理全部案件池导出
     *
     * @param response HttpServletResponse
     * @param req      查询请求
     */
    @ResourceAuth(resourceId = 1072)
    @PostMapping("/list/all/export")
    @ApiOperation(value = "资处管理全部案件池导出", notes = "资处管理全部案件池导出")
    public void exportCsvAll(HttpServletResponse response, @Valid @RequestBody AssetCaseInfoQueryReq req) {
        assetCaseInfoService.exportCsv(response, req, CaseListType.ALL, LogOperation.ASSET_CASE_EXPORT_ALL);
    }

    /**
     * 案件打包统计
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "案件打包统计", notes = "案件打包统计")
//    @ResourceAuth(resourceId = -1)
    @PostMapping("/case/packet/count")
    public CommonResp<AssetCaseCountResp> casePacketCount(@Valid @RequestBody AssetCaseInfoQueryReq req) {
        return CommonResp.ok(assetCaseInfoService.casePacketCount(req));
    }

    /**
     * 案件打包操作
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "案件打包操作", notes = "案件打包操作")
    @ResourceAuth(resourceId = 1062)
    @PostMapping("/case/packet")
    public CommonResp<?> casePacket(@Valid @RequestBody AssetCasePacketReq req) {
        assetCaseInfoService.casePacket(req);
        return CommonResp.ok();
    }

    /**
     * 案件剔除统计
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "案件剔除统计", notes = "案件剔除统计")
//    @ResourceAuth(resourceId = -1)
    @PostMapping("/case/eliminate/count")
    public CommonResp<AssetCaseCountResp> caseEliminateCount(@Valid @RequestBody AssetCaseEliminateCountReq req) {
        return CommonResp.ok(assetCaseInfoService.caseEliminateCount(req));
    }

    /**
     * 案件剔除操作
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "案件剔除操作", notes = "案件剔除操作")
    @ResourceAuth(resourceId = 1070)
    @PostMapping("/case/eliminate")
    public CommonResp<?> caseEliminate(@Valid @RequestBody AssetCaseEliminateReq req) {
        assetCaseInfoService.caseEliminate(req);
        return CommonResp.ok();
    }

    /**
     * 待出让案件池案件剔除统计
     *
     * @param req 剔除统计请求
     * @return CommonResp 案件剔除统计结果
     */
    @ApiOperation(value = "待出让案件池案件剔除统计", notes = "案件剔除统计")
//    @ResourceAuth(resourceId = -1)
    @PostMapping("wait/case/eliminate/count")
    public CommonResp<AssetCaseCountResp> waitCaseEliminateCount(@Valid @RequestBody AssetCaseEliminateCountReq req) {
        req.setCaseStatus(AssetCaseStatus.INIT.getCode());
        return CommonResp.ok(assetCaseInfoService.caseEliminateCount(req));
    }

    /**
     * 案件剔除操作
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "待出让案件池案件剔除操作", notes = "案件剔除操作")
    @ResourceAuth(resourceId = 1063)
    @PostMapping("wait/case/eliminate")
    public CommonResp<?> waitCaseEliminate(@Valid @RequestBody AssetCaseEliminateReq req) {
        req.setCaseStatus(AssetCaseStatus.INIT.getCode());
        assetCaseInfoService.caseEliminate(req);
        return CommonResp.ok();
    }

    /**
     * 案件打标统计
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "案件打标统计", notes = "案件打标统计")
//    @ResourceAuth(resourceId = -1)
    @PostMapping("/case/tag/count")
    public CommonResp<AssetCaseCountResp> caseTagCount(@Valid @RequestBody AssetCaseInfoQueryReq req) {
        return CommonResp.ok(assetCaseInfoService.caseTagCount(req));
    }

    /**
     * 案件打标操作
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "案件打标操作", notes = "案件打标操作")
    @ResourceAuth(resourceId = 1069)
    @PostMapping("/case/tag")
    public CommonResp<?> caseTag(@Valid @RequestBody AssetCaseTagReq req) {
        assetCaseInfoService.caseTag(req);
        return CommonResp.ok();
    }

    /**
     * 资处管理全部案件池订单详情
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1097)
    @GetMapping("all/detail")
    @ApiOperation(value = "资处管理全部案件池订单详情", notes = "资处管理全部案件池订单详情")
    public CommonResp<AssetCaseDetailInfoResp> detailAll(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.detail(orderNo, CaseListType.ALL));
    }

    /**
     * 资处管理全部案件池订单基础信息
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1068)
    @GetMapping("all/base")
    @ApiOperation(value = "资处管理全部案件池订单基础信息-查看", notes = "资处管理全部案件池订单基础信息")
    public CommonResp<AssetCaseBaseInfoResp> baseAll(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.base(orderNo, CaseListType.ALL));
    }

    /**
     * 资处管理个人案件池订单详情
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1092)
    @GetMapping("my/detail")
    @ApiOperation(value = "资处管理个人案件池订单详情", notes = "资处管理个人案件池订单详情")
    public CommonResp<AssetCaseDetailInfoResp> detailMy(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.detail(orderNo, CaseListType.MY));
    }

    /**
     * 资处管理个人案件池订单基础信息
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1065)
    @GetMapping("my/base")
    @ApiOperation(value = "资处管理个人案件池订单基础信息-查看", notes = "资处管理个人案件池订单基础信息")
    public CommonResp<AssetCaseBaseInfoResp> baseMy(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.base(orderNo, CaseListType.MY));
    }

    /**
     * 资处管理待出让案件池订单详情
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1067)
    @GetMapping("wait/detail")
    @ApiOperation(value = "资处管理待出让案件池订单详情", notes = "资处管理待出让案件池订单详情")
    public CommonResp<AssetCaseDetailInfoResp> detailWait(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.detail(orderNo, CaseListType.WAIT));
    }

    /**
     * 资处管理待出让案件池订单基础信息
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1061)
    @GetMapping("wait/base")
    @ApiOperation(value = "资处管理待出让案件池订单基础信息-查看", notes = "资处管理待出让案件池订单基础信息")
    public CommonResp<AssetCaseBaseInfoResp> baseWait(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.base(orderNo, CaseListType.WAIT));
    }

    /**
     * 全部案件池-出让记录
     * @param orderNo the order no
     * @param pageNum the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1102)
    @GetMapping("/all/turnRecord/list")
    @ApiOperation(value = "全部案件池-出让记录", notes = "全部案件池-出让记录")
    public CommonResp<PageResp<AssetCaseTurnRecordResp>> queryTurnRecordAll(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(assetCaseInfoService.queryTurnRecordAll(orderNo, pageNum, pageSize));
    }

    /**
     * 全部案件池-分期详情
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1098)
    @GetMapping("/all/stage")
    @ApiOperation(value = "全部案件池-分期详情", notes = "全部案件池-分期详情")
    public CommonResp<List<AssetCaseStagePlanResp>> queryAssetCaseStagePlanRespAll(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.queryAssetCaseStagePlanResp(orderNo, CaseListType.ALL));
    }

    /**
     * 个人案件池-分期详情
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1093)
    @GetMapping("/my/stage")
    @ApiOperation(value = "个人案件池-分期详情", notes = "个人案件池-分期详情")
    public CommonResp<List<AssetCaseStagePlanResp>> queryAssetCaseStagePlanRespMy(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.queryAssetCaseStagePlanResp(orderNo, CaseListType.MY));
    }

    /**
     * 待出让案件池-分期详情
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1088)
    @GetMapping("/wait/stage")
    @ApiOperation(value = "待出让案件池-分期详情", notes = "待出让案件池-分期详情")
    public CommonResp<List<AssetCaseStagePlanResp>> queryAssetCaseStagePlanRespWait(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.queryAssetCaseStagePlanResp(orderNo, CaseListType.WAIT));
    }

    /**
     * 全部案件池-证据列表.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1099)
    @GetMapping("/all/evidence")
    @ApiOperation(value = "全部案件池-证据列表", notes = "全部案件池-证据列表")
    public CommonResp<List<AssetEvidenceInfoResp>> queryAssetEvidenceInfoAll(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.queryAssetEvidenceInfo(orderNo, CaseListType.ALL));
    }

    /**
     * 个人案件池-证据列表.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1094)
    @GetMapping("/my/evidence")
    @ApiOperation(value = "个人案件池-证据列表", notes = "个人案件池-证据列表")
    public CommonResp<List<AssetEvidenceInfoResp>> queryAssetEvidenceInfoMy(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.queryAssetEvidenceInfo(orderNo, CaseListType.MY));
    }

    /**
     * 待出让案件池-证据列表
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 1089)
    @GetMapping("/wait/evidence")
    @ApiOperation(value = "待出让案件池-证据列表", notes = "待出让案件池-证据列表")
    public CommonResp<List<AssetEvidenceInfoResp>> queryAssetEvidenceInfoWait(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(assetCaseInfoService.queryAssetEvidenceInfo(orderNo, CaseListType.WAIT));
    }

    /**
     * 全部案件池-证据列表-下载.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 1101)
    @PostMapping("/all/evidence/download")
    @ApiOperation(value = "全部案件池-证据列表-下载", notes = "全部案件池-证据列表-下载")
    public void downloadAssetEvidenceAll(HttpServletResponse response, @RequestParam("id") Long id) {
        assetCaseInfoService.downloadAssetEvidence(response, id, CaseListType.ALL, LogOperation.CASE_ASSET_EVIDENCE_DOWNLOAD_ALL);
    }

    /**
     * 个人案件池-证据列表-下载.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 1096)
    @PostMapping("/my/evidence/download")
    @ApiOperation(value = "个人案件池-证据列表-下载", notes = "个人案件池-证据列表-下载")
    public void downloadAssetEvidenceMy(HttpServletResponse response, @RequestParam("id") Long id) {
        assetCaseInfoService.downloadAssetEvidence(response, id, CaseListType.MY, LogOperation.CASE_ASSET_EVIDENCE_DOWNLOAD_MY);
    }

    /**
     * 待出让案件池-证据列表-下载.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 1091)
    @PostMapping("/wait/evidence/download")
    @ApiOperation(value = "待出让案件池-证据列表-下载", notes = "待出让案件池-证据列表-下载")
    public void downloadAssetEvidenceWait(HttpServletResponse response, @RequestParam("id") Long id) {
        assetCaseInfoService.downloadAssetEvidence(response, id, CaseListType.WAIT, LogOperation.CASE_ASSET_EVIDENCE_DOWNLOAD_WAIT);
    }

    /**
     * 全部案件池-证据列表-查看.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 1100)
    @GetMapping("/all/evidence/view")
    @ApiOperation(value = "全部案件池-证据列表-查看", notes = "全部案件池-证据列表-查看")
    public void viewAssetEvidenceAll(HttpServletResponse response, @RequestParam("id") Long id) {
        assetCaseInfoService.downloadAssetEvidence(response, id, CaseListType.ALL, LogOperation.CASE_ASSET_EVIDENCE_VIEW_ALL);
    }

    /**
     * 个人案件池-证据列表-查看.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 1095)
    @GetMapping("/my/evidence/view")
    @ApiOperation(value = "个人案件池-证据列表-查看", notes = "个人案件池-证据列表-查看")
    public void viewAssetEvidenceMy(HttpServletResponse response, @RequestParam("id") Long id) {
        assetCaseInfoService.downloadAssetEvidence(response, id, CaseListType.MY, LogOperation.CASE_ASSET_EVIDENCE_VIEW_MY);
    }

    /**
     * 待出让案件池-证据列表-查看.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 1090)
    @GetMapping("/wait/evidence/view")
    @ApiOperation(value = "待出让案件池-证据列表-查看", notes = "待出让案件池-证据列表-查看")
    public void viewAssetEvidenceWait(HttpServletResponse response, @RequestParam("id") Long id) {
        assetCaseInfoService.downloadAssetEvidence(response, id, CaseListType.WAIT, LogOperation.CASE_ASSET_EVIDENCE_VIEW_WAIT);
    }
}

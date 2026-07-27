package cn.caijiajia.themis.controller.law;

import cn.caijiajia.collectionchannel.dto.vo.Repay.RepayVO;
import cn.caijiajia.repayengine.common.req.QueryDeductBillReq;
import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.AsyncService;
import cn.caijiajia.themis.application.service.law.LawCaseInfoService;
import cn.caijiajia.themis.application.service.law.LawCaseProgressService;
import cn.caijiajia.themis.application.service.law.LawSftpPushService;
import cn.caijiajia.themis.domain.enums.CaseListType;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.dto.req.AsyncDataReq;
import cn.caijiajia.themis.dto.req.law.*;
import cn.caijiajia.themis.dto.resp.AsyncDataResp;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfoExample;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * The type Law case info controller.
 *
 * @Author dengyuanshuai
 * @Description 案件 （订单）相关接口
 * @Date 2023 /9/14
 */
@Slf4j
@RestController
@RequestMapping("/case")
@Api(value = "案件（订单）相关接口")
public class LawCaseInfoController {
    @Resource
    private LawCaseInfoService lawCaseInfoService;
    @Resource
    private LawSftpPushService lawSftpPushService;
    @Resource
    private LawCaseProgressService lawCaseProgressService;
    @Resource
    private AsyncService asyncService;

    /**
     * List all common resp.
     *
     * @param caseQueryReq the case query req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 828)
    @PostMapping("/list/all")
    @ApiOperation(value = "全部案件池分页查询", notes = "全部案件池分页查询")
    public CommonResp<PageResp<LawAllCaseInfoResp>> listAll(@Valid @RequestBody LawCaseInfoQueryReq caseQueryReq) {
        return CommonResp.ok(lawCaseInfoService.queryAllCaseInfoPage(caseQueryReq));
    }

    /**
     * List my common resp.
     *
     * @param caseQueryReq the case query req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 813)
    @PostMapping("/list/my")
    @ApiOperation(value = "我的案件池分页查询", notes = "我的案件池分页查询")
    public CommonResp<PageResp<LawCaseInfoResp>> listMy(@Valid @RequestBody LawCaseInfoQueryReq caseQueryReq) {
        return CommonResp.ok(lawCaseInfoService.queryMyCaseInfoPage(caseQueryReq));
    }

    /**
     * List wait common resp.
     *
     * @param caseQueryReq the case query req
     * @return the common resp
     */
    @ApiOperation(value = "待分配案件池分页查询", notes = "待分配案件池分页查询")
    @ResourceAuth(resourceId = 853)
    @PostMapping("/list/wait")
    public CommonResp<PageResp<LawWaitCaseInfoResp>> listWait(@Valid @RequestBody LawCaseInfoQueryReq caseQueryReq) {
        return CommonResp.ok(lawCaseInfoService.queryWaitCaseInfoPage(caseQueryReq));
    }

    /**
     * Export csv all.
     *
     * @param response the response
     * @param req      the req
     */
    @ResourceAuth(resourceId = 830)
    @PostMapping("/all/export")
    @ApiOperation(value = "全部案件池-案件导出", notes = "全部案件池-案件导出")
    public void exportCsvAll(HttpServletResponse response, @RequestBody LawCaseInfoQueryReq req) {
        lawCaseInfoService.exportCsv(response, req, CaseListType.ALL, LogOperation.CASE_EXPORT_ALL);
    }

    /**
     * Export csv my.
     *
     * @param response the response
     * @param req      the req
     */
    @ResourceAuth(resourceId = 815)
    @PostMapping("/my/export")
    @ApiOperation(value = "我的案件池-案件导出", notes = "我的案件池-案件导出")
    public void exportCsvMy(HttpServletResponse response, @RequestBody LawCaseInfoQueryReq req) {
        lawCaseInfoService.exportCsv(response, req, CaseListType.MY, LogOperation.CASE_EXPORT_MY);
    }

    /**
     * 我的案件池-材料打包下载
     *
     * @param req req
     * @return CommonResp
     */
    @ApiOperation(value = "我的案件池-材料打包下载", notes = "我的案件池-材料打包下载")
    @ResourceAuth(resourceId = 1174)
    @PostMapping("/my/sftp/push")
    public CommonResp<?> batchOssPushMy(@Valid @RequestBody LawCaseInfoQueryReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.MY);
        lawSftpPushService.batchOssPush(req, lawCaseInfoExample);
        return CommonResp.ok();
    }

    /**
     * 我的案件池-手动分配统计
     *
     * @param req req
     * @return CommonResp
     */
    @ApiOperation(value = "我的案件池-手动分配统计", notes = "我的案件池-手动分配统计")
    @ResourceAuth(resourceId = 1176)
    @PostMapping("/my/allot/count")
    public CommonResp<LawCaseAllotCountResp> allotCaseCountMy(@Valid @RequestBody LawCaseInfoQueryReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.MY);
        return CommonResp.ok(lawCaseInfoService.allotCaseCount(req, lawCaseInfoExample));
    }

    /**
     * 我的案件池-手动分配
     *
     * @param req req
     * @return CommonResp
     */
    @ApiOperation(value = "我的案件池-手动分配", notes = "我的案件池-手动分配")
    @ResourceAuth(resourceId = 1176)
    @PostMapping("/my/allot")
    public CommonResp<AsyncDataResp> allotCaseMy(@Valid @RequestBody LawCaseAllotReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.MY);
        return lawCaseInfoService.allotCase(req, lawCaseInfoExample);
    }

    /**
     * 我的案件池-手动分配结果
     *
     * @param req req
     * @return CommonResp
     */
    @ApiOperation(value = "我的案件池-手动分配结果", notes = "我的案件池-手动分配结果")
    @ResourceAuth(resourceId = 1176)
    @PostMapping("/my/allot/result")
    public CommonResp<LawCaseAllotResp> allotCaseResultMy(@Valid @RequestBody AsyncDataReq req) {
        return asyncService.getAsyncCallResult(req.getRequestSerial());
    }

    /**
     * Case manual recycle count common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "全部案件池-案件回收统计", notes = "全部案件池-案件回收统计")
    @ResourceAuth(resourceId = 861)
    @PostMapping("/all/manual/recycle/count")
    public CommonResp<LawCaseCountResp> caseManualRecycleCount(@Valid @RequestBody LawCaseRecycleCountReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.ALL);
        return CommonResp.ok(lawCaseInfoService.caseManualRecycleCount(lawCaseInfoExample));
    }

    /**
     * Case manual recycle common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "全部案件池-案件回收操作", notes = "全部案件池-案件回收操作")
    @ResourceAuth(resourceId = 861)
    @PostMapping("/all/manual/recycle")
    public CommonResp<?> caseManualRecycle(@Valid @RequestBody LawCaseRecycleReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.ALL);
        lawCaseInfoService.caseManualRecycle(req, lawCaseInfoExample);
        return CommonResp.ok();
    }

    /**
     * 全部案件池-案件打标
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 888)
    @ApiOperation(value = "全部案件池-案件打标", notes = "全部案件池-案件打标")
    @PostMapping("/tag")
    public CommonResp<?> tagCase(@Valid @RequestBody LawCaseTagReq req) {
        lawCaseInfoService.tagCase(req);
        return CommonResp.ok();
    }

    /**
     * 全部案件池-案件批量打标统计
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "全部案件池-案件批量打标统计", notes = "全部案件池-案件批量打标统计")
    @ResourceAuth(resourceId = 888)
    @PostMapping("/all/manual/tag/count")
    public CommonResp<LawCaseTagCountResp> caseManualTagCount(@Valid @RequestBody LawCaseBatchTagCountReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.ALL);
        return CommonResp.ok(lawCaseInfoService.caseManualTagCount(lawCaseInfoExample));
    }

    /**
     * 全部案件池-案件批量打标
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "全部案件池-案件批量打标", notes = "全部案件池-案件批量打标")
    @ResourceAuth(resourceId = 888)
    @PostMapping("/all/manual/tag")
    public CommonResp<?> caseManualTag(@Valid @RequestBody LawCaseBatchTagReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.ALL);
        lawCaseInfoService.caseManualTag(req, lawCaseInfoExample);
        return CommonResp.ok();
    }

    /**
     * 全部案件池-案件批量发短信统计
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "全部案件池-案件批量发短信统计", notes = "全部案件池-案件批量发短信统计")
    @ResourceAuth(resourceId = 851)
    @PostMapping("/all/manual/sms/count")
    public CommonResp<LawCaseSmsCountResp> caseManualSmsCount(@Valid @RequestBody LawCaseBatchSmsCountReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.ALL);
        return CommonResp.ok(lawCaseInfoService.caseManualSmsCount(lawCaseInfoExample));
    }

    /**
     * 全部案件池-案件批量发短信
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "全部案件池-案件批量发短信", notes = "全部案件池-案件批量发短信")
    @ResourceAuth(resourceId = 851)
    @PostMapping("/all/manual/sms")
    public CommonResp<?> caseManualSms(@Valid @RequestBody LawCaseBatchSmsReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.ALL);
        lawCaseInfoService.caseManualSms(lawCaseInfoExample);
        return CommonResp.ok();
    }

    /**
     * Case leave count common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "我的案件池-留案统计", notes = "我的案件池-留案统计")
    @ResourceAuth(resourceId = 857)
    @PostMapping("/my/leave/count")
    public CommonResp<LawLeaveCountResp> caseLeaveCount(@Valid @RequestBody LawCaseLeaveCountReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.MY);
        return CommonResp.ok(lawCaseInfoService.caseLeaveCount(lawCaseInfoExample));
    }

    /**
     * Case leave common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "我的案件池-留案", notes = "我的案件池-留案")
    @ResourceAuth(resourceId = 857)
    @PostMapping("/my/leave")
    public CommonResp<?> caseLeave(@Valid @RequestBody LawCaseLeaveReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCasePoolQuery(req, CaseListType.MY);
        lawCaseInfoService.caseLeave(req, lawCaseInfoExample);
        return CommonResp.ok();
    }

    /**
     * Case manual distribute count common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "待分配案件池-手动委案统计", notes = "待分配案件池-手动委案统计")
    @ResourceAuth(resourceId = 854)
    @PostMapping("/wait/manual/distribute/count")
    public CommonResp<LawManualDistributeCountResp> caseManualDistributeCount(@Valid @RequestBody LawCaseDistributeCountReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCaseWaitPoolQuery(req);
        return CommonResp.ok(lawCaseInfoService.caseManualDistributeCheckAndCount(lawCaseInfoExample));
    }

    /**
     * Case manual distribute common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "待分配案件池-手动委案", notes = "待分配案件池-手动委案")
    @ResourceAuth(resourceId = 854)
    @PostMapping("/wait/manual/distribute")
    public CommonResp<?> caseManualDistribute(@Valid @RequestBody LawCaseDistributeReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCaseWaitPoolQuery(req);
        return lawCaseInfoService.caseManualDistribute(req, lawCaseInfoExample);
    }

    /**
     * Case manual eliminate count common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "待分配案件池-案件剔除统计", notes = "待分配案件池-案件剔除统计")
    @ResourceAuth(resourceId = 855)
    @PostMapping("/wait/manual/eliminate/count")
    public CommonResp<LawCaseCountResp> caseManualEliminateCount(@Valid @RequestBody LawCaseEliminateReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCaseWaitPoolQuery(req);
        return CommonResp.ok(lawCaseInfoService.caseManualEliminateCheckAndCount(lawCaseInfoExample));
    }

    /**
     * Case manual eliminate common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "待分配案件池-案件剔除", notes = "待分配案件池-案件剔除")
    @ResourceAuth(resourceId = 855)
    @PostMapping("/wait/manual/eliminate")
    public CommonResp<?> caseManualEliminate(@Valid @RequestBody LawCaseEliminateReq req) {
        LawCaseInfoExample lawCaseInfoExample = lawCaseInfoService.buildAndCheckCaseWaitPoolQuery(req);
        lawCaseInfoService.caseManualEliminate(req, lawCaseInfoExample);
        return CommonResp.ok();
    }

    /**
     * Query law case detail info all common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 831)
    @GetMapping("/all/detail")
    @ApiOperation(value = "全部案件池-订单详情", notes = "全部案件池-订单详情")
    public CommonResp<LawCaseDetailInfoResp> queryLawCaseDetailInfoAll(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(lawCaseInfoService.queryLawCaseDetailInfo(orderNo, CaseListType.ALL));
    }

    /**
     * Query law case detail info my common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 816)
    @GetMapping("/my/detail")
    @ApiOperation(value = "我的案件池-订单详情", notes = "我的案件池-订单详情")
    public CommonResp<LawCaseDetailInfoResp> queryLawCaseDetailInfoMy(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(lawCaseInfoService.queryLawCaseDetailInfo(orderNo, CaseListType.MY));
    }

    /**
     * Query law case detail info wait common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 874)
    @GetMapping("/wait/detail")
    @ApiOperation(value = "待分配案件池-订单详情", notes = "待分配案件池-订单详情")
    public CommonResp<LawCaseDetailInfoResp> queryLawCaseDetailInfoWait(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(lawCaseInfoService.queryLawCaseDetailInfo(orderNo, CaseListType.WAIT));
    }

    /**
     * Query law case stage plan resp all common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 832)
    @GetMapping("/all/stage")
    @ApiOperation(value = "全部案件池-分期详情", notes = "全部案件池-分期详情")
    public CommonResp<List<LawCaseStagePlanResp>> queryLawCaseStagePlanRespAll(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(lawCaseInfoService.queryLawCaseStagePlanResp(orderNo, CaseListType.ALL));
    }

    /**
     * Query law case stage plan resp my common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 817)
    @GetMapping("/my/stage")
    @ApiOperation(value = "我的案件池-分期详情", notes = "我的案件池-分期详情")
    public CommonResp<List<LawCaseStagePlanResp>> queryLawCaseStagePlanRespMy(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(lawCaseInfoService.queryLawCaseStagePlanResp(orderNo, CaseListType.MY));
    }

    /**
     * Query law case stage plan resp wait common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 875)
    @GetMapping("/wait/stage")
    @ApiOperation(value = "待分配案件池-分期详情", notes = "待分配案件池-分期详情")
    public CommonResp<List<LawCaseStagePlanResp>> queryLawCaseStagePlanRespWait(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(lawCaseInfoService.queryLawCaseStagePlanResp(orderNo, CaseListType.WAIT));
    }

    /**
     * Query law evidence info all common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 834)
    @GetMapping("/all/evidence")
    @ApiOperation(value = "全部案件池-证据列表", notes = "全部案件池-证据列表")
    public CommonResp<List<LawEvidenceInfoResp>> queryLawEvidenceInfoAll(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(lawCaseInfoService.queryLawEvidenceInfo(orderNo, CaseListType.ALL));
    }

    /**
     * Query law evidence info my common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 819)
    @GetMapping("/my/evidence")
    @ApiOperation(value = "我的案件池-证据列表", notes = "我的案件池-证据列表")
    public CommonResp<List<LawEvidenceInfoResp>> queryLawEvidenceInfoMy(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(lawCaseInfoService.queryLawEvidenceInfo(orderNo, CaseListType.MY));
    }

    /**
     * Query law evidence info wait common resp.
     *
     * @param orderNo the order no
     * @return the common resp
     */
    @ResourceAuth(resourceId = 877)
    @GetMapping("/wait/evidence")
    @ApiOperation(value = "待分配案件池-证据列表", notes = "待分配案件池-证据列表")
    public CommonResp<List<LawEvidenceInfoResp>> queryLawEvidenceInfoWait(@RequestParam("orderNo") String orderNo) {
        return CommonResp.ok(lawCaseInfoService.queryLawEvidenceInfo(orderNo, CaseListType.WAIT));
    }

    /**
     * Download law evidence all.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 836)
    @PostMapping("/all/evidence/download")
    @ApiOperation(value = "全部案件池-证据列表-下载", notes = "全部案件池-证据列表-下载")
    public void downloadLawEvidenceAll(HttpServletResponse response, @RequestParam("id") Long id) {
        lawCaseInfoService.downloadLawEvidence(response, id, CaseListType.ALL, LogOperation.CASE_LAW_EVIDENCE_DOWNLOAD_ALL);
    }

    /**
     * Download law evidence my.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 821)
    @PostMapping("/my/evidence/download")
    @ApiOperation(value = "我的案件池-证据列表-下载", notes = "我的案件池-证据列表-下载")
    public void downloadLawEvidenceMy(HttpServletResponse response, @RequestParam("id") Long id) {
        lawCaseInfoService.downloadLawEvidence(response, id, CaseListType.MY, LogOperation.CASE_LAW_EVIDENCE_DOWNLOAD_MY);
    }

    /**
     * Download law evidence wait.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 879)
    @PostMapping("/wait/evidence/download")
    @ApiOperation(value = "待分配案件池-证据列表-下载", notes = "待分配案件池-证据列表-下载")
    public void downloadLawEvidenceWait(HttpServletResponse response, @RequestParam("id") Long id) {
        lawCaseInfoService.downloadLawEvidence(response, id, CaseListType.WAIT, LogOperation.CASE_LAW_EVIDENCE_DOWNLOAD_WAIT);
    }

    /**
     * View law evidence all.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 835)
    @GetMapping("/all/evidence/view")
    @ApiOperation(value = "全部案件池-证据列表-查看", notes = "全部案件池-证据列表-查看")
    public void viewLawEvidenceAll(HttpServletResponse response, @RequestParam("id") Long id) {
        lawCaseInfoService.downloadLawEvidence(response, id, CaseListType.ALL, LogOperation.CASE_LAW_EVIDENCE_VIEW_ALL);
    }

    /**
     * View law evidence my.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 820)
    @GetMapping("/my/evidence/view")
    @ApiOperation(value = "我的案件池-证据列表-查看", notes = "我的案件池-证据列表-查看")
    public void viewLawEvidenceMy(HttpServletResponse response, @RequestParam("id") Long id) {
        lawCaseInfoService.downloadLawEvidence(response, id, CaseListType.MY, LogOperation.CASE_LAW_EVIDENCE_VIEW_MY);
    }

    /**
     * View law evidence wait.
     *
     * @param response the response
     * @param id       the id
     */
    @ResourceAuth(resourceId = 878)
    @GetMapping("/wait/evidence/view")
    @ApiOperation(value = "待分配案件池-证据列表-查看", notes = "待分配案件池-证据列表-查看")
    public void viewLawEvidenceWait(HttpServletResponse response, @RequestParam("id") Long id) {
        lawCaseInfoService.downloadLawEvidence(response, id, CaseListType.WAIT, LogOperation.CASE_LAW_EVIDENCE_VIEW_WAIT);
    }

    /**
     * Query repay apply all common resp.
     *
     * @param orderNo  the order no
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @ResourceAuth(resourceId = 833)
    @GetMapping("/all/repay")
    @ApiOperation(value = "全部案件池-还款记录-查看", notes = "全部案件池-还款记录-查看")
    public CommonResp<PageResp<RepayVO>> queryRepayApplyAll(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(lawCaseInfoService.queryRepayApply(orderNo, pageNum, pageSize, CaseListType.ALL));
    }

    /**
     * Query repay apply my common resp.
     *
     * @param orderNo  the order no
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @ResourceAuth(resourceId = 818)
    @GetMapping("/my/repay")
    @ApiOperation(value = "我的案件池-还款记录-查看", notes = "我的案件池-还款记录-查看")
    public CommonResp<PageResp<RepayVO>> queryRepayApplyMy(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(lawCaseInfoService.queryRepayApply(orderNo, pageNum, pageSize, CaseListType.MY));
    }

    /**
     * Query repay apply wait common resp.
     *
     * @param orderNo  the order no
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @ResourceAuth(resourceId = 876)
    @GetMapping("/wait/repay")
    @ApiOperation(value = "待分配案件池-还款记录-查看", notes = "待分配案件池-还款记录-查看")
    public CommonResp<PageResp<RepayVO>> queryRepayApplyWait(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(lawCaseInfoService.queryRepayApply(orderNo, pageNum, pageSize, CaseListType.WAIT));
    }

    /**
     * Query deduct bill common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @PostMapping("/repay/deduct/list")
    @ApiOperation(value = "扣款记录查看", notes = "扣款记录查看")
    public CommonResp<PageResp<DeductBillInfoResponse>> queryDeductBill(@Valid @RequestBody QueryDeductBillReq req) {
        return CommonResp.ok(lawCaseInfoService.queryDeductBill(req));
    }

    /**
     * Query turn record all common resp.
     *
     * @param orderNo  the order no
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @ResourceAuth(resourceId = 842)
    @GetMapping("/all/turnRecord/list")
    @ApiOperation(value = "全部案件池-委案流水查看", notes = "全部案件池-委案流水查看")
    public CommonResp<PageResp<LawCaseTurnRecordResp>> queryTurnRecordAll(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(lawCaseInfoService.queryCaseTurnRecordPage(orderNo, pageNum, pageSize, CaseListType.ALL));
    }

    /**
     * Query turn record my common resp.
     *
     * @param orderNo  the order no
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @ResourceAuth(resourceId = 827)
    @GetMapping("/my/turnRecord/list")
    @ApiOperation(value = "我的案件池-委案流水查看", notes = "我的案件池-委案流水查看")
    public CommonResp<PageResp<LawCaseTurnRecordResp>> queryTurnRecordMy(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(lawCaseInfoService.queryCaseTurnRecordPage(orderNo, pageNum, pageSize, CaseListType.MY));
    }

    /**
     * Query turn record wait common resp.
     *
     * @param orderNo  the order no
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @ResourceAuth(resourceId = 884)
    @GetMapping("/wait/turnRecord/list")
    @ApiOperation(value = "待分配案件池-委案流水查看", notes = "待分配案件池-委案流水查看")
    public CommonResp<PageResp<LawCaseTurnRecordResp>> queryTurnRecordWait(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(lawCaseInfoService.queryCaseTurnRecordPage(orderNo, pageNum, pageSize, CaseListType.WAIT));
    }

    /**
     * Gets next case progress.
     *
     * @param orderNo           the order no
     * @param excludeProgressId the exclude progress id
     * @return the next case progress
     */
    @GetMapping("/progress/next")
    @ApiOperation(value = "获取下个可新增的案件进展列表", notes = "获取下个可新增的案件进展列表")
    public CommonResp<List<String>> getNextCaseProgress(@RequestParam("orderNo") String orderNo, @RequestParam(value = "excludeProgressId", required = false) Long excludeProgressId) {
        log.debug("orderNo={} excludeProgressId={}", orderNo, excludeProgressId);
        return CommonResp.ok(lawCaseProgressService.getNextCaseProgress(orderNo, excludeProgressId));
    }

    /**
     * Query law case progress list page all common resp.
     *
     * @param orderNo  the order no
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @GetMapping("/all/progress/list")
    @ApiOperation(value = "全部案件池-进展列表", notes = "全部案件池-进展列表")
    public CommonResp<PageResp<LawCaseProgressListResp>> queryLawCaseProgressListPageAll(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(lawCaseProgressService.queryLawCaseProgressListPage(orderNo, pageNum, pageSize, CaseListType.ALL));
    }

    /**
     * Query law case progress list page my common resp.
     *
     * @param orderNo  the order no
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @GetMapping("/my/progress/list")
    @ApiOperation(value = "我的案件池-进展列表", notes = "我的案件池-进展列表")
    public CommonResp<PageResp<LawCaseProgressListResp>> queryLawCaseProgressListPageMy(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(lawCaseProgressService.queryLawCaseProgressListPage(orderNo, pageNum, pageSize, CaseListType.MY));
    }

    /**
     * Query law case progress list page wait common resp.
     *
     * @param orderNo  the order no
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the common resp
     */
    @GetMapping("/wait/progress/list")
    @ApiOperation(value = "待分配案件池-进展列表", notes = "待分配案件池-进展列表")
    public CommonResp<PageResp<LawCaseProgressListResp>> queryLawCaseProgressListPageWait(@RequestParam("orderNo") String orderNo, @RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize) {
        return CommonResp.ok(lawCaseProgressService.queryLawCaseProgressListPage(orderNo, pageNum, pageSize, CaseListType.WAIT));
    }

    /**
     * Add law case progress all common resp.
     *
     * @param lawCaseProgressAddReq the law case progress add req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 838)
    @PostMapping("/all/progress/add")
    @ApiOperation(value = "全部案件池-新增案件进展", notes = "全部案件池-新增案件进展")
    public CommonResp<?> addLawCaseProgressAll(@Valid @RequestBody LawCaseProgressAddReq lawCaseProgressAddReq) {
        log.debug("lawCaseProgressAddReq={}", lawCaseProgressAddReq);
        lawCaseProgressService.addLawCaseProgress(lawCaseProgressAddReq, CaseListType.ALL);
        return CommonResp.ok();
    }

    /**
     * Add law case progress my common resp.
     *
     * @param lawCaseProgressAddReq the law case progress add req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 823)
    @PostMapping("/my/progress/add")
    @ApiOperation(value = "我的案件池-新增案件进展", notes = "我的案件池-新增案件进展")
    public CommonResp<?> addLawCaseProgressMy(@Valid @RequestBody LawCaseProgressAddReq lawCaseProgressAddReq) {
        log.debug("lawCaseProgressAddReq={}", lawCaseProgressAddReq);
        lawCaseProgressService.addLawCaseProgress(lawCaseProgressAddReq, CaseListType.MY);
        return CommonResp.ok();
    }

    /**
     * Edit law case progress detail all common resp.
     *
     * @param lawCaseProgressEditReq the law case progress edit req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 840)
    @PostMapping("/all/progress/edit")
    @ApiOperation(value = "全部案件池-编辑案件进展", notes = "全部案件池-编辑案件进展")
    public CommonResp<?> editLawCaseProgressDetailAll(@Valid @RequestBody LawCaseProgressEditReq lawCaseProgressEditReq) {
        log.debug("lawCaseProgressEditReq={}", lawCaseProgressEditReq);
        lawCaseProgressService.editLawCaseProgressDetail(lawCaseProgressEditReq, CaseListType.ALL);
        return CommonResp.ok();
    }

    /**
     * Edit law case progress detail my common resp.
     *
     * @param lawCaseProgressEditReq the law case progress edit req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 825)
    @PostMapping("/my/progress/edit")
    @ApiOperation(value = "我的案件池-编辑案件进展", notes = "我的案件池-编辑案件进展")
    public CommonResp<?> editLawCaseProgressDetailMy(@Valid @RequestBody LawCaseProgressEditReq lawCaseProgressEditReq) {
        log.debug("lawCaseProgressEditReq={}", lawCaseProgressEditReq);
        lawCaseProgressService.editLawCaseProgressDetail(lawCaseProgressEditReq, CaseListType.MY);
        return CommonResp.ok();
    }

    /**
     * Query law case progress detail all common resp.
     *
     * @param id the id
     * @return the common resp
     */
    @ResourceAuth(resourceId = 839)
    @GetMapping("/all/progress/detail")
    @ApiOperation(value = "全部案件池-案件进展详情", notes = "全部案件池-案件进展详情")
    public CommonResp<LawCaseProgressDetailResp> queryLawCaseProgressDetailAll(@RequestParam("id") Long id) {
        return CommonResp.ok(lawCaseProgressService.queryLawCaseProgressDetail(id, CaseListType.ALL));
    }

    /**
     * Query law case progress detail my common resp.
     *
     * @param id the id
     * @return the common resp
     */
    @ResourceAuth(resourceId = 824)
    @GetMapping("/my/progress/detail")
    @ApiOperation(value = "我的案件池-案件进展详情", notes = "我的案件池-案件进展详情")
    public CommonResp<LawCaseProgressDetailResp> queryLawCaseProgressDetailMy(@RequestParam("id") Long id) {
        return CommonResp.ok(lawCaseProgressService.queryLawCaseProgressDetail(id, CaseListType.MY));
    }

    /**
     * Query law case progress detail wait common resp.
     *
     * @param id the id
     * @return the common resp
     */
    @ResourceAuth(resourceId = 881)
    @GetMapping("/wait/progress/detail")
    @ApiOperation(value = "待分配案件池-案件进展详情", notes = "待分配案件池-案件进展详情")
    public CommonResp<LawCaseProgressDetailResp> queryLawCaseProgressDetailWait(@RequestParam("id") Long id) {
        return CommonResp.ok(lawCaseProgressService.queryLawCaseProgressDetail(id, CaseListType.WAIT));
    }

    /**
     * Download file by file id en all response entity.
     *
     * @param fileIdEn the file id en
     * @return the response entity
     * @throws IOException the io exception
     */
    @ResourceAuth(resourceId = 841)
    @GetMapping("/all/progress/attach/view")
    @ApiOperation(value = "全部案件池-案件进展附件查看", notes = "全部案件池-案件进展附件查看")
    public ResponseEntity<byte[]> downloadFileByFileIdEnAll(@RequestParam("fileIdEn") String fileIdEn) throws IOException {
        return lawCaseProgressService.downloadOrViewAttach(fileIdEn, LogOperation.LAW_PROGRESS_ATTACH_VIEW_ALL);
    }

    /**
     * Download file by file id en my response entity.
     *
     * @param fileIdEn the file id en
     * @return the response entity
     * @throws IOException the io exception
     */
    @ResourceAuth(resourceId = 826)
    @GetMapping("/my/progress/attach/view")
    @ApiOperation(value = "我的案件池-案件进展附件查看", notes = "我的案件池-案件进展附件查看")
    public ResponseEntity<byte[]> downloadFileByFileIdEnMy(@RequestParam("fileIdEn") String fileIdEn) throws IOException {
        return lawCaseProgressService.downloadOrViewAttach(fileIdEn, LogOperation.LAW_PROGRESS_ATTACH_VIEW_MY);
    }

    /**
     * Download file by file id en wait response entity.
     *
     * @param fileIdEn the file id en
     * @return the response entity
     * @throws IOException the io exception
     */
    @ResourceAuth(resourceId = 883)
    @GetMapping("/wait/progress/attach/view")
    @ApiOperation(value = "待分配案件池-案件进展附件查看", notes = "待分配案件池-案件进展附件查看")
    public ResponseEntity<byte[]> downloadFileByFileIdEnWait(@RequestParam("fileIdEn") String fileIdEn) throws IOException {
        return lawCaseProgressService.downloadOrViewAttach(fileIdEn, LogOperation.LAW_PROGRESS_ATTACH_VIEW_WAIT);
    }

    /**
     * Gets repayment record list.
     *
     * @param req the req
     * @return the repayment record list
     */
    @ApiOperation(value = "还款Tab-还款流水", notes = "还款Tab-还款流水")
    @PostMapping("/repayment/record/list")
    public CommonResp<PageResp<LawRepaymentRecordResp>> getRepaymentRecordList(@Valid @RequestBody LawCasePageReq req) {
        return CommonResp.ok(lawCaseInfoService.getRepaymentRecordList(req));
    }

    /**
     * Gets consult repayment list.
     *
     * @param req the req
     * @return the consult repayment list
     */
    @ApiOperation(value = "还款Tab-协商还款", notes = "还款Tab-协商还款")
    @PostMapping("/consult/repayment/list")
    public CommonResp<ConsultRepaymentResp> getConsultRepaymentList(@Valid @RequestBody LawCaseReq req) {
        return CommonResp.ok(lawCaseInfoService.getConsultRepaymentList(req));
    }

}

package cn.caijiajia.themis.controller.mediate;


import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.mediate.MediateCaseInfoService;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.dto.req.mediate.*;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.mediate.MedCaseCloseDetailResp;
import cn.caijiajia.themis.dto.resp.mediate.MedLeaveCountResp;
import cn.caijiajia.themis.dto.resp.mediate.MedSumDataResp;
import cn.caijiajia.themis.dto.resp.mediate.MediateCaseInfoPageResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;

/**
 * The type Mediate case info controller.
 *
 * @Author qiumingli3368
 * @Description 调解案件 （订单）相关接口
 * @Date 2024 /7/30
 */
@Slf4j
@RestController
@RequestMapping("/med/case")
@Api(value = "调解案件（订单）相关接口")
public class MedCaseInfoController {

    @Resource
    private MediateCaseInfoService mediateCaseInfoService;

    /**
     * List all common resp.
     *
     * @param caseQueryReq the case query req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 898)
    @PostMapping("/list")
    @ApiOperation(value = "调解管理全部案件池分页查询", notes = "调解管理全部案件池分页查询")
    public CommonResp<PageResp<MediateCaseInfoPageResp>> listAll(@Valid @RequestBody MediateCaseInfoQueryReq caseQueryReq) {
        return CommonResp.ok(mediateCaseInfoService.queryCaseInfoPage(caseQueryReq));
    }

    /**
     * Export csv.
     *
     * @param response the response
     * @param req      the req
     */
    @ResourceAuth(resourceId = 901)
    @PostMapping("/export")
    @ApiOperation(value = "调解案件下载", notes = "调解案件下载")
    public void exportCsv(HttpServletResponse response, @Valid @RequestBody MediateCaseInfoQueryReq req) {
        mediateCaseInfoService.exportCsv(response, req, LogOperation.MED_EXPORT);
    }

    /**
     * Gets file.
     *
     * @param medSerial the med serial
     * @param medCenterCode 调解中心
     * @return the file
     * @throws IOException the io exception
     */
    @ResourceAuth(resourceId = 902)
    @GetMapping("/file/get")
    @ApiOperation(value = "获取立案通知书", notes = "获取立案通知书")
    public ResponseEntity<?> getFile(@RequestParam("medSerial") String medSerial, @RequestParam("medCenterCode") String medCenterCode) throws IOException {
        return mediateCaseInfoService.getFile(medSerial, LogOperation.MED_EXPORT_GET_CONTRACT, medCenterCode);
    }

    /**
     * Close common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 900)
    @PostMapping("/close")
    @ApiOperation(value = "调解案件结案", notes = "调解案件结案")
    public CommonResp<?> close(@Valid @RequestBody MedCloseReq req) {
        mediateCaseInfoService.close(req);
        return CommonResp.ok();
    }

    /**
     * Gets case close detail.
     *
     * @param medSerial the med serial
     * @return the case close detail
     */
    @ResourceAuth(resourceId = 1038)
    @GetMapping("/close/detail")
    @ApiOperation(value = "调解案件结案详情", notes = "调解案件结案详情")
    public CommonResp<MedCaseCloseDetailResp> getCaseCloseDetail(@RequestParam("medSerial") String medSerial) {
        return CommonResp.ok(mediateCaseInfoService.getCaseCloseDetail(medSerial));
    }

    /**
     * Manual distribute common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ResourceAuth(resourceId = 899)
    @PostMapping("/manualDistribute")
    @ApiOperation(value = "调解案件手工分案", notes = "调解案件手工分案")
    public CommonResp<?> manualDistribute(@Valid @RequestBody MedDistributeReq req) {
        mediateCaseInfoService.manualDistribute(req);
        return CommonResp.ok();
    }

    /**
     * Check case and get sum common resp.
     *
     * @param req  the req
     * @param type the type
     * @return the common resp
     */
    @PostMapping("/checkCaseAndGetSum")
    @ApiOperation(value = "获取查询条件下获取统计信息", notes = "获取查询条件下获取统计信息")
    public CommonResp<MedSumDataResp> checkCaseAndGetSum(@Valid @RequestBody MediateCaseInfoQueryReq req, @RequestParam("type") Integer type) {
        return CommonResp.ok(mediateCaseInfoService.checkCaseAndGetSum(req, type));
    }

    /**
     * 调解案件池-留案统计
     *
     * @param req req
     * @return CommonResp<MedLeaveCountResp>
     */
    @ApiOperation(value = "调解案件池-留案统计", notes = "调解案件池-留案统计")
    @ResourceAuth(resourceId = 1155)
    @PostMapping("/leave/count")
    public CommonResp<MedLeaveCountResp> caseLeaveCount(@Valid @RequestBody MedCaseLeaveCountReq req) {
        return CommonResp.ok(mediateCaseInfoService.caseLeaveCount(req));
    }

    /**
     * 调解案件池-留案
     *
     * @param req req
     * @return CommonResp<MedLeaveResp>
     */
    @ApiOperation(value = "调解案件池-留案", notes = "调解案件池-留案")
    @ResourceAuth(resourceId = 1155)
    @PostMapping("/leave")
    public CommonResp<?> caseLeave(@Valid @RequestBody MedCaseLeaveReq req) {
        mediateCaseInfoService.tryCaseLeaveSubmit(req);
        return CommonResp.ok();
    }

}
package cn.caijiajia.themis.controller.law;

import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.law.LawBatchService;
import cn.caijiajia.themis.application.service.law.LawSupplementEvidenceService;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.dto.req.law.LawSupplementEvidenceDownLoadListReq;
import cn.caijiajia.themis.dto.req.law.LawSupplementEvidenceListReq;
import cn.caijiajia.themis.dto.req.law.LawSupplementEvidenceUploadReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.LawBatchInfoResp;
import cn.caijiajia.themis.dto.resp.law.LawSupplementEvidenceDownLoadListResp;
import cn.caijiajia.themis.dto.resp.law.LawSupplementEvidenceListResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * LawSupplementEvidenceController
 *
 * @author shijianpeng
 */
@Api(value = "法诉补充证据相关接口")
@Slf4j
@RestController
@RequestMapping("/law/supplement/evidence")
public class LawSupplementEvidenceController {
    @Resource
    private LawSupplementEvidenceService lawSupplementEvidenceService;
    @Resource
    private LawBatchService lawBatchService;

    /**
     * Gets batch list.
     *
     * @param batchNo the batch no
     * @return the batch list
     */
    @ApiOperation(value = "获取当前用户下的批次", notes = "获取当前用户下的批次")
    @ResourceAuth(resourceId = 809)
    @GetMapping("/batch/list")
    public CommonResp<List<LawBatchInfoResp>> getBatchList(@RequestParam String batchNo) {
        return CommonResp.ok(lawBatchService.getBatchList(batchNo));
    }

    /**
     * Upload supplement evidence common resp.
     *
     * @param req the req
     * @return the common resp
     */
    @ApiOperation(value = "上传补充证据", notes = "上传补充证据")
    @ResourceAuth(resourceId = 809)
    @PostMapping("/add")
    public CommonResp<?> uploadSupplementEvidence(@Valid @RequestBody LawSupplementEvidenceUploadReq req) {
        lawSupplementEvidenceService.uploadSupplementEvidence(req);
        return CommonResp.ok();
    }

    /**
     * Gets supplement evidence list.
     *
     * @param req the req
     * @return the supplement evidence list
     */
    @ApiOperation(value = "补充证据列表", notes = "补充证据列表")
    @ResourceAuth(resourceId = 808)
    @GetMapping("/list")
    public CommonResp<PageResp<LawSupplementEvidenceListResp>> getSupplementEvidenceList(@Valid LawSupplementEvidenceListReq req) {
        return CommonResp.ok(lawSupplementEvidenceService.getSupplementEvidenceList(req));
    }

    /**
     * Gets supplement evidence download list.
     *
     * @param req the req
     * @return the supplement evidence download list
     */
    @ApiOperation(value = "补充证据下载列表", notes = "补充证据下载列表")
    @ResourceAuth(resourceId = 811)
    @GetMapping("/download/list")
    public CommonResp<PageResp<LawSupplementEvidenceDownLoadListResp>> getSupplementEvidenceDownloadList(@Valid LawSupplementEvidenceDownLoadListReq req) {
        return CommonResp.ok(lawSupplementEvidenceService.getSupplementEvidenceDownloadList(req));
    }

    /**
     * Download supplement evidence list file response entity.
     *
     * @param idEn the id en
     * @return the response entity
     * @throws IOException the io exception
     */
    @ApiOperation(value = "补充证据列表:通过补充证据信息IdEn，下载文件", notes = "补充证据列表:通过补充证据信息IdEn，下载文件")
    @ResourceAuth(resourceId = 810)
    @GetMapping("/list/file")
    public ResponseEntity<byte[]> downloadSupplementEvidenceListFile(@RequestParam String idEn) throws IOException {
        return lawSupplementEvidenceService.downloadSupplementEvidenceFile(idEn, LogOperation.LAW_SUPPLEMENT_EVIDENCE_LIST_FILE_DOWNLOAD);
    }

    /**
     * Download supplement evidence download list file response entity.
     *
     * @param idEn the id en
     * @return the response entity
     * @throws IOException the io exception
     */
    @ApiOperation(value = "补充证据下载列表:通过补充证据信息IdEn，下载文件", notes = "补充证据下载列表:通过补充证据信息IdEn，下载文件")
    @ResourceAuth(resourceId = 812)
    @GetMapping("/download/list/file")
    public ResponseEntity<byte[]> downloadSupplementEvidenceDownloadListFile(@RequestParam String idEn) throws IOException {
        return lawSupplementEvidenceService.downloadSupplementEvidenceFile(idEn, LogOperation.LAW_SUPPLEMENT_EVIDENCE_DOWNLOAD_LIST_FILE_DOWNLOAD);
    }

}

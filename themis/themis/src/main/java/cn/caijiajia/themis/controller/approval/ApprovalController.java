package cn.caijiajia.themis.controller.approval;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalSensitiveDetailResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.approval.ApprovalService;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.dto.req.approval.ApprovalMyRecordReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.approval.ApprovalMyRecordResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Base64;

/**
 * 审批管理
 *
 * @author shijianpeng
 */
@Api(value = "审批管理相关接口")
@Slf4j
@RestController
@RequestMapping("/approval")
public class ApprovalController {
    @Resource
    private ApprovalService approvalService;

    /**
     * 我的申请
     *
     * @param req the req
     * @return CommonResp<PageResp < ApprovalMyRecordResp>>
     */
    @ApiOperation(value = "我的申请", notes = "我的申请")
    @ResourceAuth(resourceId = 872)
    @GetMapping("/my/list")
    public CommonResp<PageResp<ApprovalMyRecordResp>> getMyApprovalRecord(@Valid ApprovalMyRecordReq req) {
        return CommonResp.ok(approvalService.getMyApprovalRecord(req));
    }

    /**
     * 审批详情
     *
     * @param applyNo the apply no
     * @return CommonResp<ApprovalDetailResp>
     */
    @ApiOperation(value = "审批详情", notes = "审批详情")
    @ResourceAuth(resourceId = 873)
    @GetMapping("/detail")
    public CommonResp<ApprovalDetailResp> getApprovalAuth(@RequestParam("applyNo") String applyNo) {
        return CommonResp.ok(approvalService.getAndCheckApprovalAuth(applyNo));
    }

    /**
     * 获取审批敏感数据
     *
     * @param applyNo 审批号
     * @return CommonResp<ApprovalSensitiveDetailResp>
     */
    @ApiOperation(value = "获取审批敏感数据", notes = "获取审批敏感数据")
    @ResourceAuth(resourceId = 873)
    @GetMapping("/sensitive/data/get")
    public CommonResp<ApprovalSensitiveDetailResp> getApprovalSensitiveData(@RequestParam("applyNo") String applyNo) {
        return CommonResp.ok(approvalService.getApprovalSensitiveData(applyNo));
    }

    /**
     * 获取审批文件
     *
     * @param applyNo  审批号
     * @param fileIdEn 文件IdEn
     * @return ResponseEntity<byte [ ]>
     */
    @ApiOperation(value = "获取审批文件", notes = "获取审批文件")
    @ResourceAuth(resourceId = 873)
    @GetMapping("/file/get")
    public ResponseEntity<byte[]> getApprovalFile(@RequestParam("applyNo") String applyNo,
                                                  @RequestParam("fileIdEn") String fileIdEn) throws UnsupportedEncodingException {
        // 获取文件
        FileInfo file = approvalService.getApprovalFile(applyNo, fileIdEn);
        if (file == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        // 解析
        String fileName = file.getFileName();
        String fileBase64 = file.getFileBase64();
        byte[] fileBytes = Base64.getDecoder().decode(fileBase64);
        // 下载文件
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + URLEncoder.encode(FilenameUtils.getName(fileName), "utf-8"));
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentLength(fileBytes.length);
        return ResponseEntity.ok()
                .headers(headers)
                .body(fileBytes);
    }
}

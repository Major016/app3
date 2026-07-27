package cn.caijiajia.themis.controller.file;

import cn.caijiajia.themis.aop.ResourceAuth;
import cn.caijiajia.themis.application.service.file.SftpPushRecordService;
import cn.caijiajia.themis.dto.req.file.SftpPushRecordFileReq;
import cn.caijiajia.themis.dto.req.file.SftpPushRecordListReq;
import cn.caijiajia.themis.dto.req.file.SftpPushRecordPasswordReq;
import cn.caijiajia.themis.dto.resp.CommonResp;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.file.SftpPushRecordFileResp;
import cn.caijiajia.themis.dto.resp.file.SftpPushRecordListResp;
import cn.caijiajia.themis.dto.resp.file.SftpPushRecordPasswordResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 材料推送相关接口
 *
 * @author shijianpeng
 */
@Slf4j
@RestController
@RequestMapping("/sftp/push")
@Api(value = "材料推送相关接口")
public class SftpPushController {
    @Resource
    private SftpPushRecordService sftpPushRecordService;

    /**
     * 批次材料列表
     *
     * @param req req
     * @return CommonResp<PageResp < SftpPushRecordListResp>>
     */
    @ApiOperation(value = "批次材料列表", notes = "批次材料列表")
    @ResourceAuth(resourceId = 1104)
    @PostMapping("/batch/list")
    public CommonResp<PageResp<SftpPushRecordListResp>> batchList(@Valid @RequestBody SftpPushRecordListReq req) {
        return CommonResp.ok(sftpPushRecordService.batchList(req));
    }

    /**
     * 批次材料密码获取
     *
     * @param req req
     * @return CommonResp<SftpPushRecordPasswordResp>
     */
    @ApiOperation(value = "批次材料密码获取", notes = "批次材料密码获取")
    @ResourceAuth(resourceId = 1105)
    @PostMapping("/batch/password/get")
    public CommonResp<SftpPushRecordPasswordResp> getBatchPassword(@Valid @RequestBody SftpPushRecordPasswordReq req) {
        return CommonResp.ok(sftpPushRecordService.getBatchPassword(req));
    }

    /**
     * 批次材料文件获取
     *
     * @param req req
     * @return CommonResp<SftpPushRecordFileResp>
     */
    @ApiOperation(value = "批次材料文件获取", notes = "批次材料文件获取")
    @ResourceAuth(resourceId = 1175)
    @PostMapping("/batch/file/get")
    public CommonResp<SftpPushRecordFileResp> getBatchFile(@Valid @RequestBody SftpPushRecordFileReq req) {
        return CommonResp.ok(sftpPushRecordService.getBatchFile(req));
    }

}

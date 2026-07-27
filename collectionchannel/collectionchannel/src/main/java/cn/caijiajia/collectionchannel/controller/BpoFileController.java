package cn.caijiajia.collectionchannel.controller;

import cn.caijiajia.collectionchannel.aop.TenantCode;
import cn.caijiajia.collectionchannel.application.service.bpoFile.BpoFile;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileCheckReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileListReq;
import cn.caijiajia.collectionchannel.dto.req.file.BpoFileUploadReq;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileCheckResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileListResp;
import cn.caijiajia.collectionchannel.dto.resp.file.BpoFileUploadResp;
import cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * Bpo数据文件
 *
 * @author shijianpeng
 */
@Api(value = "Bpo数据文件")
@RestController
public class BpoFileController {

    @Resource
    private BpoFile bpoFile;

    /**
     * 文件校验接口
     *
     * @param req req
     * @return BpoFileCheckResp resp
     */
    @ApiOperation("文件校验接口")
    @TenantCode
    @PostMapping("/bpo/file/check")
    public BpoFileCheckResp checkBpoFile(@Valid @RequestBody BpoFileCheckReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return BpoFileCheckResp.notSupport(new BpoFileCheckResp());
        }
        return bpoFile.checkBpoFile(req);
    }

    /**
     * 文件上传及跑批确认接口
     *
     * @param req req
     * @return BpoFileUploadResp resp
     */
    @ApiOperation("文件上传及跑批确认接口")
    @TenantCode
    @PostMapping("/bpo/file/upload")
    public BpoFileUploadResp uploadBpoFile(@Valid @RequestBody BpoFileUploadReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return BpoFileUploadResp.notSupport(new BpoFileUploadResp());
        }
        return bpoFile.uploadBpoFile(req);
    }

    /**
     * 文件列表查询接口
     *
     * @param req req
     * @return BpoFileListResp resp
     */
    @ApiOperation("文件列表查询接口")
    @TenantCode
    @PostMapping("/bpo/file")
    public BpoFileListResp getBpoFileList(@Valid @RequestBody BpoFileListReq req) {
        TenantConfig tenantConfig = TenantContextHolder.get();
        if (tenantConfig == null) {
            return BpoFileListResp.notSupport(new BpoFileListResp());
        }
        return bpoFile.getBpoFileList(req);
    }

}

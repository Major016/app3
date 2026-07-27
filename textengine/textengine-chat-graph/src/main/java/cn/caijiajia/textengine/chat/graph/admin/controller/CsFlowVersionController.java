package cn.caijiajia.textengine.chat.graph.admin.controller;

import cn.caijiajia.textengine.chat.graph.admin.service.FlowVersionCommandService;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowVersionQueryService;
import cn.caijiajia.textengine.common.req.api.csflow.*;
import cn.caijiajia.textengine.common.resp.PageResp;
import cn.caijiajia.textengine.common.resp.ResultResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionGetResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionListResp;
import cn.caijiajia.textengine.common.resp.api.csflow.VersionSamplingGetResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 流程版本管理
 *
 * @author shijianpeng
 * @since 2026-04-28
 */
@Slf4j
@RestController
@RequestMapping("/flow/version")
@Api(tags = "流程版本管理")
public class CsFlowVersionController {

    @Autowired
    private FlowVersionQueryService flowVersionQueryService;

    @Autowired
    private FlowVersionCommandService flowVersionCommandService;

    /* 分页查询指定流程的版本列表
     *
     * @param req 版本列表查询条件
     * @return 版本分页列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "列出版本")
    public ResultResp<PageResp<VersionListResp>> listVersions(@RequestBody @Valid VersionListReq req) {
        PageResp<VersionListResp> result = flowVersionQueryService.listVersions(req);
        return ResultResp.success(result);
    }

    /**
     * 获取版本详情，包含YAML、画布、拓扑图、节点内容、采样配置等完整信息
     *
     * @param req 获取版本详情请求
     * @return 版本详情
     */
    @GetMapping("/get")
    @ApiOperation(value = "获取版本详情")
    public ResultResp<VersionGetResp> getVersion(@Valid VersionGetReq req) {
        VersionGetResp result = flowVersionQueryService.getVersion(req);
        return ResultResp.success(result);
    }

    /**
     * 新建版本
     *
     * @param req 新建版本请求
     * @return 无
     */
    @PostMapping("/create")
    @ApiOperation(value = "新建版本")
    public ResultResp<Void> createVersion(@RequestBody @Valid VersionCreateReq req) {
        flowVersionCommandService.createVersion(req);
        return ResultResp.success(null);
    }

    /**
     * 删除版本
     *
     * @param req 删除版本请求
     * @return 无
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除版本")
    public ResultResp<Void> deleteVersion(@RequestBody @Valid VersionDeleteReq req) {
        flowVersionCommandService.deleteVersion(req);
        return ResultResp.success(null);
    }

    /**
     * 更新版本，支持更新备注、YAML、画布、节点内容等
     *
     * @param req 更新版本请求
     * @return 无
     */
    @PostMapping("/update")
    @ApiOperation(value = "更新版本")
    public ResultResp<Void> updateVersion(@RequestBody @Valid VersionUpdateReq req) {
        return flowVersionCommandService.updateVersion(req);
    }

    /**
     * 开始空跑
     *
     * @param req 开始空跑请求
     * @return 无
     */
    @PostMapping("/dry-run/start")
    @ApiOperation(value = "开始空跑")
    public ResultResp<Void> startDryRun(@RequestBody @Valid VersionDryRunStartReq req) {
        flowVersionCommandService.startDryRun(req);
        return ResultResp.success(null);
    }

    /**
     * 结束空跑
     *
     * @param req 结束空跑请求
     * @return 无
     */
    @PostMapping("/dry-run/end")
    @ApiOperation(value = "结束空跑")
    public ResultResp<Void> endDryRun(@RequestBody @Valid VersionDryRunEndReq req) {
        flowVersionCommandService.endDryRun(req);
        return ResultResp.success(null);
    }

    /**
     * 开始灰度
     *
     * @param req 开始灰度请求
     * @return 无
     */
    @PostMapping("/gray/start")
    @ApiOperation(value = "开始灰度")
    public ResultResp<Void> startGray(@RequestBody @Valid VersionGrayStartReq req) {
        flowVersionCommandService.startGray(req);
        return ResultResp.success(null);
    }

    /**
     * 调整灰度采样参数
     *
     * @param req 灰度采样调整请求
     * @return 无
     */
    @PostMapping("/gray/sampling")
    @ApiOperation(value = "调整灰度采样")
    public ResultResp<Void> adjustGraySampling(@RequestBody @Valid VersionGraySamplingReq req) {
        flowVersionCommandService.adjustGraySampling(req);
        return ResultResp.success(null);
    }

    /**
     * 发布版本
     *
     * @param req 发布版本请求
     * @return 无
     */
    @PostMapping("/publish")
    @ApiOperation(value = "发布版本")
    public ResultResp<Void> publishVersion(@RequestBody @Valid VersionPublishReq req) {
        flowVersionCommandService.publishVersion(req);
        return ResultResp.success(null);
    }

    /**
     * 回滚版本，将DRY_RUN_DONE或GRAY状态回退至DRAFT
     *
     * @param req 回滚版本请求
     * @return 无
     */
    @PostMapping("/rollback")
    @ApiOperation(value = "回滚版本")
    public ResultResp<Void> rollbackVersion(@RequestBody @Valid VersionRollbackReq req) {
        flowVersionCommandService.rollbackVersion(req);
        return ResultResp.success(null);
    }

    /**
     * 查询采样配置
     *
     * @param req 查询采样配置请求
     * @return 采样配置详情
     */
    @GetMapping("/sampling/get")
    @ApiOperation(value = "查询采样配置")
    public ResultResp<VersionSamplingGetResp> getSamplingConfig(@Valid VersionSamplingGetReq req) {
        VersionSamplingGetResp result = flowVersionQueryService.getSamplingConfig(req);
        return ResultResp.success(result);
    }
}

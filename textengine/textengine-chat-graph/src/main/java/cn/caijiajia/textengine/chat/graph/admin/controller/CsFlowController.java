package cn.caijiajia.textengine.chat.graph.admin.controller;

import cn.caijiajia.textengine.chat.graph.admin.service.FlowCommandService;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowConstantService;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowQueryService;
import cn.caijiajia.textengine.common.req.api.csflow.*;
import cn.caijiajia.textengine.common.resp.DataDict;
import cn.caijiajia.textengine.common.resp.PageResp;
import cn.caijiajia.textengine.common.resp.ResultResp;
import cn.caijiajia.textengine.common.resp.api.csflow.FlowDetailResp;
import cn.caijiajia.textengine.common.resp.api.csflow.FlowListResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 流程管理 Controller。
 * <p>
 * 提供流程的查询、新建、删除、启停以及公共枚举查询接口。
 *
 * @author wuyongle
 * @date 2026-05-08
 */
@Slf4j
@RestController
@RequestMapping("/flow")
@Api(tags = "流程管理")
public class CsFlowController {

    @Autowired
    private FlowQueryService flowQueryService;

    @Autowired
    private FlowCommandService flowCommandService;

    @Autowired
    private FlowConstantService flowConstantService;

    /**
     * 分页查询流程列表。
     *
     * @param req 流程列表查询条件
     * @return 流程分页列表
     */
    @PostMapping("/list")
    @ApiOperation(value = "查询流程列表")
    public ResultResp<PageResp<FlowListResp>> listFlows(@RequestBody(required = false) FlowListReq req) {
        PageResp<FlowListResp> result = flowQueryService.listFlows(req);
        return ResultResp.success(result);
    }

    /**
     * 新建流程。
     *
     * @param req 新建流程请求
     * @return 无
     */
    @PostMapping("/create")
    @ApiOperation(value = "新建流程")
    public ResultResp<Void> createFlow(@RequestBody @Valid FlowCreateReq req) {
        flowCommandService.createFlow(req);
        return ResultResp.success(null);
    }

    /**
     * 删除流程。
     *
     * @param req 删除流程请求
     * @return 无
     */
    @PostMapping("/delete")
    @ApiOperation(value = "删除流程")
    public ResultResp<Void> deleteFlow(@RequestBody @Valid FlowDeleteReq req) {
        flowCommandService.deleteFlow(req);
        return ResultResp.success(null);
    }

    /**
     * 启用流程。
     *
     * @param req 启用流程请求
     * @return 无
     */
    @PostMapping("/enable")
    @ApiOperation(value = "启用流程")
    public ResultResp<Void> enableFlow(@RequestBody @Valid FlowEnableReq req) {
        flowCommandService.enableFlow(req);
        return ResultResp.success(null);
    }

    /**
     * 停用流程。
     *
     * @param req 停用流程请求
     * @return 无
     */
    @PostMapping("/disable")
    @ApiOperation(value = "停用流程")
    public ResultResp<Void> disableFlow(@RequestBody @Valid FlowDisableReq req) {
        flowCommandService.disableFlow(req);
        return ResultResp.success(null);
    }

    /**
     * 修改流程基本信息。
     *
     * @param req 修改请求
     * @return 无
     */
    @PostMapping("/update")
    @ApiOperation(value = "修改流程基本信息")
    public ResultResp<Void> updateFlow(@RequestBody @Valid FlowUpdateReq req) {
        flowCommandService.updateFlowBasicInfo(req);
        return ResultResp.success(null);
    }

    /**
     * 查询流程详情。
     *
     * @param req 查询请求
     * @return 流程详情
     */
    @PostMapping("/get")
    @ApiOperation(value = "查询流程详情")
    public ResultResp<FlowDetailResp> getFlow(@RequestBody @Valid FlowGetReq req) {
        FlowDetailResp result = flowQueryService.getFlowDetail(req);
        return ResultResp.success(result);
    }

    // ======================== 公共常量 ========================

    /**
     * 获取流程级别列表。
     *
     * @return 流程级别列表
     */
    @GetMapping("/constant/flow-levels")
    @ApiOperation(value = "获取流程级别列表")
    public ResultResp<List<DataDict>> getFlowLevels() {
        return ResultResp.success(flowConstantService.getFlowLevels());
    }

    /**
     * 获取业务域列表。
     * <p>
     * 从配置中心获取业务域配置列表。
     *
     * @return 业务域列表
     */
    @GetMapping("/constant/biz-domains")
    @ApiOperation(value = "获取业务域列表")
    public ResultResp<List<DataDict>> getBizDomains() {
        return ResultResp.success(flowConstantService.getBizDomains());
    }

    /**
     * 获取结束原因列表。
     *
     * @return 结束原因列表
     */
    @GetMapping("/constant/end-reasons")
    @ApiOperation(value = "获取结束原因列表")
    public ResultResp<List<DataDict>> getEndReasons() {
        return ResultResp.success(flowConstantService.getEndReasons());
    }

    /**
     * 获取节点类型列表。
     *
     * @return 节点类型列表
     */
    @GetMapping("/constant/node-types")
    @ApiOperation(value = "获取节点类型列表")
    public ResultResp<List<DataDict>> getNodeTypes() {
        return ResultResp.success(flowConstantService.getNodeTypes());
    }

}

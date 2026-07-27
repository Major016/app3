package cn.caijiajia.textengine.chat.graph.admin.controller;

import cn.caijiajia.textengine.chat.graph.admin.service.FlowScenarioCommandService;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowScenarioQueryService;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioDetailReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioListReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioSaveReq;
import cn.caijiajia.textengine.common.resp.ResultResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioDetailResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioGetResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioListResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 测试场景管理 Controller。
 * <p>
 * 提供测试场景的查询、保存功能。每个场景一行记录，所有版本共享同一套场景配置。
 * <p>
 * RESTful 资源嵌套设计：场景是流程的子资源。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Slf4j
@RestController
@Api(tags = "测试场景管理")
public class CsFlowScenarioController {

    @Autowired
    private FlowScenarioCommandService flowScenarioCommandService;

    @Autowired
    private FlowScenarioQueryService flowScenarioQueryService;

    /**
     * 获取测试场景 YAML 内容。
     * <p>
     * 查询流程下所有场景，组装为完整 YAML 文本返回。
     *
     * @param flowCode 流程编码（路径参数）
     * @return 场景 YAML 内容
     */
    @GetMapping("/flows/{flowCode}/scenario")
    @ApiOperation(value = "获取测试场景")
    public ResultResp<ScenarioGetResp> getScenario(
            @PathVariable @NotBlank(message = "流程编码不能为空") String flowCode) {
        ScenarioGetReq req = ScenarioGetReq.builder().flowCode(flowCode).build();
        ScenarioGetResp resp = flowScenarioQueryService.getScenario(req);
        return ResultResp.success(resp);
    }

    /**
     * 保存测试场景 YAML 内容。
     * <p>
     * 解析 YAML 为场景列表，逐个校验后存储到数据库。
     *
     * @param flowCode 流程编码（路径参数）
     * @param req      请求参数，包含场景 YAML 内容
     * @return 无
     */
    @PostMapping("/flows/{flowCode}/scenario")
    @ApiOperation(value = "保存测试场景")
    public ResultResp<Void> saveScenario(
            @PathVariable @NotBlank(message = "流程编码不能为空") String flowCode,
            @RequestBody @Valid ScenarioSaveReq req) {
        flowScenarioCommandService.saveScenario(flowCode, req.getScenarioContent());
        return ResultResp.success(null);
    }

    /**
     * 获取场景名称列表。
     * <p>
     * 用于运行测试面板的场景下拉列表。
     *
     * @param flowCode 流程编码（路径参数）
     * @return 场景名称列表
     */
    @GetMapping("/flows/{flowCode}/scenario/names")
    @ApiOperation(value = "列出测试场景")
    public ResultResp<List<ScenarioListResp>> listScenarioNames(
            @PathVariable @NotBlank(message = "流程编码不能为空") String flowCode) {
        ScenarioListReq req = ScenarioListReq.builder().flowCode(flowCode).build();
        List<ScenarioListResp> list = flowScenarioQueryService.listScenarioNames(req);
        return ResultResp.success(list);
    }

    /**
     * 获取单个场景详情。
     * <p>
     * 根据流程编码和场景编码查询单个场景，返回该场景的完整 YAML 内容。
     *
     * @param flowCode     流程编码（路径参数）
     * @param scenarioCode 场景编码（路径参数）
     * @return 场景详情
     */
    @GetMapping("/flows/{flowCode}/scenario/{scenarioCode}")
    @ApiOperation(value = "获取场景详情")
    public ResultResp<ScenarioDetailResp> getScenarioDetail(
            @PathVariable @NotBlank(message = "流程编码不能为空") String flowCode,
            @PathVariable @NotBlank(message = "场景编码不能为空") String scenarioCode) {
        ScenarioDetailReq req = ScenarioDetailReq.builder()
                .flowCode(flowCode)
                .scenarioCode(scenarioCode)
                .build();
        ScenarioDetailResp resp = flowScenarioQueryService.getScenarioDetail(req);
        return ResultResp.success(resp);
    }
}

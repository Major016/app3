package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.common.req.api.csflow.ScenarioDetailReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioListReq;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioDetailResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioGetResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioListResp;

import java.util.List;

/**
 * 测试场景管理服务接口。
 * <p>
 * 提供测试场景的查询、保存功能。每个场景一行记录，scenario_yaml 字段存储完整 YAML 内容。
 * 所有版本共享同一套场景配置。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
public interface FlowScenarioService {

    /**
     * 获取测试场景 YAML 内容。
     * <p>
     * 查询流程下所有场景，按 sort_order 排序后组装为完整 YAML 文本返回。
     * 编辑权限判断：流程未停用 且 存在草稿版本。
     *
     * @param req 请求参数，包含流程编码
     * @return 场景 YAML 内容及编辑权限
     */
    ScenarioGetResp getScenario(ScenarioGetReq req);

    /**
     * 保存测试场景 YAML 内容。
     * <p>
     * 解析 YAML 为场景列表，逐个校验后存储到 flow_scenario 表。
     * 保存前校验：
     * <ul>
     *   <li>YAML 格式正确（可解析为 List）</li>
     *   <li>每个场景 name 非空</li>
     *   <li>场景名称同一流程内唯一</li>
     *   <li>default=true 最多一个</li>
     *   <li>流程未停用</li>
     * </ul>
     *
     * @param flowCode       流程编码
     * @param scenarioContent 场景 YAML 内容
     */
    void saveScenario(String flowCode, String scenarioContent);

    /**
     * 获取场景名称列表。
     * <p>
     * 查询流程下所有场景，提取场景编码、名称和默认标记，
     * 用于运行测试面板的场景下拉列表。
     *
     * @param req 请求参数，包含流程编码
     * @return 场景名称列表
     */
    List<ScenarioListResp> listScenarioNames(ScenarioListReq req);

    /**
     * 获取单个场景详情。
     * <p>
     * 根据流程编码和场景编码查询单个场景，返回该场景的完整 YAML 内容。
     *
     * @param req 请求参数，包含流程编码和场景编码
     * @return 场景详情
     */
    ScenarioDetailResp getScenarioDetail(ScenarioDetailReq req);
}

package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.common.req.api.csflow.ScenarioDetailReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioListReq;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioDetailResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioGetResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioListResp;

import java.util.List;

/**
 * 测试场景查询服务接口。
 * <p>
 * 负责所有场景的读操作：获取场景YAML、列表查询、详情查询。
 * 无事务，仅执行查询操作，性能优化版。
 *
 * @author wuyongle
 * @date 2026-05-15
 */
public interface FlowScenarioQueryService {

    /**
     * 获取测试场景 YAML 内容。
     * <p>
     * 查询流程下所有场景，按 sort_order 排序后组装为完整 YAML 文本返回。
     *
     * @param req 请求参数，包含流程编码
     * @return 场景 YAML 内容
     */
    ScenarioGetResp getScenario(ScenarioGetReq req);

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

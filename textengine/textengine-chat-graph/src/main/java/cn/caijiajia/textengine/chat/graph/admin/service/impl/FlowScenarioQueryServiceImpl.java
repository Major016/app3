package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowScenarioQueryService;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowScenarioMapper;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowScenario;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioDetailReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioGetReq;
import cn.caijiajia.textengine.common.req.api.csflow.ScenarioListReq;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioDetailResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioGetResp;
import cn.caijiajia.textengine.common.resp.api.csflow.ScenarioListResp;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 测试场景查询服务实现。
 * <p>
 * 负责所有场景的读操作：获取场景YAML、列表查询、详情查询。
 * 统一使用 Mapper 直接查询，符合 CQRS 读侧简化原则。
 * <p>
 * 职责划分：
 * <ul>
 *   <li>数据异常判断（存在性）由 Service 层负责</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-15
 */
@Service
public class FlowScenarioQueryServiceImpl implements FlowScenarioQueryService {

    /** 流程 Mapper，用于校验场景所属流程是否存在。 */
    @Autowired
    private FlowMapper flowMapper;

    /** 测试场景 Mapper，用于查询流程关联的测试场景。 */
    @Autowired
    private FlowScenarioMapper flowScenarioMapper;

    /**
     * 获取测试场景 YAML 内容。
     * <p>
     * 查询流程下所有场景，按 sort_order 排序后组装为完整 YAML 文本返回。
     *
     * @param req 请求参数，包含流程编码
     * @return 场景 YAML 内容
     */
    @Override
    public ScenarioGetResp getScenario(ScenarioGetReq req) {
        validateFlowExists(req.getFlowCode());

        // 查询流程下所有场景（已按 sort_order 排序）
        List<FlowScenario> scenarios = flowScenarioMapper.selectByFlowCode(req.getFlowCode());

        // 组装为 YAML 文本
        String yamlContent = assembleYaml(scenarios);

        return ScenarioGetResp.builder()
                .scenarioContent(yamlContent)
                .build();
    }

    /**
     * 获取场景名称列表。
     * <p>
     * 查询流程下所有场景，提取场景编码、名称和默认标记，
     * 用于运行测试面板的场景下拉列表。
     *
     * @param req 请求参数，包含流程编码
     * @return 场景名称列表
     */
    @Override
    public List<ScenarioListResp> listScenarioNames(ScenarioListReq req) {
        validateFlowExists(req.getFlowCode());

        // 查询流程下所有场景
        List<FlowScenario> scenarios = flowScenarioMapper.selectByFlowCode(req.getFlowCode());
        if (CollectionUtils.isEmpty(scenarios)) {
            return Collections.emptyList();
        }

        // 构建响应列表
        return scenarios.stream()
                .map(s -> ScenarioListResp.builder()
                        .scenarioCode(s.getScenarioCode())
                        .name(s.getScenarioName())
                        .isDefault(s.getIsDefault())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 获取单个场景详情。
     * <p>
     * 根据流程编码和场景编码查询单个场景，返回该场景的完整 YAML 内容。
     *
     * @param req 请求参数，包含流程编码和场景编码
     * @return 场景详情
     */
    @Override
    public ScenarioDetailResp getScenarioDetail(ScenarioDetailReq req) {
        validateFlowExists(req.getFlowCode());

        // 查询场景
        FlowScenario scenario = flowScenarioMapper.selectByCode(req.getFlowCode(), req.getScenarioCode());
        if (scenario == null) {
            throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_NOT_FOUND.getCode(),
                    "场景不存在: " + req.getScenarioCode());
        }

        return ScenarioDetailResp.builder()
                .scenarioCode(scenario.getScenarioCode())
                .scenarioName(scenario.getScenarioName())
                .isDefault(scenario.getIsDefault())
                .scenarioYaml(scenario.getScenarioYaml())
                .build();
    }

    // ==================== 私有方法 ====================

    /**
     * 校验流程是否存在。
     *
     * @param flowCode 流程编码
     * @throws CsFlowBizException 流程不存在时抛出业务异常
     */
    private void validateFlowExists(String flowCode) {
        Flow flow = flowMapper.selectByFlowCode(flowCode);
        if (flow == null) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_EXISTS.getCode(), "流程不存在: " + flowCode);
        }
    }

    /**
     * 组装场景列表为完整 YAML 文本。
     *
     * @param scenarios 场景实体列表
     * @return YAML 文本
     */
    private String assembleYaml(List<FlowScenario> scenarios) {
        if (CollectionUtils.isEmpty(scenarios)) {
            return "";
        }
        return scenarios.stream()
                .map(FlowScenario::getScenarioYaml)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining("\n\n"));
    }
}

package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowScenarioService;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowEnableStatus;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowScenarioRepository;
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
import org.springframework.transaction.annotation.Transactional;
import org.yaml.snakeyaml.Yaml;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 测试场景管理服务实现。
 * <p>
 * 每个场景一行记录，scenario_yaml 字段存储完整 YAML 内容。
 * 所有版本共享同一套场景配置。
 *
 * @author wuyongle
 * @date 2026-05-11
 */
@Service
public class FlowScenarioServiceImpl implements FlowScenarioService {

    @Autowired
    private FlowRepository flowRepository;

    @Autowired
    private FlowScenarioRepository flowScenarioRepository;

    @Override
    public ScenarioGetResp getScenario(ScenarioGetReq req) {
        // 查询流程
        getFlowByCode(req.getFlowCode());

        // 查询流程下所有场景（已按 sort_order 排序）
        List<FlowScenario> scenarios = flowScenarioRepository.findByFlowCode(req.getFlowCode());

        // 组装为 YAML 文本
        String yamlContent = assembleYaml(scenarios);

        return ScenarioGetResp.builder()
                .scenarioContent(yamlContent)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveScenario(String flowCode, String scenarioContent) {
        // 查询流程
        Flow flow = getFlowByCode(flowCode);

        // 校验流程启停状态
        if (FlowEnableStatus.DISABLED.getCode().equals(flow.getEnableStatus())) {
            throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_EDIT_NOT_ALLOWED);
        }

        // 解析 YAML 为场景列表
        List<Map<String, Object>> scenarioList = parseScenarioYaml(scenarioContent);
        if (scenarioList == null) {
            throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_YAML_PARSE_ERROR);
        }

        // 校验场景规则
        validateScenarios(scenarioList);

        // 获取租户和操作人
        String tenantCode = getTenantCode();
        String operator = getOperator();

        // 查询当前场景数量，用于生成 scenarioCode
        int maxSortOrder = flowScenarioRepository.findMaxSortOrder(flowCode);

        // 删除流程下现有场景
        flowScenarioRepository.deleteByFlowCode(flowCode);

        // 批量插入新场景
        List<FlowScenario> scenarios = new ArrayList<>();
        for (int i = 0; i < scenarioList.size(); i++) {
            Map<String, Object> scenarioMap = scenarioList.get(i);
            String name = getStringValue(scenarioMap, "name");
            Boolean isDefault = getBooleanValue(scenarioMap, "default");

            // 提取该场景的 YAML 内容（单个场景）
            String singleYaml = extractSingleScenarioYaml(scenarioMap);

            // 生成 scenarioCode: scenario_1, scenario_2, ...
            String scenarioCode = "scenario_" + (maxSortOrder + i + 1);

            FlowScenario scenario = FlowScenario.builder()
                    .tenantCode(tenantCode)
                    .flowCode(flowCode)
                    .scenarioCode(scenarioCode)
                    .scenarioName(name)
                    .scenarioYaml(singleYaml)
                    .isDefault(Boolean.TRUE.equals(isDefault))
                    .sortOrder(maxSortOrder + i + 1)
                    .createdBy(operator)
                    .updatedBy(operator)
                    .createdAt(new Date())
                    .updatedAt(new Date())
                    .build();
            scenarios.add(scenario);
        }
        flowScenarioRepository.batchSave(scenarios);
    }

    @Override
    public List<ScenarioListResp> listScenarioNames(ScenarioListReq req) {
        // 查询流程（校验存在性）
        getFlowByCode(req.getFlowCode());

        // 查询流程下所有场景
        List<FlowScenario> scenarios = flowScenarioRepository.findByFlowCode(req.getFlowCode());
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

    @Override
    public ScenarioDetailResp getScenarioDetail(ScenarioDetailReq req) {
        // 查询流程（校验存在性）
        getFlowByCode(req.getFlowCode());

        // 查询场景
        FlowScenario scenario = flowScenarioRepository.findByCode(req.getFlowCode(), req.getScenarioCode());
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
     * 根据流程编码查询流程，不存在则抛异常。
     *
     * @param flowCode 流程编码
     * @return 流程实体
     */
    private Flow getFlowByCode(String flowCode) {
        if (StringUtils.isBlank(flowCode)) {
            throw new CsFlowBizException(CsFlowErrorCode.PARAM_ERROR.getCode(), "流程编码不能为空");
        }

        Flow flow = flowRepository.findByFlowCode(flowCode);
        if (flow == null) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_EXISTS.getCode(),
                    "流程不存在: " + flowCode);
        }
        return flow;
    }

    /**
     * 解析场景 YAML 为列表。
     *
     * @param yamlContent YAML 内容
     * @return 场景列表，解析失败返回 null
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseScenarioYaml(String yamlContent) {
        if (StringUtils.isBlank(yamlContent)) {
            return Collections.emptyList();
        }
        try {
            Yaml yaml = new Yaml();
            Object data = yaml.load(yamlContent);
            if (data instanceof List) {
                return (List<Map<String, Object>>) data;
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 校验场景规则。
     *
     * @param scenarios 场景列表
     */
    private void validateScenarios(List<Map<String, Object>> scenarios) {
        Set<String> names = new HashSet<>();
        int defaultCount = 0;

        for (Map<String, Object> scenario : scenarios) {
            String name = getStringValue(scenario, "name");
            if (StringUtils.isBlank(name)) {
                throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_NAME_EMPTY);
            }
            if (!names.add(name)) {
                throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_NAME_DUPLICATED.getCode(),
                        "场景名称重复: " + name);
            }
            Boolean isDefault = getBooleanValue(scenario, "default");
            if (Boolean.TRUE.equals(isDefault)) {
                defaultCount++;
            }
        }
        if (defaultCount > 1) {
            throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_DEFAULT_DUPLICATED);
        }
    }

    /**
     * 组装场景列表为完整 YAML 文本。
     *
     * @param scenarios 场景列表
     * @return YAML 文本
     */
    private String assembleYaml(List<FlowScenario> scenarios) {
        if (CollectionUtils.isEmpty(scenarios)) {
            return "";
        }
        // 将每个场景的 YAML 内容拼接，用换行分隔
        return scenarios.stream()
                .map(FlowScenario::getScenarioYaml)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining("\n\n"));
    }

    /**
     * 提取单个场景的 YAML 内容。
     *
     * @param scenarioMap 场景数据
     * @return YAML 文本
     */
    private String extractSingleScenarioYaml(Map<String, Object> scenarioMap) {
        Yaml yaml = new Yaml();
        List<Map<String, Object>> list = Collections.singletonList(scenarioMap);
        return yaml.dump(list);
    }

    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? String.valueOf(value) : null;
    }

    private Boolean getBooleanValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }

    private String getTenantCode() {
        String tenantCode = ParameterThreadLocal.getTenantCode();
        return StringUtils.isNotBlank(tenantCode) ? tenantCode : "default";
    }

    private String getOperator() {
        String operator = ParameterThreadLocal.getName();
        return StringUtils.isNotBlank(operator) ? operator : "system";
    }
}

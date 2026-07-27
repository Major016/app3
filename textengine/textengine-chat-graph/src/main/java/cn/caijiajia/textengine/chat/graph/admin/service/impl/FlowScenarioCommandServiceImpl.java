package cn.caijiajia.textengine.chat.graph.admin.service.impl;

import cn.caijiajia.textengine.chat.graph.admin.dto.ScenarioDTO;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ParseResult;
import cn.caijiajia.textengine.chat.graph.admin.parse.ScenarioParser;
import cn.caijiajia.textengine.chat.graph.admin.service.FlowScenarioCommandService;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.CommonValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.FlowValidator;
import cn.caijiajia.textengine.chat.graph.admin.service.validator.ScenarioValidator;
import cn.caijiajia.textengine.chat.graph.dao.FlowRepository;
import cn.caijiajia.textengine.chat.graph.dao.FlowScenarioRepository;
import cn.caijiajia.textengine.chat.graph.dao.pojo.Flow;
import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowScenario;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 测试场景命令服务实现。
 * <p>
 * 负责所有场景的写操作：保存场景。
 * 带事务，业务校验。
 * <p>
 * 职责划分：
 * <ul>
 *   <li>数据异常判断（存在性）由 Service 层负责</li>
 *   <li>业务规则校验由 Validator 层负责</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-15
 */
@Service
public class FlowScenarioCommandServiceImpl implements FlowScenarioCommandService {

    @Autowired
    private FlowRepository flowRepository;

    @Autowired
    private FlowScenarioRepository flowScenarioRepository;

    @Autowired
    private ScenarioValidator scenarioValidator;

    @Autowired
    private FlowValidator flowValidator;

    @Autowired
    private CommonValidator commonValidator;

    /**
     * 保存测试场景 YAML 内容。
     * <p>
     * 执行流程：
     * <ol>
     *   <li>查询并校验流程存在且未停用</li>
     *   <li>解析 YAML 为场景 DTO 列表</li>
     *   <li>校验场景规则（名称非空、唯一性、默认场景唯一）</li>
     *   <li>删除旧场景，批量插入新场景</li>
     * </ol>
     *
     * @param flowCode        流程编码
     * @param scenarioContent 场景 YAML 内容
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveScenario(String flowCode, String scenarioContent) {
        // 1. 查询并校验流程
        Flow flow = getFlowByCode(flowCode);
        flowValidator.ensureNotDisabled(flow);

        // 2. 解析 YAML
        ParseResult<List<ScenarioDTO>> parseResult = ScenarioParser.parse(scenarioContent);

        if (!parseResult.isValid()) {
            throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_YAML_PARSE_ERROR.getCode(), JSON.toJSONString(parseResult.getErrors()));
        }

        List<ScenarioDTO> scenarios = parseResult.getData();
        // 3. 校验场景规则
        scenarioValidator.ensureScenarioRules(scenarios);

        // 4. 持久化
        persistScenarios(flow, scenarios);
    }

    // ==================== 私有方法 ====================

    /**
     * 根据流程编码查询流程，不存在则抛异常。
     *
     * @param flowCode 流程编码
     * @return 流程实体
     * @throws CsFlowBizException 流程编码为空或流程不存在
     */
    private Flow getFlowByCode(String flowCode) {

        Flow flow = flowRepository.findByFlowCode(flowCode);
        if (flow == null) {
            throw new CsFlowBizException(CsFlowErrorCode.FLOW_NOT_EXISTS.getCode(),
                    "流程不存在: " + flowCode);
        }
        return flow;
    }

    /**
     * 持久化场景列表。
     * <p>
     * 执行流程：
     * <ol>
     *   <li>删除流程下现有场景</li>
     *   <li>批量插入新场景</li>
     * </ol>
     *
     * @param flow      流程
     * @param scenarios 场景 DTO 列表
     */
    private void persistScenarios(Flow flow, List<ScenarioDTO> scenarios) {
        String operator = commonValidator.requireOperator();
        String flowCode = flow.getFlowCode();

        // 删除流程下现有场景
        flowScenarioRepository.deleteByFlowCode(flowCode);

        // 批量插入新场景
        List<FlowScenario> entities = new ArrayList<>();
        for (int i = 0; i < scenarios.size(); i++) {
            ScenarioDTO dto = scenarios.get(i);

            // 提取该场景的 YAML 内容（单个场景）
            String singleYaml = ScenarioParser.toYaml(dto);

            // 根据 name 生成 scenarioCode（幂等：name 不变，code 不变）
            String scenarioCode = generateScenarioCode(dto.getName());

            // sortOrder 使用递增序号，用于排序
            int sortOrder = i + 1;

            FlowScenario entity = FlowScenario.builder()
                    .tenantCode(flow.getTenantCode())
                    .flowCode(flowCode)
                    .scenarioCode(scenarioCode)
                    .scenarioName(dto.getName())
                    .scenarioYaml(singleYaml)
                    .isDefault(Boolean.TRUE.equals(dto.getIsDefault()))
                    .sortOrder(sortOrder)
                    .createdBy(operator)
                    .updatedBy(operator)
                    .createdAt(new Date())
                    .updatedAt(new Date())
                    .build();
            entities.add(entity);
        }
        flowScenarioRepository.batchSave(entities);
    }

    /**
     * 根据场景名称生成场景编码。
     * <p>
     * 使用 MD5 摘要的前 12 位，保证：
     * <ul>
     *   <li>code 较短（12 字符）</li>
     *   <li>name 不变时 code 不变（幂等）</li>
     *   <li>碰撞概率极低（48 位二进制，1000 个场景碰撞概率约 0.000001%）</li>
     * </ul>
     *
     * @param scenarioName 场景名称
     * @return 场景编码，如 "a1b2c3d4e5f6"
     */
    private String generateScenarioCode(String scenarioName) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(scenarioName.getBytes(StandardCharsets.UTF_8));
            // 取前 6 字节（12 位十六进制）
            StringBuilder sb = new StringBuilder(12);
            for (int i = 0; i < 6; i++) {
                sb.append(String.format("%02x", digest[i]));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // MD5 是标准算法，不会抛出
            throw new RuntimeException(e);
        }
    }
}

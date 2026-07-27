package cn.caijiajia.textengine.chat.graph.admin.service.validator;

import cn.caijiajia.textengine.chat.graph.admin.dto.ScenarioDTO;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException;
import cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowErrorCode;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 测试场景校验器。
 * <p>
 * 封装测试场景相关的业务规则校验逻辑：
 * <ul>
 *   <li>场景名称非空</li>
 *   <li>场景名称唯一性</li>
 *   <li>默认场景唯一性</li>
 * </ul>
 * <p>
 * 只做校验，不查询数据库，不包含存在性校验（存在性由 Service 层负责）。
 *
 * @author wuyongle
 * @date 2026-05-14
 */
@Component
public class ScenarioValidator {

    // ==================== 业务规则校验方法 ====================

    /**
     * 校验场景列表的业务规则。
     * <p>
     * 业务规则：
     * <ul>
     *   <li>每个场景 name 非空</li>
     *   <li>场景名称同一流程内唯一</li>
     *   <li>default=true 最多一个</li>
     * </ul>
     *
     * @param scenarios 场景列表
     * @throws CsFlowBizException 不满足校验规则时抛出
     */
    public void ensureScenarioRules(List<ScenarioDTO> scenarios) {
        if (scenarios == null || scenarios.isEmpty()) {
            return;
        }

        Set<String> names = new HashSet<>();
        int defaultCount = 0;

        for (ScenarioDTO scenario : scenarios) {
            // 校验名称非空
            String name = ensureNameNotEmpty(scenario);

            // 校验名称唯一性
            ensureNameUnique(names, name);
            names.add(name);

            // 统计默认场景数量
            if (Boolean.TRUE.equals(scenario.getIsDefault())) {
                defaultCount++;
            }
        }

        // 校验默认场景唯一性
        ensureDefaultUnique(defaultCount);
    }

    // ==================== 私有原子校验方法 ====================

    /**
     * 确保场景名称非空。
     *
     * @param scenario 场景数据
     * @return 场景名称
     * @throws CsFlowBizException 场景名称为空时抛出
     */
    private String ensureNameNotEmpty(ScenarioDTO scenario) {
        String name = scenario.getName();
        if (StringUtils.isBlank(name)) {
            throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_NAME_EMPTY);
        }
        return name;
    }

    /**
     * 确保场景名称唯一。
     *
     * @param names 已存在的名称集合
     * @param name  当前场景名称
     * @throws CsFlowBizException 场景名称重复时抛出
     */
    private void ensureNameUnique(Set<String> names, String name) {
        if (names.contains(name)) {
            throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_NAME_DUPLICATED.getCode(),
                    "场景名称重复: " + name);
        }
    }

    /**
     * 确保默认场景唯一。
     *
     * @param defaultCount 默认场景数量
     * @throws CsFlowBizException 默认场景超过一个时抛出
     */
    private void ensureDefaultUnique(int defaultCount) {
        if (defaultCount > 1) {
            throw new CsFlowBizException(CsFlowErrorCode.SCENARIO_DEFAULT_DUPLICATED);
        }
    }
}

package cn.caijiajia.textengine.chat.graph.admin.parse;

import cn.caijiajia.textengine.chat.graph.admin.dto.ScenarioDTO;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 测试场景业务规则校验器。
 * <p>
 * 纯逻辑校验，不依赖外部数据，不抛异常，收集错误返回。
 * <p>
 * 业务规则：
 * <ul>
 *   <li>场景名称非空</li>
 *   <li>场景名称同一流程内唯一</li>
 *   <li>default=true 最多一个</li>
 * </ul>
 *
 * @author wuyongle
 * @date 2026-05-14
 */
public final class ScenarioValidator {

    /**
     * 私有构造方法，防止实例化工具类。
     */
    private ScenarioValidator() {
    }

    /**
     * 校验场景列表的业务规则。
     * <p>
     * 业务规则：
     * <ul>
     *   <li>场景名称非空</li>
     *   <li>场景名称同一流程内唯一</li>
     *   <li>default=true 最多一个</li>
     * </ul>
     *
     * @param scenarios 场景列表
     * @return 校验错误列表，无错误时返回空列表
     */
    public static List<ValidationError> validate(List<ScenarioDTO> scenarios) {
        List<ValidationError> errors = new ArrayList<>();

        if (scenarios == null || scenarios.isEmpty()) {
            return errors;
        }

        Set<String> names = new HashSet<>();
        int defaultCount = 0;

        for (int i = 0; i < scenarios.size(); i++) {
            ScenarioDTO scenario = scenarios.get(i);
            String path = "scenarios[" + i + "]";

            // name 非空校验
            String name = scenario.getName();
            if (name == null || name.trim().isEmpty()) {
                errors.add(ValidationError.error(path + ".name",
                        "场景名称不能为空"));
                continue;
            }

            // 名称唯一性
            if (names.contains(name)) {
                errors.add(ValidationError.error(path + ".name",
                        "场景名称重复: " + name));
            }
            names.add(name);

            // 统计默认场景
            if (Boolean.TRUE.equals(scenario.getIsDefault())) {
                defaultCount++;
            }
        }

        // 默认场景唯一性
        if (defaultCount > 1) {
            errors.add(ValidationError.error("scenarios",
                    "只能有一个默认场景"));
        }

        return errors;
    }
}

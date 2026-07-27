package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * AI机器人场景配置根对象
 * 包含不同业务线的场景配置
 *
 * @author system
 * @date 2025/10/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiRobotScenarioConfig {

    /**
     * DX业务线配置（电销）
     */
    @Builder.Default
    private Map<String, ScenarioDetail> dx = new HashMap<>();

    /**
     * DH业务线配置（贷后）
     */
    @Builder.Default
    private Map<String, ScenarioDetail> dh = new HashMap<>();

    /**
     * KF业务线配置（客服）
     */
    @Builder.Default
    private Map<String, ScenarioDetail> kf = new HashMap<>();

    /**
     * 根据业务线和场景名称获取场景详情
     *
     * @param businessLine 业务线代码（DX/DH/KF）
     * @param scenarioName 场景名称
     * @return 场景详情配置，如果不存在返回null
     */
    public ScenarioDetail getScenarioDetail(String businessLine, String scenarioName) {
        if (businessLine == null || scenarioName == null) {
            return null;
        }

        Map<String, ScenarioDetail> lineConfig = getTenantConfig(businessLine);
        if (lineConfig == null) {
            return null;
        }

        return lineConfig.get(scenarioName);
    }

    /**
     * 获取指定业务线的配置
     *
     * @param businessLine 业务线代码
     * @return 业务线配置Map
     */
    public Map<String, ScenarioDetail> getTenantConfig(String businessLine) {
        if ("DX".equalsIgnoreCase(businessLine)) {
            return dx;
        } else if ("DH".equalsIgnoreCase(businessLine)) {
            return dh;
        } else if ("KF".equalsIgnoreCase(businessLine)) {
            return kf;
        }
        return null;
    }
}
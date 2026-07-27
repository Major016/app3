package cn.caijiajia.textengine.chat.graph.admin.service;

/**
 * 测试场景命令服务接口。
 * <p>
 * 负责所有场景的写操作：保存场景。
 * 仅执行增删改事务操作，不包含任何查询逻辑。
 *
 * @author wuyongle
 * @date 2026-05-15
 */
public interface FlowScenarioCommandService {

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
     * @param flowCode        流程编码
     * @param scenarioContent 场景 YAML 内容
     */
    void saveScenario(String flowCode, String scenarioContent);
}

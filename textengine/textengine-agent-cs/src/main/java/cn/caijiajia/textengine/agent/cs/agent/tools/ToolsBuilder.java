package cn.caijiajia.textengine.agent.cs.agent.tools;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentContext;
import cn.caijiajia.textengine.agent.cs.skill.SkillManager;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailResponse;
import dev.langchain4j.agent.tool.ToolSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 工具列表构建器
 *
 * <p>根据当前激活的 SKILL 动态构建可用的工具列表</p>
 *
 * <p>构建规则：</p>
 * <ul>
 *   <li>控制流工具始终可用（i_escalate_to_l2_tool, i_to_human_tool, i_out_of_scope_tool）</li>
 *   <li>SKILL 管理工具始终可用（i_set_skill_tool, i_clear_skill_tool）</li>
 *   <li>如果有激活的 SKILL，构建 SKILL 相关的工具 + 始终可用的工具</li>
 *   <li>如果没有激活的 SKILL，只构建始终可用的工具</li>
 * </ul>
 *
 * <p>设计目标：</p>
 * <ul>
 *   <li>降低 CsAgentRobotExecutor 的复杂度</li>
 *   <li>集中管理工具列表构建逻辑</li>
 *   <li>便于测试和维护</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-07
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolsBuilder {

    private final SkillManager skillManager;

    /**
     * 控制流工具名称列表
     * <p>控制流工具的特点：立即终止 ReAct 循环，不需要真正执行</p>
     */
    private static final Set<String> CONTROL_FLOW_TOOLS = Set.of(
            "i_escalate_to_l2_tool",
            "i_to_human_tool",
            "i_out_of_scope_tool",
            "i_clear_skill_tool"
    );

    /**
     * SKILL 管理工具
     * <p>用于加载和切换 SKILL</p>
     */
    private static final Set<String> SKILL_MANAGEMENT_TOOLS = Set.of(
            "i_set_skill_tool"
    );

    /**
     * 构建工具列表
     *
     * <p>构建逻辑：</p>
     * <ol>
     *   <li>如果没有激活的 SKILLS，只返回控制流工具 + SKILL 管理工具</li>
     *   <li>如果有激活的 SKILLS，返回所有 SKILLS 的工具 + 控制流工具 + SKILL 管理工具</li>
     *   <li>如果获取 SKILL 详情失败，降级为只返回控制流工具 + SKILL 管理工具</li>
     * </ol>
     *
     * @param context Agent 上下文
     * @return 构建后的工具列表
     */
    public List<ToolSpecification> buildTools(AgentContext context) {
        Map<String, List<String>> activeSkills = context.getActiveSkills();

        // 始终可用的工具：控制流工具 + SKILL 管理工具
        List<String> alwaysAvailable = buildAlwaysAvailableTools();

        // 如果没有激活的 SKILLS，只返回始终可用的工具
        if (activeSkills == null || activeSkills.isEmpty()) {
            log.debug("无激活 SKILLS，只返回控制流工具和 SKILL 管理工具");
            return filterByToolNames(context.getAvailableTools(), alwaysAvailable);
        }

        // 如果有激活的 SKILLS，返回所有 SKILLS 的工具 + 始终可用的工具
        return buildBySkills(context, activeSkills, alwaysAvailable);
    }

    /**
     * 构建始终可用的工具列表
     *
     * @return 始终可用的工具名称列表
     */
    private List<String> buildAlwaysAvailableTools() {
        List<String> alwaysAvailable = new ArrayList<>(CONTROL_FLOW_TOOLS);
        alwaysAvailable.addAll(SKILL_MANAGEMENT_TOOLS);
        return alwaysAvailable;
    }

    /**
     * 根据多个 SKILLS 构建工具列表
     *
     * @param context          Agent 上下文
     * @param activeSkills     当前激活的 SKILLS 集合
     * @param alwaysAvailable  始终可用的工具列表
     * @return 构建后的工具列表
     */
    private List<ToolSpecification> buildBySkills(
            AgentContext context,
            Map<String, List<String>> activeSkills,
            List<String> alwaysAvailable
    ) {
        try {
            // 收集所有 SKILLS 的工具列表（去重）
            Set<String> allSkillTools = new java.util.HashSet<>();

            for (Map.Entry<String, List<String>> entry : activeSkills.entrySet()) {
                String skillName = entry.getKey();
                List<String> references = entry.getValue();

                try {
                    // 获取 SKILL 详情
                    SkillDetailResponse skill = skillManager.getSkillDetail(skillName, references);

                    if (skill != null && skill.getTools() != null) {
                        allSkillTools.addAll(skill.getTools());
                        log.debug("收集 SKILL 工具: skillName={}, tools={}", skillName, skill.getTools());
                    } else {
                        log.warn("SKILL 不存在或无工具: skillName={}", skillName);
                    }
                } catch (Exception e) {
                    log.error("获取 SKILL 工具失败: skillName={}, error={}", skillName, e.getMessage(), e);
                    // 继续处理下一个 SKILL
                }
            }

            if (allSkillTools.isEmpty()) {
                log.debug("所有 SKILLS 均无可用工具，返回控制流工具和 SKILL 管理工具");
                return filterByToolNames(context.getAvailableTools(), alwaysAvailable);
            }

            log.debug("激活 SKILLS: {}，返回 {} 个 SKILL 工具 + 控制流工具 + SKILL 管理工具",
                    activeSkills.keySet(), allSkillTools.size());

            // 合并所有 SKILL 工具和始终可用的工具
            List<String> allowedTools = new ArrayList<>(alwaysAvailable);
            allowedTools.addAll(allSkillTools);

            return filterByToolNames(context.getAvailableTools(), allowedTools);

        } catch (Exception e) {
            log.error("构建工具列表失败: skills={}, error={}，降级为只返回控制流工具和 SKILL 管理工具",
                    activeSkills.keySet(), e.getMessage(), e);
            // 失败时降级为只返回始终可用的工具
            return filterByToolNames(context.getAvailableTools(), alwaysAvailable);
        }
    }

    /**
     * 根据工具名称列表过滤工具
     *
     * @param availableTools 可用的工具列表
     * @param allowedNames   允许的工具名称列表
     * @return 过滤后的工具列表
     */
    private List<ToolSpecification> filterByToolNames(
            List<ToolSpecification> availableTools,
            List<String> allowedNames
    ) {
        return availableTools.stream()
                .filter(spec -> allowedNames.contains(spec.name()))
                .collect(Collectors.toList());
    }

    /**
     * 获取控制流工具名称集合
     *
     * @return 控制流工具名称集合
     */
    public static Set<String> getControlFlowTools() {
        return CONTROL_FLOW_TOOLS;
    }

    /**
     * 判断是否为控制流工具
     *
     * @param toolName 工具名称
     * @return 是否为控制流工具
     */
    public static boolean isControlFlowTool(String toolName) {
        return CONTROL_FLOW_TOOLS.contains(toolName);
    }

    /**
     * 判断是否为业务工具（非控制流、非 SKILL 工具）
     *
     * @param toolName 工具名称
     * @return 是否为业务工具
     */
    public static boolean isBusinessTool(String toolName) {
        return !isControlFlowTool(toolName) && !SKILL_MANAGEMENT_TOOLS.contains(toolName);
    }

    /**
     * 判断是否为操作类业务工具（w_ 前缀）
     *
     * @param toolName 工具名称
     * @return 是否为操作类业务工具
     */
    public static boolean isActionTool(String toolName) {
        return isBusinessTool(toolName) && toolName.startsWith("w_");
    }

    /**
     * 判断是否为查询类业务工具（非 w_ 前缀的业务工具）
     *
     * @param toolName 工具名称
     * @return 是否为查询类业务工具
     */
    public static boolean isQueryTool(String toolName) {
        return isBusinessTool(toolName) && !toolName.startsWith("w_");
    }
}

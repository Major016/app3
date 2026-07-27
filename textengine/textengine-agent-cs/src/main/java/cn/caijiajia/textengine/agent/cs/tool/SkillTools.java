package cn.caijiajia.textengine.agent.cs.tool;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentContext;
import cn.caijiajia.textengine.agent.cs.agent.extension.SessionStateManager;
import cn.caijiajia.textengine.agent.cs.agent.context.AgentContextHolder;
import cn.caijiajia.textengine.agent.cs.skill.SkillManager;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailResponse;
import com.alibaba.fastjson.JSON;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SKILL 管理工具
 *
 * <p>提供 SKILL（专业领域知识）的加载功能</p>
 *
 * <p>SKILL 机制说明：</p>
 * <ul>
 *   <li>SKILL 是针对特定领域的专业知识和工具集合</li>
 *   <li>加载 SKILL 后，其内容会注入到 System Prompt 中</li>
 *   <li>SKILL 会持久化到 Redis，后续对话自动使用</li>
 *   <li>可用工具列表会被过滤为 SKILL 相关的工具</li>
 *   <li>清除 SKILL 的功能已移至 ControlTools（作为控制流工具终止 ReAct 循环）</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-07
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SkillTools {

    private final SkillManager skillLoader;
    private final SessionStateManager sessionStateManager;

    /**
     * 加载专业领域知识（SKILL）
     *
     * <p>使用场景：</p>
     * <ul>
     *   <li>用户咨询特定领域的问题（如退款、账户、订单等）</li>
     *   <li>需要加载该领域的专业知识和工具</li>
     *   <li>提升回答的专业性和准确性</li>
     * </ul>
     *
     * <p>执行流程：</p>
     * <ol>
     *   <li>调用知识库服务获取所有 SKILL 内容</li>
     *   <li>保存到 Redis（持久化到会话状态，替换模式）</li>
     *   <li>保存到当前上下文（用于本次对话）</li>
     *   <li>返回执行结果给 LLM</li>
     * </ol>
     *
     * <p>注意：</p>
     * <ul>
     *   <li>SKILL 名称必须从 skill_meta_list 中选择</li>
     *   <li>每次调用会完全替换之前激活的 SKILLS</li>
     *   <li>加载成功后，下一轮对话会自动注入所有 SKILL 内容到 System Prompt</li>
     * </ul>
     *
     * @param activeSkills SKILL 字典（必填），格式：{"Skill名称": ["reference名称", "reference名称"]}
     * @return 工具执行结果（JSON 格式）
     */
    @Tool(name = "i_set_skill_tool", value = "动态加载或更新Skill知识。当需要根据用户意图切换业务场景、加载对应的Skill知识时使用。支持一次性激活多个SKILLS。")
    public String useSkill(@P("要设置的active_skills字典，格式：{\\\"Skill名称\\\": [\\\"reference名称\\\", \\\"reference名称\\\"]}。") Map<String, List<String>> activeSkills) {
        log.info("SKILL 工具调用: i_set_skill_tool, activeSkills={}", JSON.toJSONString(activeSkills));

        Map<String, Object> result = new HashMap<>();

        try {
            // 1. 参数校验
            if (activeSkills == null || activeSkills.isEmpty()) {
                result.put("success", false);
                result.put("message", "参数错误：activeSkills 不能为空");
                return JSON.toJSONString(result);
            }

            // 2. 从 ThreadLocal 获取上下文
            AgentContext context = AgentContextHolder.get();
            if (context == null) {
                log.error("AgentContext 未设置到 ThreadLocal，无法执行 i_set_skill_tool");
                result.put("success", false);
                result.put("message", "系统错误：上下文未初始化");
                return JSON.toJSONString(result);
            }

            // 3. 处理每个 SKILL，收集成功加载的 SKILLS
            Map<String, Object> skillResults = new HashMap<>();
            Map<String, List<String>> successfulSkills = new HashMap<>();
            boolean hasSuccess = false;

            for (Map.Entry<String, List<String>> entry : activeSkills.entrySet()) {
                String skillName = entry.getKey();
                List<String> references = entry.getValue();

                log.info("处理 SKILL: skillName={}, references={}", skillName, references);

                try {
                    // 调用知识库服务获取 SKILL 详情
                    SkillDetailResponse skillDetail = skillLoader.getSkillDetail(skillName, references);

                    if (skillDetail != null && skillDetail.getContent() != null && !skillDetail.getContent().isEmpty()) {
                        // 记录成功的 SKILL
                        successfulSkills.put(skillName, references);

                        // 记录成功结果
                        Map<String, Object> skillResult = new HashMap<>();
                        skillResult.put("success", true);
                        skillResult.put("message", "加载成功");
                        skillResult.put("contentLength", skillDetail.getContent().length());
                        skillResult.put("references", references);
                        skillResults.put(skillName, skillResult);

                        hasSuccess = true;
                        log.info("SKILL 加载成功: skillName={}, contentLength={}",
                                skillName, skillDetail.getContent().length());
                    } else {
                        Map<String, Object> skillResult = new HashMap<>();
                        skillResult.put("success", false);
                        skillResult.put("message", "SKILL 不存在或内容为空");
                        skillResults.put(skillName, skillResult);

                        log.warn("SKILL 不存在或内容为空: skillName={}", skillName);
                    }
                } catch (Exception e) {
                    Map<String, Object> skillResult = new HashMap<>();
                    skillResult.put("success", false);
                    skillResult.put("message", e.getMessage());
                    skillResults.put(skillName, skillResult);

                    log.error("加载 SKILL 失败: skillName={}", skillName, e);
                }
            }

            // 4. 如果有成功加载的 SKILLS，保存到 Redis 和上下文（替换模式）
            if (hasSuccess && !successfulSkills.isEmpty()) {
                // 保存到 Redis（持久化到会话状态，完全替换）
                sessionStateManager.setActiveSkills(context.getSessionId(), successfulSkills);
                log.info("SKILLS 已保存到 Redis: sessionId={}, skills={}",
                        context.getSessionId(), successfulSkills.keySet());

                // 设置到当前上下文（用于本次对话，完全替换）
                context.setActiveSkills(successfulSkills);
                log.info("SKILLS 已设置到上下文: skills={}", successfulSkills.keySet());
            }

            // 5. 返回汇总结果
            result.put("success", hasSuccess);
            result.put("skillResults", skillResults);
            result.put("activatedSkills", successfulSkills.keySet());
            result.put("message", hasSuccess ?
                    String.format("成功激活 %d 个 SKILL。这些 SKILL 的内容已注入到系统提示词中，你现在可以使用这些领域的专业知识和工具来回答用户问题。", successfulSkills.size()) :
                    "所有 SKILL 加载失败，请检查 SKILL 名称是否正确");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", String.format("加载 SKILL 失败: %s", e.getMessage()));
            log.error("加载 SKILL 失败", e);
        }

        return JSON.toJSONString(result);
    }
}

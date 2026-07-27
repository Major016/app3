package cn.caijiajia.textengine.agent.cs.agent.prompt;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentContext;
import cn.caijiajia.textengine.agent.cs.skill.SkillManager;
import cn.caijiajia.textengine.feignclient.kbcore.dto.RefMeta;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailResponse;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillMetaResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * System Prompt 构建器
 *
 * <p>负责动态构建 Agent 的 System Prompt，包含以下部分：</p>
 * <ul>
 *   <li>基础 System Prompt（根据能力级别加载）</li>
 *   <li>Skills Metadata 列表（当前级别可用的所有 Skill）</li>
 *   <li>当前激活的 SKILL 内容（动态注入）</li>
 * </ul>
 *
 * <p>设计目标：</p>
 * <ul>
 *   <li>降低 CsAgentRobotExecutor 的复杂度</li>
 *   <li>集中管理 Prompt 构建逻辑</li>
 *   <li>便于测试和维护</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-07
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PromptBuilder {

    /**
     * 缓存分隔标记
     * <p>用于标记 System Prompt 中不同缓存层级的边界</p>
     * <p>NettyLangchainHttpClient 按此标记拆分 system message 为多个 content 块，注入 cache_control</p>
     */
    public static final String CACHE_BREAK = "\n<!-- CACHE_BREAK -->\n";

    private final PromptLoader promptLoader;
    private final SkillManager skillManager;

    /**
     * 构建完整的 System Prompt
     *
     * <p>构建流程：</p>
     * <ol>
     *   <li>加载基础 System Prompt（根据能力级别）</li>
     *   <li>注入 Skills Metadata 列表（当前级别可用的所有 Skill）</li>
     *   <li>如果有激活的 SKILL，注入 SKILL 详细内容</li>
     *   <li>追加用户登录状态信息（每次都有，位置固定以提高缓存命中率）</li>
     *   <li>如果对话历史中存在工具结果缓存，注入工具结果复用提示（放在最末尾避免影响前缀缓存）</li>
     * </ol>
     *
     * <p>设计说明：</p>
     * <ul>
     *   <li>用户登录状态是动态变化的信息，放在 Prompt 最后可以提高前面静态部分的缓存命中率</li>
     *   <li>LLM 缓存机制会缓存 Prompt 的前缀部分，动态信息放在最后可以最大化缓存利用</li>
     *   <li>工具结果复用提示仅在 chatMemory 中存在工具结果时追加，引导 LLM 减少重复工具调用</li>
     * </ul>
     *
     * @param context Agent 上下文
     * @return 完整的 System Prompt
     */
    public String buildSystemPrompt(AgentContext context) {
        StringBuilder prompt = new StringBuilder();

        // ①② 静态内容：基础 System Prompt + Skills Metadata（全局缓存，标记1）
        String basePrompt = promptLoader.getSystemPrompt(context.getLevel());
        prompt.append(basePrompt);
        appendSkillsMetadata(prompt, context);

        prompt.append(CACHE_BREAK);  // 标记1 边界

        // ③a SKILL 主内容（同 SKILL 缓存，标记2）
        if (appendSkillsContent(prompt, context)) {
            prompt.append(CACHE_BREAK);  // 标记2 边界

            // ③b References 内容（同 SKILL + 同 refs 缓存，标记3）
            if (appendSkillsReferences(prompt, context)) {
                prompt.append(CACHE_BREAK);  // 标记3 边界
            }
        }

        // ④⑤ 动态内容（不缓存）
        appendDynamicPrompt(prompt, context);

        // 最后替换 Prompt 参数占位符
        return replacePromptParameter(prompt, context);
    }

    /**
     * 替换 Prompt 中的动态参数占位符
     *
     * <p>从 Prompt 模板中查找所有 {{key}} 格式的占位符，并使用 AgentContext.promptParameter 中的值进行替换</p>
     *
     * <p>占位符格式说明：</p>
     * <ul>
     *   <li>占位符格式：{{key}}，例如 {{sessionTags}}、{{messageTags}}</li>
     *   <li>如果 promptParameter 中存在对应的 key，则替换为其 value</li>
     *   <li>如果 promptParameter 为 null 或不包含对应的 key，则保持占位符不变</li>
     * </ul>
     *
     * <p>使用示例：</p>
     * <pre>
     * 原始 Prompt: "用户标签：{{sessionTags}}，当前消息标签：{{messageTags}}"
     * promptParameter: {"sessionTags": "VIP,高价值", "messageTags": "投诉"}
     * 替换后: "用户标签：VIP,高价值，当前消息标签：投诉"
     * </pre>
     *
     * @param prompt  待替换的 Prompt（StringBuilder 类型）
     * @param context Agent 上下文，包含 promptParameter 参数映射
     */
    private String replacePromptParameter(StringBuilder prompt, AgentContext context) {
        // 1. 检查参数有效性
        if (context == null || context.getPromptParameter() == null || context.getPromptParameter().isEmpty()) {
            log.debug("Prompt 参数替换跳过: promptParameter 为空或 null");
            return prompt.toString();
        }

        Map<String, String> promptParameter = context.getPromptParameter();
        String promptStr = prompt.toString();

        // 2. 遍历 promptParameter，逐个替换占位符
        for (Map.Entry<String, String> entry : promptParameter.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            String placeholder = "{{" + key + "}}";

            if (promptStr.contains(placeholder)) {
                promptStr = promptStr.replace(placeholder, value);
                log.debug("替换 Prompt 参数: key={}, value={}", key, value);
            }
        }
        return promptStr;
    }

    /**
     * 注入 Skills Metadata 列表
     *
     * <p>从知识库服务查询当前能力级别可用的所有 Skill 元数据</p>
     * <p>格式化为 Markdown 列表，包含：Skill 名称、描述、分类、工具、References</p>
     *
     * @param prompt  Prompt 构建器
     * @param context Agent 上下文
     */
    private void appendSkillsMetadata(StringBuilder prompt, AgentContext context) {
        try {
            List<String> levelTags = List.of(context.getLevel().getLevelTag());
            log.info("查询 Skills Metadata: level={}, levelTag={}",
                    context.getLevel(), context.getLevel().getLevelTag());

            List<SkillMetaResponse> skillMetas = skillManager.listSkills(levelTags);

            if (!skillMetas.isEmpty()) {
                prompt.append("\n\n## 可用 Skills 列表 (skill_meta_list)\n\n");

                for (SkillMetaResponse meta : skillMetas) {
                    prompt.append(String.format("### %s\n", meta.getSkillName()));
                    prompt.append(String.format("- **描述**: %s\n", meta.getSkillDesc()));
                    prompt.append(String.format("- **分类**: %s\n", meta.getCategory()));
                    prompt.append(String.format("- **工具**: %s\n", String.join(", ", meta.getTools())));

                    if (meta.getReferences() != null && !meta.getReferences().isEmpty()) {
                        prompt.append("- **References**:\n");
                        for (RefMeta ref : meta.getReferences()) {
                            prompt.append(String.format("  - `%s`: %s\n", ref.getRefName(), ref.getRefDesc()));
                        }
                    }
                    prompt.append("\n");
                }

                log.debug("注入 Skills Metadata: level={}, count={}", context.getLevel(), skillMetas.size());
            } else {
                log.warn("未找到可用的 Skills Metadata: level={}", context.getLevel());
            }
        } catch (Exception e) {
            log.error("加载 Skills Metadata 失败: level={}, error={}",
                    context.getLevel(), e.getMessage(), e);
            // 失败不影响主流程，继续执行
        }
    }

    /**
     * 注入当前激活的 SKILL 主内容（不含 References）
     *
     * <p>对应缓存标记2：同 SKILL 会话共享</p>
     *
     * @param prompt  Prompt 构建器
     * @param context Agent 上下文
     * @return true 表示有内容写入
     */
    private boolean appendSkillsContent(StringBuilder prompt, AgentContext context) {
        Map<String, List<String>> activeSkills = context.getActiveSkills();

        if (activeSkills == null || activeSkills.isEmpty()) {
            log.debug("当前无激活的 SKILL");
            return false;
        }

        log.info("检测到激活的 SKILLS，准备注入主内容: skills={}", activeSkills.keySet());

        prompt.append("\n\n## 当前专业领域知识 (Active Skills)\n\n");
        prompt.append("以下是当前激活的专业领域知识，请根据这些知识回答用户问题：\n\n");

        int skillIndex = 1;
        for (Map.Entry<String, List<String>> entry : activeSkills.entrySet()) {
            String skillName = entry.getKey();
            List<String> references = entry.getValue();

            try {
                log.info("注入 SKILL 主内容: skillName={}", skillName);

                SkillDetailResponse skill = skillManager.getSkillDetail(skillName, references);

                if (skill != null) {
                    prompt.append("### ").append(skillIndex).append(". ").append(skillName).append("\n\n");

                    String skillContent = skill.getContent();
                    if (skillContent != null && !skillContent.isEmpty()) {
                        prompt.append(skillContent).append("\n\n");
                        log.info("成功注入 SKILL 主内容: skillName={}, content length={}",
                                skillName, skillContent.length());
                    } else {
                        log.warn("SKILL 主内容为空: skillName={}", skillName);
                    }

                    if (skillIndex < activeSkills.size()) {
                        prompt.append("---\n\n");
                    }
                    skillIndex++;
                } else {
                    log.warn("获取 SKILL 详情失败，返回 null: skillName={}", skillName);
                }
            } catch (Exception e) {
                log.error("加载 SKILL 主内容失败: skillName={}, error={}",
                        skillName, e.getMessage(), e);
            }
        }
        return true;
    }

    /**
     * 注入当前激活的 SKILL References 内容
     *
     * <p>对应缓存标记3：同 SKILL + 同 refs 会话共享</p>
     *
     * @param prompt  Prompt 构建器
     * @param context Agent 上下文
     * @return true 表示有 References 内容写入
     */
    private boolean appendSkillsReferences(StringBuilder prompt, AgentContext context) {
        Map<String, List<String>> activeSkills = context.getActiveSkills();

        if (activeSkills == null || activeSkills.isEmpty()) {
            return false;
        }

        boolean hasAnyRefs = false;

        for (Map.Entry<String, List<String>> entry : activeSkills.entrySet()) {
            String skillName = entry.getKey();
            List<String> references = entry.getValue();

            try {
                SkillDetailResponse skill = skillManager.getSkillDetail(skillName, references);

                if (skill != null && skill.getReferences() != null && !skill.getReferences().isEmpty()) {
                    if (!hasAnyRefs) {
                        prompt.append("\n\n#### 参考资料 (References)\n\n");
                        hasAnyRefs = true;
                    }

                    for (int i = 0; i < skill.getReferences().size(); i++) {
                        var ref = skill.getReferences().get(i);

                        prompt.append("**").append(i + 1).append(". ")
                              .append(ref.getRefName() != null ? ref.getRefName() : "Reference")
                              .append("**\n\n");

                        if (ref.getRefDesc() != null && !ref.getRefDesc().isEmpty()) {
                            prompt.append("*描述*: ").append(ref.getRefDesc()).append("\n\n");
                        }

                        if (ref.getContent() != null && !ref.getContent().isEmpty()) {
                            prompt.append(ref.getContent()).append("\n\n");
                        }
                    }

                    log.info("成功注入 SKILL References: skillName={}, reference count={}",
                            skillName, skill.getReferences().size());
                }
            } catch (Exception e) {
                log.error("加载 SKILL References 失败: skillName={}, error={}",
                        skillName, e.getMessage(), e);
            }
        }

        log.info("完成注入所有激活的 SKILLS: total={}", activeSkills.size());
        return hasAnyRefs;
    }

    /**
     * 追加用户登录状态信息
     *
     * <p>将用户登录状态追加到 Prompt 末尾，而不是通过占位符替换</p>
     * <p>这样可以提高 LLM 缓存的命中率，因为前面的静态内容可以被缓存</p>
     *
     * @param prompt  Prompt 构建器
     * @param context Agent 上下文
     */
    private void appendDynamicPrompt(StringBuilder prompt, AgentContext context) {
        String dynamicPrompt = promptLoader.getDynamicPrompt();
        if (StringUtils.isNotBlank(dynamicPrompt)) {
            prompt.append(dynamicPrompt);
        }
    }

}

package cn.caijiajia.textengine.agent.cs.agent.prompt;

import cn.caijiajia.textengine.agent.cs.agent.context.AgentContext;
import cn.caijiajia.textengine.agent.cs.agent.context.AgentLevel;
import cn.caijiajia.textengine.agent.cs.skill.SkillManager;
import cn.caijiajia.textengine.feignclient.kbcore.dto.ReferenceDetail;
import cn.caijiajia.textengine.feignclient.kbcore.dto.SkillDetailResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * PromptBuilder 单元测试
 *
 * @author zhangshixi + claude
 * @since 2026-03-09
 */
class PromptBuilderTest {

    private PromptLoader promptLoader;
    private SkillManager skillManager;
    private PromptBuilder promptBuilder;
    private AgentContext context;

    @BeforeEach
    void setUp() {
        promptLoader = Mockito.mock(PromptLoader.class);
        skillManager = Mockito.mock(SkillManager.class);
        promptBuilder = new PromptBuilder(promptLoader, skillManager);

        context = new AgentContext();
        context.setSessionId("test-session-123");
        context.setUserId("test-user-456");
        context.setMessageId("test-message-789");
        context.setLevel(AgentLevel.L1);
    }

    @Test
    void testUserLoginStatus_WithValidUserId() {
        // Given
        String mockPrompt = "# Agent人设\n你是还呗智能客服小还";

        when(promptLoader.getSystemPrompt(AgentLevel.L1)).thenReturn(mockPrompt);
        when(skillManager.listSkills(any())).thenReturn(Collections.emptyList());

        // When
        String systemPrompt = promptBuilder.buildSystemPrompt(context);

        // Then
        assertThat(systemPrompt).contains("Agent人设");
        assertThat(systemPrompt).contains("## 当前用户状态");
        assertThat(systemPrompt).contains("**登录状态**: 已登录");
    }

    @Test
    void testUserLoginStatus_WithNullUserId() {
        // Given
        context.setUserId(null);

        String mockPrompt = "# Agent人设\n你是还呗智能客服小还";

        when(promptLoader.getSystemPrompt(AgentLevel.L1)).thenReturn(mockPrompt);
        when(skillManager.listSkills(any())).thenReturn(Collections.emptyList());

        // When
        String systemPrompt = promptBuilder.buildSystemPrompt(context);

        // Then
        assertThat(systemPrompt).contains("Agent人设");
        assertThat(systemPrompt).contains("## 当前用户状态");
        assertThat(systemPrompt).contains("**登录状态**: 未登录");
    }

    @Test
    void testUserLoginStatus_WithEmptyUserId() {
        // Given
        context.setUserId("");

        String mockPrompt = "# Agent人设\n你是还呗智能客服小还";

        when(promptLoader.getSystemPrompt(AgentLevel.L1)).thenReturn(mockPrompt);
        when(skillManager.listSkills(any())).thenReturn(Collections.emptyList());

        // When
        String systemPrompt = promptBuilder.buildSystemPrompt(context);

        // Then
        assertThat(systemPrompt).contains("Agent人设");
        assertThat(systemPrompt).contains("## 当前用户状态");
        assertThat(systemPrompt).contains("**登录状态**: 未登录");
    }

    @Test
    void testPromptStructure_LoginStatusAtEnd() {
        // Given
        String mockPrompt = "# Agent人设\n你是还呗智能客服小还\n\n# Agent职责\n处理用户问题";

        when(promptLoader.getSystemPrompt(AgentLevel.L1)).thenReturn(mockPrompt);
        when(skillManager.listSkills(any())).thenReturn(Collections.emptyList());

        // When
        String systemPrompt = promptBuilder.buildSystemPrompt(context);

        // Then - 验证登录状态在最后
        int basePromptIndex = systemPrompt.indexOf("Agent人设");
        int loginStatusIndex = systemPrompt.indexOf("## 当前用户状态");

        assertThat(basePromptIndex).isGreaterThanOrEqualTo(0);
        assertThat(loginStatusIndex).isGreaterThan(basePromptIndex);
        assertThat(systemPrompt).endsWith("**登录状态**: 已登录\n");
    }

    // ========== CACHE_BREAK 相关测试 ==========

    @Test
    void testCacheBreak_NoActiveSkills_OnlyOneMarker() {
        // Given - 无激活的 SKILL
        String mockPrompt = "# Base Prompt";

        when(promptLoader.getSystemPrompt(AgentLevel.L1)).thenReturn(mockPrompt);
        when(skillManager.listSkills(any())).thenReturn(Collections.emptyList());

        // When
        String systemPrompt = promptBuilder.buildSystemPrompt(context);

        // Then - 只有标记1（基础prompt + skills metadata 后面）
        int cacheBreakCount = countOccurrences(systemPrompt, PromptBuilder.CACHE_BREAK);
        assertThat(cacheBreakCount).isEqualTo(1);
    }

    @Test
    void testCacheBreak_WithActiveSkillsNoRefs_TwoMarkers() {
        // Given - 有激活的 SKILL 但无 References
        String mockPrompt = "# Base Prompt";
        Map<String, List<String>> activeSkills = new HashMap<>();
        activeSkills.put("退款流程", List.of());
        context.setActiveSkills(activeSkills);

        when(promptLoader.getSystemPrompt(AgentLevel.L1)).thenReturn(mockPrompt);
        when(skillManager.listSkills(any())).thenReturn(Collections.emptyList());

        SkillDetailResponse skillDetail = new SkillDetailResponse();
        skillDetail.setSkillName("退款流程");
        skillDetail.setContent("退款流程知识内容");
        skillDetail.setReferences(null);
        when(skillManager.getSkillDetail(eq("退款流程"), anyList())).thenReturn(skillDetail);

        // When
        String systemPrompt = promptBuilder.buildSystemPrompt(context);

        // Then - 标记1 + 标记2（skill content 后面），无标记3
        int cacheBreakCount = countOccurrences(systemPrompt, PromptBuilder.CACHE_BREAK);
        assertThat(cacheBreakCount).isEqualTo(2);
        assertThat(systemPrompt).contains("退款流程知识内容");
    }

    @Test
    void testCacheBreak_WithActiveSkillsAndRefs_ThreeMarkers() {
        // Given - 有激活的 SKILL 且有 References
        String mockPrompt = "# Base Prompt";
        Map<String, List<String>> activeSkills = new HashMap<>();
        activeSkills.put("退款流程", List.of("ref1"));
        context.setActiveSkills(activeSkills);

        when(promptLoader.getSystemPrompt(AgentLevel.L1)).thenReturn(mockPrompt);
        when(skillManager.listSkills(any())).thenReturn(Collections.emptyList());

        ReferenceDetail ref = new ReferenceDetail();
        ref.setRefName("ref1");
        ref.setRefDesc("参考文档1");
        ref.setContent("参考内容1");

        SkillDetailResponse skillDetail = new SkillDetailResponse();
        skillDetail.setSkillName("退款流程");
        skillDetail.setContent("退款流程知识内容");
        skillDetail.setReferences(List.of(ref));
        when(skillManager.getSkillDetail(eq("退款流程"), anyList())).thenReturn(skillDetail);

        // When
        String systemPrompt = promptBuilder.buildSystemPrompt(context);

        // Then - 标记1 + 标记2 + 标记3
        int cacheBreakCount = countOccurrences(systemPrompt, PromptBuilder.CACHE_BREAK);
        assertThat(cacheBreakCount).isEqualTo(3);
        assertThat(systemPrompt).contains("退款流程知识内容");
        assertThat(systemPrompt).contains("参考内容1");
    }

    @Test
    void testCacheBreakConstant() {
        // 验证 CACHE_BREAK 常量的格式
        assertThat(PromptBuilder.CACHE_BREAK).isEqualTo("\n<!-- CACHE_BREAK -->\n");
    }

    /**
     * 统计子串在字符串中出现的次数
     */
    private int countOccurrences(String str, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }
}

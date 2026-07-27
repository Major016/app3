package cn.caijiajia.textengine.agent.cs.agent.context;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Agent 上下文持有者
 *
 * <p>使用 ThreadLocal 在工具执行期间传递 AgentContext，避免在工具方法签名中传递复杂对象</p>
 *
 * <p>使用场景：</p>
 * <ul>
 *   <li>在 executeTools() 开始时设置上下文</li>
 *   <li>在工具方法中通过 get() 获取上下文</li>
 *   <li>在 executeTools() 结束时清理上下文</li>
 * </ul>
 *
 * <p>注意事项：</p>
 * <ul>
 *   <li>必须在 finally 块中调用 clear() 避免内存泄漏</li>
 *   <li>仅在工具执行期间有效</li>
 *   <li>不要在异步任务中使用（ThreadLocal 不会传递到子线程）</li>
 * </ul>
 *
 * @author zhangshixi + claude
 * @since 2026-03-07
 */
public class AgentContextHolder {

    private static final ThreadLocal<AgentContext> CONTEXT_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前线程的 Agent 上下文
     *
     * @param context Agent 上下文
     */
    public static void set(AgentContext context) {
        CONTEXT_HOLDER.set(context);
    }

    /**
     * 获取当前线程的 Agent 上下文
     *
     * @return Agent 上下文，如果未设置则返回 null
     */
    public static AgentContext get() {
        return CONTEXT_HOLDER.get();
    }

    /**
     * 清理当前线程的 Agent 上下文
     *
     * <p>必须在工具执行完成后调用，避免内存泄漏</p>
     */
    public static void clear() {
        CONTEXT_HOLDER.remove();
    }

    /**
     * 获取当前会话 ID
     *
     * @return 会话 ID，如果上下文未设置则返回 null
     */
    public static String getSessionId() {
        AgentContext context = get();
        return context != null ? context.getSessionId() : null;
    }

    /**
     * 获取当前激活的 SKILLS
     *
     * @return SKILLS 集合，如果上下文未设置或未加载 SKILLS 则返回空 Map
     */
    public static Map<String, List<String>> getActiveSkills() {
        AgentContext context = get();
        return context != null && context.getActiveSkills() != null
                ? context.getActiveSkills()
                : new HashMap<>();
    }
}

package cn.caijiajia.textengine.chat.graph.common.constant;

/**
 * Redis Key 前缀常量。
 * <p>
 * 所有 Redis Key 前缀统一在此管理，格式 {@code te:*:*:}。
 * 禁止在业务类中 private static final 定义 Redis Key。
 *
 * @author AI
 * @date 2026-05-09
 */
public final class RedisConstants {

    /** 流程实例缓存 Key 前缀 */
    public static final String FLOW_INSTANCE_KEY_PREFIX = "te:flow:inst:";

    /** 执行帧栈缓存 Key 前缀 */
    public static final String FLOW_FRAME_KEY_PREFIX = "te:flow:frame:";

    /** 灰度计数缓存 Key 前缀 */
    public static final String GRAY_COUNT_KEY_PREFIX = "te:gray:count:";

    /** 节点执行状态缓存 Key 前缀 */
    public static final String FLOW_NODE_STATE_KEY_PREFIX = "te:flow:nodeState:";

    /**
     * 私有构造方法，防止实例化常量类。
     */
    private RedisConstants() {
    }
}

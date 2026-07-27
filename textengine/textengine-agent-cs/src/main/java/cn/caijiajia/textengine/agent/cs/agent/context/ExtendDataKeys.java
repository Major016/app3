package cn.caijiajia.textengine.agent.cs.agent.context;

/**
 * FlowResult 扩展字段 Key 常量
 *
 * <p>定义 FlowResult.extendData 中使用的标准字段名</p>
 *
 * @author zhangshixi + claude
 * @since 2026-03-10
 */
public class ExtendDataKeys {

    /**
     * 执行状态
     * <p>值为 ExitType 枚举的名称，如: FINAL_ANSWER, UPGRADE_TO_L2, TO_HUMAN, OUT_OF_SCOPE</p>
     */
    public static final String EXEC_STATUS = "exec_status";

    /**
     * 私有构造函数，防止实例化
     */
    private ExtendDataKeys() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}

package cn.caijiajia.textengine.chat.graph.engine.node.config;

/**
 * 支持节点内多轮停留次数限制的节点配置。
 * <p>
 * 节点实例记录服务通过该接口读取最大停留次数，避免为每个多轮节点追加类型分支。
 *
 * @author AI
 * @since 2026-05-20
 */
public interface StayCountLimitedNodeConfig {

    /**
     * 获取节点允许的最大停留次数。
     *
     * @return 最大停留次数
     */
    Integer getMaxStayCount();
}

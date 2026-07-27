package cn.caijiajia.textengine.chat.graph.config.configbean;

import cn.caijiajia.textengine.chat.graph.common.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程日志配置。
 *
 * @author AI
 * @since 2026-05-20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FlowLogConfig {

    /** 节点实例日志单次批量入库数量 */
    @Builder.Default
    private Integer batchSize = Constants.DEFAULT_FLOW_LOG_BATCH_SIZE;
}

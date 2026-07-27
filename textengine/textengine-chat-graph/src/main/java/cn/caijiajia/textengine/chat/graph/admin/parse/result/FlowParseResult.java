package cn.caijiajia.textengine.chat.graph.admin.parse.result;

import cn.caijiajia.textengine.chat.graph.admin.parse.model.FlowStatistics;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.ReferenceVisitor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * 流程解析结果数据。
 * <p>
 * 包含解析后生成的流程定义JSON、统计数据和引用关系。
 * <p>
 * 配合 {@link ParseResult} 使用：{@code ParseResult<FlowParseResult>}
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Getter
@Builder
public class FlowParseResult {

    /** JSON格式的流程定义内容 */
    private final String definitionContent;

    /** 统计数据 */
    private final FlowStatistics flowStatistics;

    /** 引用关系列表 */
    private final List<ReferenceVisitor.ReferenceInfo> references;
}

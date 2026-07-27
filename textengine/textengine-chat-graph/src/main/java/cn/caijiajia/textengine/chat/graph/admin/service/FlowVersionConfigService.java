package cn.caijiajia.textengine.chat.graph.admin.service;

import cn.caijiajia.textengine.chat.graph.admin.service.visitor.ReferenceVisitor;

import java.util.List;
import java.util.Map;

/**
 * 流程版本配置服务。
 * <p>
 * 负责流程版本配置的解析、校验、JSON构建、统计收集和引用关系管理。
 * 将配置处理相关的逻辑从版本命令服务中抽离，保持职责单一。
 *
 * @author wuyongle
 * @date 2026-05-13
 */
public interface FlowVersionConfigService {

    /**
     * 解析配置结果。
     * <p>
     * 包含解析后生成的所有数据。
     */
    class ParseResult {
        /** JSON格式的流程定义内容 */
        private final String definitionContent;

        /** 统计数据列表 */
        private final List<Map<String, Object>> statistics;

        /** 引用关系列表 */
        private final List<ReferenceVisitor.ReferenceInfo> references;

        /**
         * 构造函数。
         *
         * @param definitionContent JSON格式的流程定义内容
         * @param statistics        统计数据列表
         * @param references        引用关系列表
         */
        public ParseResult(String definitionContent,
                           List<Map<String, Object>> statistics,
                           List<ReferenceVisitor.ReferenceInfo> references) {
            this.definitionContent = definitionContent;
            this.statistics = statistics;
            this.references = references;
        }

        /**
         * 获取JSON格式的流程定义内容。
         *
         * @return 流程定义内容
         */
        public String getDefinitionContent() {
            return definitionContent;
        }

        /**
         * 获取统计数据列表。
         *
         * @return 统计数据列表
         */
        public List<Map<String, Object>> getStatistics() {
            return statistics;
        }

        /**
         * 获取引用关系列表。
         *
         * @return 引用关系列表
         */
        public List<ReferenceVisitor.ReferenceInfo> getReferences() {
            return references;
        }
    }

    /**
     * 解析YAML配置并保存相关数据。
     * <p>
     * 执行以下操作：
     * <ol>
     *   <li>解析YAML，构建JSON定义</li>
     *   <li>收集统计信息</li>
     *   <li>收集引用关系</li>
     *   <li>删除旧的统计数据和引用数据</li>
     *   <li>保存新的统计数据和引用数据</li>
     * </ol>
     *
     * @param tenantCode  租户编码
     * @param flowCode    流程编码
     * @param version     版本号
     * @param configContent YAML配置内容
     * @param operator    操作人
     * @return 解析结果
     * @throws cn.caijiajia.textengine.chat.graph.admin.exp.CsFlowBizException 校验失败时抛出
     */
    ParseResult parseAndSaveConfig(String tenantCode, String flowCode, Integer version,
                                   String configContent, String operator);

    /**
     * 清理版本的统计数据和引用数据。
     *
     * @param tenantCode 租户编码
     * @param flowCode   流程编码
     * @param version    版本号
     */
    void clearConfigData(String tenantCode, String flowCode, Integer version);
}

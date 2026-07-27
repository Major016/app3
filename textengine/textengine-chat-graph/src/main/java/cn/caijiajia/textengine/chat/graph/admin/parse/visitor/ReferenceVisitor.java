package cn.caijiajia.textengine.chat.graph.admin.parse.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.CallApiNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.SubFlowNode;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowReferenceType;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VendorParamDefinition;

import java.util.ArrayList;
import java.util.List;

/**
 * 引用关系收集访问者。
 * <p>
 * 在 Walker 遍历 YAML 时收集流程引用关系：
 * <ul>
 *   <li>API: callApi 节点的 service 引用</li>
 *   <li>SUB_FLOW: subFlow 节点的 subFlowCode 引用</li>
 * </ul>
 * <p>
 * 收集的引用关系用于写入 flow_reference 表。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
public class ReferenceVisitor implements FlowDefinitionVisitor {

    /** 引用关系列表 */
    private final List<ReferenceInfo> references = new ArrayList<>();

    @Override
    public void enterFlow(FlowDefinition definition) {
        // 重置引用关系列表
        references.clear();
    }

    @Override
    public void visitVendorParam(VendorParamDefinition param) {
        // vendorParam 不产生引用关系
    }

    @Override
    public void enterNode(FlowNode node) {
        // 使用双分派，具体逻辑在 visitCallApiNode 和 visitSubFlowNode 中
    }

    @Override
    public void visitEdge(FlowEdge edge, FlowNode sourceNode) {
        // 边不产生引用关系
    }

    @Override
    public void exitNode(FlowNode node) {
        // 无操作
    }

    @Override
    public void exitFlow(FlowDefinition definition) {
        // 完成收集
    }

    // ======================== 节点特化回调 ========================

    @Override
    public void visitCallApiNode(CallApiNode node) {
        String service = node.getService();
        if (service != null && !service.isEmpty()) {
            references.add(new ReferenceInfo(
                    FlowReferenceType.API.getCode(),
                    service,
                    node.getCode()));
        }
    }

    @Override
    public void visitSubFlowNode(SubFlowNode node) {
        String subFlowCode = node.getSubFlowCode();
        if (subFlowCode != null && !subFlowCode.isEmpty()) {
            references.add(new ReferenceInfo(
                    FlowReferenceType.SUB_FLOW.getCode(),
                    subFlowCode,
                    node.getCode()));
        }
    }

    // ======================== 结果获取方法 ========================

    /**
     * 获取所有引用关系。
     *
     * @return 引用关系列表
     */
    public List<ReferenceInfo> getReferences() {
        return new ArrayList<>(references);
    }

    /**
     * 获取 API 引用列表。
     *
     * @return API 引用列表
     */
    public List<ReferenceInfo> getApiReferences() {
        List<ReferenceInfo> apiRefs = new ArrayList<>();
        for (ReferenceInfo ref : references) {
            if (FlowReferenceType.API.getCode().equals(ref.getRefType())) {
                apiRefs.add(ref);
            }
        }
        return apiRefs;
    }

    /**
     * 获取子流程引用列表。
     *
     * @return 子流程引用列表
     */
    public List<ReferenceInfo> getSubFlowReferences() {
        List<ReferenceInfo> subFlowRefs = new ArrayList<>();
        for (ReferenceInfo ref : references) {
            if (FlowReferenceType.SUB_FLOW.getCode().equals(ref.getRefType())) {
                subFlowRefs.add(ref);
            }
        }
        return subFlowRefs;
    }

    /**
     * 获取被引用的 API 服务编码集合。
     *
     * @return API 服务编码集合
     */
    public List<String> getReferencedApiServices() {
        List<String> services = new ArrayList<>();
        for (ReferenceInfo ref : references) {
            if (FlowReferenceType.API.getCode().equals(ref.getRefType())) {
                if (!services.contains(ref.getTargetCode())) {
                    services.add(ref.getTargetCode());
                }
            }
        }
        return services;
    }

    /**
     * 获取被引用的子流程编码集合。
     *
     * @return 子流程编码集合
     */
    public List<String> getReferencedSubFlows() {
        List<String> subFlows = new ArrayList<>();
        for (ReferenceInfo ref : references) {
            if (FlowReferenceType.SUB_FLOW.getCode().equals(ref.getRefType())) {
                if (!subFlows.contains(ref.getTargetCode())) {
                    subFlows.add(ref.getTargetCode());
                }
            }
        }
        return subFlows;
    }

    // ==================== 引用信息内部类 ====================

    /**
     * 引用关系信息。
     */
    public static class ReferenceInfo {

        /** 引用类型: API 或 SUB_FLOW */
        private String refType;

        /** 被引用对象编码 */
        private String targetCode;

        /** 引用发生的节点编码 */
        private String nodeCode;

        /**
         * 默认构造函数。
         */
        public ReferenceInfo() {
        }

        /**
         * 全参构造函数。
         *
         * @param refType    引用类型
         * @param targetCode 被引用对象编码
         * @param nodeCode   引用发生的节点编码
         */
        public ReferenceInfo(String refType, String targetCode, String nodeCode) {
            this.refType = refType;
            this.targetCode = targetCode;
            this.nodeCode = nodeCode;
        }

        public String getRefType() {
            return refType;
        }

        public void setRefType(String refType) {
            this.refType = refType;
        }

        public String getTargetCode() {
            return targetCode;
        }

        public void setTargetCode(String targetCode) {
            this.targetCode = targetCode;
        }

        public String getNodeCode() {
            return nodeCode;
        }

        public void setNodeCode(String nodeCode) {
            this.nodeCode = nodeCode;
        }

        @Override
        public String toString() {
            return "ReferenceInfo{" +
                    "refType='" + refType + '\'' +
                    ", targetCode='" + targetCode + '\'' +
                    ", nodeCode='" + nodeCode + '\'' +
                    '}';
        }
    }
}

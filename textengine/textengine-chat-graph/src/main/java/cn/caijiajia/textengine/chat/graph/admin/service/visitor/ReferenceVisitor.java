package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowReferenceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 引用关系收集访问者。
 * <p>
 * 在Walker遍历YAML时收集流程引用关系：
 * <ul>
 *   <li>API: callApi节点的service引用</li>
 *   <li>SUB_FLOW: subFlow节点的subFlowCode引用</li>
 * </ul>
 * <p>
 * 收集的引用关系用于写入 flow_reference 表。
 *
 * @author wuyongle
 * @date 2026-05-12
 */
public class ReferenceVisitor implements FlowDefinitionVisitor {

    /** 引用关系列表 */
    private List<ReferenceInfo> references = new ArrayList<>();

    /** 当前处理的节点编码 */
    private String currentNodeCode;

    /** 当前处理的节点类型 */
    private String currentNodeType;

    @Override
    public void enterFlow() {
        // 重置引用关系列表
        references = new ArrayList<>();
    }

    @Override
    public void visitVendorParam(String name, String desc, String type) {
        // vendorParam 不产生引用关系
    }

    @Override
    public void enterNode(String nodeType, String code, String name, Map<String, Object> props) {
        this.currentNodeCode = code;
        this.currentNodeType = nodeType;

        // 根据节点类型收集引用关系
        switch (nodeType) {
            case "callApi":
                processCallApiNode(code, props);
                break;
            case "subFlow":
                processSubFlowNode(code, props);
                break;
            default:
                // 其他节点类型不产生引用关系
                break;
        }
    }

    @Override
    public void visitEdge(String edgeType, String nodeCode, Map<String, Object> props) {
        // 边不产生引用关系
    }

    @Override
    public void exitNode(String nodeType, String code) {
        this.currentNodeCode = null;
        this.currentNodeType = null;
    }

    @Override
    public void exitFlow() {
        // 完成收集，无需额外处理
    }

    // ==================== 节点处理方法 ====================

    /**
     * 处理 callApi 节点，收集 API 服务引用。
     *
     * @param code  节点编码
     * @param props 节点属性
     */
    private void processCallApiNode(String code, Map<String, Object> props) {
        String service = (String) props.get("service");
        if (service == null || service.isEmpty()) {
            return;
        }

        // 创建 API 引用关系
        ReferenceInfo ref = new ReferenceInfo();
        ref.setRefType(FlowReferenceType.API.getCode());
        ref.setTargetCode(service);
        ref.setNodeCode(code);
        references.add(ref);
    }

    /**
     * 处理 subFlow 节点，收集子流程引用。
     *
     * @param code  节点编码
     * @param props 节点属性
     */
    private void processSubFlowNode(String code, Map<String, Object> props) {
        String subFlowCode = (String) props.get("subFlowCode");
        if (subFlowCode == null || subFlowCode.isEmpty()) {
            return;
        }

        // 创建子流程引用关系
        ReferenceInfo ref = new ReferenceInfo();
        ref.setRefType(FlowReferenceType.SUB_FLOW.getCode());
        ref.setTargetCode(subFlowCode);
        ref.setNodeCode(code);
        references.add(ref);
    }

    // ==================== 结果获取方法 ====================

    /**
     * 获取所有引用关系。
     * <p>
     * 返回引用信息列表，每个元素包含 refType、targetCode、nodeCode。
     * sourceCode 和 sourceVersion 需要在保存时由调用方填充。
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
     * <p>
     * 包含引用类型、被引用对象编码、引用发生的节点编码。
     * sourceCode 和 sourceVersion 需要在保存时由调用方填充。
     */
    public static class ReferenceInfo {

        /** 引用类型: API 或 SUB_FLOW */
        private String refType;

        /** 被引用对象编码 */
        private String targetCode;

        /** 引用发生的节点编码 */
        private String nodeCode;

        /**
         * 获取引用类型。
         *
         * @return 引用类型
         */
        public String getRefType() {
            return refType;
        }

        /**
         * 设置引用类型。
         *
         * @param refType 引用类型
         */
        public void setRefType(String refType) {
            this.refType = refType;
        }

        /**
         * 获取被引用对象编码。
         *
         * @return 被引用对象编码
         */
        public String getTargetCode() {
            return targetCode;
        }

        /**
         * 设置被引用对象编码。
         *
         * @param targetCode 被引用对象编码
         */
        public void setTargetCode(String targetCode) {
            this.targetCode = targetCode;
        }

        /**
         * 获取引用发生的节点编码。
         *
         * @return 节点编码
         */
        public String getNodeCode() {
            return nodeCode;
        }

        /**
         * 设置引用发生的节点编码。
         *
         * @param nodeCode 节点编码
         */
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

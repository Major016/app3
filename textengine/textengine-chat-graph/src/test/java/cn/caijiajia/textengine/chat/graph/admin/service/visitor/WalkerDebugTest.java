package cn.caijiajia.textengine.chat.graph.admin.service.visitor;

import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.FlowYamlConstructor;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.FlowEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.model.VendorParamDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.FlowDefinitionVisitor;
import org.yaml.snakeyaml.Yaml;

import java.util.ArrayList;
import java.util.List;

/**
 * 测试Parser解析。
 */
public class WalkerDebugTest {

    public static void main(String[] args) {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start\n" +
                "    name: 入口\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: next\n";

        List<String> calls = new ArrayList<>();
        FlowDefinitionVisitor visitor = new TestVisitor(calls);

        // 使用 FlowYamlConstructor 解析并遍历
        FlowDefinition definition = parseAndWalk(yaml, visitor);

        System.out.println("Calls: " + calls);
    }

    /**
     * 解析 YAML 并遍历 Visitor。
     * <p>
     * 无论校验是否通过，都遍历 visitor。
     *
     * @param yaml     YAML 字符串
     * @param visitors Visitor 数组
     * @return 解析后的 FlowDefinition
     */
    private static FlowDefinition parseAndWalk(String yaml, FlowDefinitionVisitor... visitors) {
        FlowYamlConstructor constructor = new FlowYamlConstructor(FlowDefinition.class);
        Yaml yamlParser = new Yaml(constructor);
        FlowDefinition definition = yamlParser.loadAs(yaml, FlowDefinition.class);
        if (definition == null) {
            definition = new FlowDefinition();
        }

        // 无论校验是否通过，都遍历 visitor
        definition.accept(visitors);

        return definition;
    }

    private static class TestVisitor implements FlowDefinitionVisitor {
        private final List<String> calls;

        public TestVisitor(List<String> calls) {
            this.calls = calls;
        }

        @Override
        public void enterFlow(FlowDefinition definition) {
            calls.add("enterFlow");
        }

        @Override
        public void visitVendorParam(VendorParamDefinition param) {
            calls.add("visitVendorParam:" + param.getName() + ":" + param.getDesc() + ":" + param.getType());
        }

        @Override
        public void enterNode(FlowNode node) {
            calls.add("enterNode:" + node.getNodeType().getCode() + ":" + node.getCode() + ":" + node.getName());
        }

        @Override
        public void visitEdge(FlowEdge edge, FlowNode sourceNode) {
            calls.add("visitEdge:" + edge.getEdgeType().getCode() + ":" + sourceNode.getCode());
        }

        @Override
        public void exitNode(FlowNode node) {
            calls.add("exitNode:" + node.getCode());
        }

        @Override
        public void exitFlow(FlowDefinition definition) {
            calls.add("exitFlow");
        }
    }
}

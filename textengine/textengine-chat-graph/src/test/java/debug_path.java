import cn.caijiajia.textengine.chat.graph.admin.parse.FlowDefinition;
import cn.caijiajia.textengine.chat.graph.admin.parse.FlowYamlConstructor;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import org.yaml.snakeyaml.Yaml;
import java.util.*;

public class debug_path {
    public static void main(String[] args) {
        String yaml = "nodes:\n" +
                "  - !<start>\n" +
                "    code: start1\n" +
                "    name: 入口1\n" +
                "    edges:\n" +
                "      - !<direct>\n" +
                "        to: end\n" +
                "  - !<start>\n" +
                "    code: start2\n" +
                "    name: 入口2\n" +
                "  - !<return>\n" +
                "    code: end\n" +
                "    name: 结束\n";
        
        FlowYamlConstructor constructor = new FlowYamlConstructor(FlowDefinition.class);
        Yaml yamlParser = new Yaml(constructor);
        FlowDefinition definition = yamlParser.loadAs(yaml, FlowDefinition.class);
        if (definition == null) {
            definition = new FlowDefinition();
        }
        List<ValidationError> errors = new ArrayList<>();
        errors.addAll(constructor.getErrors());
        errors.addAll(definition.validateProps());
        
        for (ValidationError e : errors) {
            System.out.println("Error: " + e.getMessage());
            System.out.println("Path: [" + e.getPath() + "]");
            System.out.println();
        }
    }
}

package cn.caijiajia.textengine.chat.graph.admin.parse;

import cn.caijiajia.textengine.chat.graph.admin.parse.edge.ConditionEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.DirectEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.edge.UserSayEdge;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.FlowParseResult;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ParseResult;
import cn.caijiajia.textengine.chat.graph.admin.parse.result.ValidationError;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.CallApiNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.EscalateNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.FillSlotNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.JudgementNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.ReplyNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.ReturnNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.StartNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.SubFlowNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.node.TransferToHumanNode;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.JsonBuildingVisitor;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.ReferenceVisitor;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.StatisticVisitor;
import cn.caijiajia.textengine.chat.graph.admin.parse.visitor.ReferenceValidator;
import cn.caijiajia.textengine.chat.graph.dao.mapper.ApiServiceMapper;
import cn.caijiajia.textengine.chat.graph.dao.mapper.FlowMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.TypeDescription;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.Mark;
import org.yaml.snakeyaml.error.MarkedYAMLException;
import org.yaml.snakeyaml.error.YAMLException;

import org.springframework.beans.factory.ObjectProvider;
import java.util.ArrayList;
import java.util.List;

/**
 * 流程定义解析器。
 * <p>
 * 使用 SnakeYAML TypeDescription 自动将自定义标签映射到对应子类。
 * <p>
 * 解析流程：
 * <ol>
 *   <li>YAML 解析：使用 TypeDescription 自动将 !<start> 等标签映射到对应 Java 类</li>
 *   <li>类型转换错误收集：通过 TolerantConstructor 捕获类型不匹配错误</li>
 *   <li>业务校验：调用 FlowDefinition.validateProps() 执行基础校验</li>
 *   <li>引用完整性校验：通过 ReferenceValidator 校验 API 服务、子流程引用</li>
 *   <li>Visitor 遍历：回调所有注册的 Visitor</li>
 * </ol>
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Component
@Slf4j
public class FlowDefinitionParser {

    @Autowired
    private FlowMapper flowMapper;

    @Autowired
    private ApiServiceMapper apiServiceMapper;

    // ======================== 高级方法 ========================

    /**
     * 解析 YAML 并返回完整结果。
     * <p>
     * 内部自动创建并执行 JsonBuildingVisitor、StatisticVisitor、ReferenceVisitor、ReferenceValidator。
     *
     * @param flowCode  流程编码
     * @param yamlText  YAML 配置文本
     * @return 解析结果，包含 definitionContent、flowStatistics、references
     */
    public ParseResult<FlowParseResult> parse(String flowCode, String yamlText) {
        // 解析（构造器会捕获异常，不抛出）
        FlowYamlConstructor constructor = new FlowYamlConstructor(FlowDefinition.class);
        FlowDefinition definition = null;

        Yaml yaml = new Yaml(constructor);

        try {
            definition = yaml.loadAs(yamlText, FlowDefinition.class);
        } catch (YAMLException e) {
            log.warn("flow yaml解析异常", e);
            // 只有严重的 YAML 语法错误才会到这里
            return ParseResult.failure(List.of(
                    ValidationError.error(extractLocation(e), e.getMessage())
            ));
        }

        if (!constructor.getErrors().isEmpty()) {
            return ParseResult.failure(constructor.getErrors());
        }

        if (definition == null) {
            definition = new FlowDefinition();
        }


        // 合并：解析错误 + 业务校验错误
        List<ValidationError> errors = new ArrayList<>(definition.validateProps());

        // 引用完整性校验（ReferenceValidator）
        ReferenceValidator referenceValidator = new ReferenceValidator(flowMapper, apiServiceMapper);

        definition.accept(referenceValidator);


        List<ValidationError> validationErrors = referenceValidator.getErrors();
        errors.addAll(validationErrors);
        if (!errors.isEmpty()) {
            return ParseResult.failure(errors);
        }

        // Visitor 遍历
        JsonBuildingVisitor jsonVisitor = new JsonBuildingVisitor(flowCode);
        StatisticVisitor statisticVisitor = new StatisticVisitor();
        ReferenceVisitor referenceVisitor = new ReferenceVisitor();

        definition.accept(jsonVisitor, statisticVisitor, referenceVisitor);

        FlowParseResult result = FlowParseResult.builder()
                .definitionContent(jsonVisitor.getDefinitionContent())
                .flowStatistics(statisticVisitor.getFlowStatistics())
                .references(referenceVisitor.getReferences())
                .build();
        return ParseResult.success(result);
    }

    // ======================== 辅助方法 ========================

    /**
     * 提取 YAML 异常的位置信息。
     *
     * @param e YAML 异常
     * @return 位置，如 5
     */
    private int extractLocation(YAMLException e) {
        if (e instanceof MarkedYAMLException) {
            Mark mark = ((MarkedYAMLException) e).getProblemMark();
            if (mark != null) {
                return (mark.getLine() + 1);
            }
        }
        return -1;
    }
}

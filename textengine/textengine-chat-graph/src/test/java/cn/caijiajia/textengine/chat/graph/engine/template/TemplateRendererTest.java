package cn.caijiajia.textengine.chat.graph.engine.template;

import cn.caijiajia.textengine.chat.graph.engine.context.ExecutionFrame;
import cn.caijiajia.textengine.chat.graph.engine.context.VariableContext;
import cn.caijiajia.textengine.chat.graph.engine.variable.VariablePathResolver;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * 模板渲染器单元测试。
 *
 * @author TextEngine
 * @since 1.0
 */
public class TemplateRendererTest {

    /** 模板渲染器。 */
    private final TemplateRenderer templateRenderer = buildTemplateRenderer();

    /**
     * 验证回复模板支持通过 Aviator seq.get 函数读取服务返回列表。
     */
    @Test
    public void renderShouldEvaluateSeqGetExpression() {
        String template = "为您查询到多笔订单：\n"
                + "1. {{seq.get(seq.get(svc.rVasOrderList.output, 0), 'productDisplayName')}}，"
                + "支付金额{{seq.get(seq.get(svc.rVasOrderList.output, 0), 'payAmountStr')}}元\n"
                + "2. {{seq.get(seq.get(svc.rVasOrderList.output, 1), 'productDisplayName')}}，"
                + "支付金额{{seq.get(seq.get(svc.rVasOrderList.output, 1), 'payAmountStr')}}元";

        String result = templateRenderer.render(template, variableContext());

        assertEquals("为您查询到多笔订单：\n"
                + "1. 会员订单，支付金额10.00元\n"
                + "2. 宽带订单，支付金额20.00元", result);
        assertFalse(result.contains("{{seq.get"));
    }

    /**
     * 验证 source.path 变量路径模板可正常渲染。
     */
    @Test
    public void renderShouldKeepSupportingVariablePath() {
        String result = templateRenderer.render("城市：{{slot.city}}", variableContext());

        assertEquals("城市：杭州", result);
    }

    /**
     * 构造模板渲染器。
     *
     * @return 模板渲染器
     */
    private TemplateRenderer buildTemplateRenderer() {
        TemplateRenderer renderer = new TemplateRenderer();
        ReflectionTestUtils.setField(renderer, "variablePathResolver", new VariablePathResolver());
        return renderer;
    }

    /**
     * 构造包含服务返回列表的变量上下文。
     *
     * @return 变量上下文
     */
    private VariableContext variableContext() {
        Map<String, Object> firstOrder = new HashMap<String, Object>();
        firstOrder.put("productDisplayName", "会员订单");
        firstOrder.put("payAmountStr", "10.00");
        Map<String, Object> secondOrder = new HashMap<String, Object>();
        secondOrder.put("productDisplayName", "宽带订单");
        secondOrder.put("payAmountStr", "20.00");
        List<Map<String, Object>> orders = new ArrayList<Map<String, Object>>();
        orders.add(firstOrder);
        orders.add(secondOrder);

        Map<String, Object> serviceResult = new HashMap<String, Object>();
        serviceResult.put("output", orders);
        Map<String, Object> svcVariables = new HashMap<String, Object>();
        svcVariables.put("rVasOrderList", serviceResult);
        Map<String, Object> slotVariables = new HashMap<String, Object>();
        slotVariables.put("city", "杭州");

        ExecutionFrame frame = ExecutionFrame.builder()
                .slotVariables(slotVariables)
                .vendorParams(new HashMap<String, Object>())
                .svcVariables(svcVariables)
                .build();
        ArrayDeque<ExecutionFrame> frameStack = new ArrayDeque<ExecutionFrame>();
        frameStack.addLast(frame);
        return new VariableContext(frameStack);
    }
}

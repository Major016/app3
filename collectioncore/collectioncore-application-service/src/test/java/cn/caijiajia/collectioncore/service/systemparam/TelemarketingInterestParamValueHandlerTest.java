package cn.caijiajia.collectioncore.service.systemparam;

import cn.caijiajia.collectioncore.config.configuration.AiCallTemplateParamsConfig;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.constants.SystemFormulaParamKeys;
import cn.caijiajia.collectioncore.util.SystemParamCalculateUtil;
import cn.caijiajia.collectioncore.domain.bo.ParamExecuteContext;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 电销利息系统参数测试。
 *
 * @author codex
 */
public class TelemarketingInterestParamValueHandlerTest {

    private static final String ORIGINAL_RATE_EXPRESSION = "DXlstrat == nil ? DXrat : DXlstrat == 230000 ? 23.99 : DXlstrat == 350000 ? 35.99 : DXlstrat < 100 ? DXlstrat : nil";
    private static final String TOTAL_INTEREST_CREDIT_EXPRESSION = "credit * (DXrat / 100) / 12 "
            + "* math.pow(1 + (DXrat / 100) / 12, 12) "
            + "/ (math.pow(1 + (DXrat / 100) / 12, 12) - 1) "
            + "* 12 - credit";
    private static final String TOTAL_INTEREST_PRESENT_RATE_1W_EXPRESSION = "10000 * (DXrat / 100) / 12 "
            + "* math.pow(1 + (DXrat / 100) / 12, 12) "
            + "/ (math.pow(1 + (DXrat / 100) / 12, 12) - 1) "
            + "* 12 - 10000";
    private static final String TOTAL_INTEREST_ORIGINAL_RATE_1W_EXPRESSION = "10000 * (original_rate / 100) / 12 "
            + "* math.pow(1 + (original_rate / 100) / 12, 12) "
            + "/ (math.pow(1 + (original_rate / 100) / 12, 12) - 1) "
            + "* 12 - 10000";
    private static final String SUBTRACT_ORIGINAL_1W_EXPRESSION = "total_annual_interest_original_rate_1w "
            + "- total_annual_interest_present_rate_1w";
    private static final String MONTHLY_ORIGINAL_1W_EXPRESSION = "save_annual_interest_over_original_rate_1w / 12";
    private static final String RATE_CUT_EXPRESSION = "DXrat == nil || original_rate == nil ? false : DXrat < original_rate";
    private static final String CREDIT_FORMAT_EXPRESSION = "credit >= 10000 ? math.round(credit / 1000 - 0.5) * 1000 : math.round(credit / 100 - 0.5) * 100";

    @Test
    public void originalRateShouldConvertPreLevel() {
        SystemTypeParamValueService service = buildService();
        Map<String, String> fetchKeys = Collections.singletonMap(SystemFormulaParamKeys.ORIGINAL_RATE, "");

        Map<String, String> outParams = new HashMap<>();
        outParams.put(SystemFormulaParamKeys.CURRENT_RATE, "23.99");
        outParams.put(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, "230000");
        Assert.assertEquals("23.99", service.getValue(fetchKeys, ParamExecuteContext.builder().outParams(outParams).build())
                .get(SystemFormulaParamKeys.ORIGINAL_RATE));

        outParams.put(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, "350000");
        Assert.assertEquals("35.99", service.getValue(fetchKeys, ParamExecuteContext.builder().outParams(outParams).build())
                .get(SystemFormulaParamKeys.ORIGINAL_RATE));

        outParams.put(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, "100000");
        Assert.assertEquals(ErrorResponseConstant.D_999,
                service.getValue(fetchKeys, ParamExecuteContext.builder().outParams(outParams).build())
                        .get(SystemFormulaParamKeys.ORIGINAL_RATE));

        outParams.put(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, ErrorResponseConstant.D_999);
        Assert.assertEquals("23.99", service.getValue(fetchKeys, ParamExecuteContext.builder().outParams(outParams).build())
                .get(SystemFormulaParamKeys.ORIGINAL_RATE));

        outParams.remove(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE);
        Assert.assertEquals("23.99", service.getValue(fetchKeys, ParamExecuteContext.builder().outParams(outParams).build())
                .get(SystemFormulaParamKeys.ORIGINAL_RATE));

        outParams.put(SystemFormulaParamKeys.CURRENT_RATE, ErrorResponseConstant.D_999);
        Assert.assertEquals(ErrorResponseConstant.D_999,
                service.getValue(fetchKeys, ParamExecuteContext.builder().outParams(outParams).build())
                        .get(SystemFormulaParamKeys.ORIGINAL_RATE));
    }

    @Test
    public void serviceShouldCalculateDependenciesWithConfiguredExpressions() {
        SystemTypeParamValueService service = buildService();
        Map<String, String> fetchKeys = new LinkedHashMap<>();
        fetchKeys.put(SystemFormulaParamKeys.SAVE_MONTHLY_INTEREST_OVER_ORIGINAL_RATE_1W, "");

        Map<String, String> outParams = buildSourceParams();
        outParams.put(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, "230000");
        ParamExecuteContext context = ParamExecuteContext.builder()
                .outParams(outParams)
                .build();

        Map<String, String> values = service.getValue(fetchKeys, context);

        Assert.assertEquals(1, values.size());
        Assert.assertTrue(SystemParamCalculateUtil.isValidNumber(
                values.get(SystemFormulaParamKeys.SAVE_MONTHLY_INTEREST_OVER_ORIGINAL_RATE_1W)));
        Assert.assertEquals("23.99", context.getOutParams().get(SystemFormulaParamKeys.ORIGINAL_RATE));
        Assert.assertTrue(context.getOutParams().containsKey(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_ORIGINAL_RATE_1W));
        Assert.assertTrue(context.getOutParams().containsKey(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W));
        Assert.assertTrue(context.getOutParams().containsKey(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_ORIGINAL_RATE_1W));
    }

    @Test
    public void lastAdjustPreRateShouldFallbackToCurrentRate() {
        SystemTypeParamValueService service = buildService();
        Map<String, String> fetchKeys = Collections.singletonMap(SystemFormulaParamKeys.ORIGINAL_RATE, "");

        Map<String, String> outParams = buildSourceParams();
        outParams.remove(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE);
        ParamExecuteContext context = ParamExecuteContext.builder().outParams(outParams).build();

        Map<String, String> values = service.getValue(fetchKeys, context);

        Assert.assertEquals("23.99", values.get(SystemFormulaParamKeys.ORIGINAL_RATE));
        Assert.assertFalse(context.getOutParams().containsKey(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE));

        outParams = buildSourceParams();
        outParams.put(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, ErrorResponseConstant.D_999);
        context = ParamExecuteContext.builder().outParams(outParams).build();

        values = service.getValue(fetchKeys, context);

        Assert.assertEquals("23.99", values.get(SystemFormulaParamKeys.ORIGINAL_RATE));
        Assert.assertEquals(ErrorResponseConstant.D_999, context.getOutParams().get(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE));
    }

    @Test
    public void d999ShouldNotParticipateInFormula() {
        SystemTypeParamValueService service = buildService();
        Map<String, String> fetchKeys = Collections.singletonMap(
                SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_CREDIT, TOTAL_INTEREST_CREDIT_EXPRESSION);

        Map<String, String> outParams = buildSourceParams();
        outParams.put(SystemFormulaParamKeys.AVAILABLE_CREDIT, ErrorResponseConstant.D_999);

        Map<String, String> values = service.getValue(fetchKeys, ParamExecuteContext.builder()
                .outParams(outParams)
                .build());

        Assert.assertEquals(ErrorResponseConstant.D_999,
                values.get(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_CREDIT));
    }

    @Test
    public void nonNumberShouldNotParticipateInFormula() {
        SystemTypeParamValueService service = buildService();
        Map<String, String> fetchKeys = Collections.singletonMap(
                SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W, TOTAL_INTEREST_PRESENT_RATE_1W_EXPRESSION);

        Map<String, String> outParams = buildSourceParams();
        outParams.put(SystemFormulaParamKeys.CURRENT_RATE, "abc");

        Map<String, String> values = service.getValue(fetchKeys, ParamExecuteContext.builder()
                .outParams(outParams)
                .build());

        Assert.assertEquals(ErrorResponseConstant.D_999,
                values.get(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W));
    }

    @Test
    public void sourceDependencyInvalidShouldReturnD999BeforeCalculate() {
        SystemTypeParamValueService service = buildService();

        Map<String, String> outParams = buildSourceParams();
        outParams.remove(SystemFormulaParamKeys.CURRENT_RATE);
        Map<String, String> values = service.getValue(Collections.singletonMap(
                        SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W, TOTAL_INTEREST_PRESENT_RATE_1W_EXPRESSION),
                ParamExecuteContext.builder().outParams(outParams).build());
        Assert.assertEquals(ErrorResponseConstant.D_999,
                values.get(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W));

        outParams = buildSourceParams();
        outParams.put(SystemFormulaParamKeys.AVAILABLE_CREDIT, ErrorResponseConstant.D_999);
        values = service.getValue(Collections.singletonMap(
                        SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_CREDIT, TOTAL_INTEREST_CREDIT_EXPRESSION),
                ParamExecuteContext.builder().outParams(outParams).build());
        Assert.assertEquals(ErrorResponseConstant.D_999,
                values.get(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_CREDIT));
    }

    @Test
    public void amountResultShouldKeepTwoDecimalsWhenScaleConfigured() {
        String interest = SystemParamCalculateUtil.executeExpression(
                "10000 * 0.072 / 12 * math.pow(1 + 0.072 / 12, 12) / (math.pow(1 + 0.072 / 12, 12) - 1) * 12 - 10000",
                Collections.emptyMap(),
                "test",
                2);

        Assert.assertEquals("394.28", interest);
    }

    @Test
    public void nonNumberExpressionShouldReturnOriginalString() {
        Map<String, Object> env = new HashMap<>();
        env.put("DXrat", new BigDecimal("23.99"));
        env.put("DXlstrat", new BigDecimal("35.99"));

        String result = SystemParamCalculateUtil.executeExpression("DXrat < DXlstrat", env, "test");

        Assert.assertEquals("true", result);
    }

    @Test
    public void rateCutShouldReturnFalseWhenRateMissingOrD999() {
        SystemTypeParamValueService service = buildService();
        Map<String, String> fetchKeys = Collections.singletonMap(SystemFormulaParamKeys.RATE_CUT, "");

        Map<String, String> outParams = buildSourceParams();
        Assert.assertEquals("true", service.getValue(fetchKeys, ParamExecuteContext.builder().outParams(outParams).build())
                .get(SystemFormulaParamKeys.RATE_CUT));

        outParams.put(SystemFormulaParamKeys.CURRENT_RATE, "");
        Assert.assertEquals("false", service.getValue(fetchKeys, ParamExecuteContext.builder().outParams(outParams).build())
                .get(SystemFormulaParamKeys.RATE_CUT));

        outParams = buildSourceParams();
        outParams.put(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, ErrorResponseConstant.D_999);
        Assert.assertEquals("false", service.getValue(fetchKeys, ParamExecuteContext.builder().outParams(outParams).build())
                .get(SystemFormulaParamKeys.RATE_CUT));
    }

    @Test
    public void creditFormatShouldRoundDownByBroadcastRule() {
        SystemTypeParamValueService service = buildService();

        Assert.assertEquals("138000", getCreditFormatValue(service, "138353.98"));
        Assert.assertEquals("54000", getCreditFormatValue(service, "54321.09"));
        Assert.assertEquals("8900", getCreditFormatValue(service, "8973.45"));
        Assert.assertEquals("700", getCreditFormatValue(service, "786.33"));
        Assert.assertEquals(ErrorResponseConstant.D_999, getCreditFormatValue(service, ErrorResponseConstant.D_999));
    }

    private SystemTypeParamValueService buildService() {
        SystemTypeParamValueService service = new SystemTypeParamValueService();
        Configs configs = new Configs();
        AiCallTemplateParamsConfig aiCallTemplateParamsConfig = new AiCallTemplateParamsConfig();
        aiCallTemplateParamsConfig.setSystemParamFormulaMap(buildFormulaMap());
        ReflectionTestUtils.setField(configs, "aiCallTemplateParamsConfig", aiCallTemplateParamsConfig);
        SystemFormulaParamValueHandler systemFormulaParamValueHandler = new SystemFormulaParamValueHandler();
        ReflectionTestUtils.setField(systemFormulaParamValueHandler, "configs", configs);
        ReflectionTestUtils.setField(service, "configs", configs);
        ReflectionTestUtils.setField(service, "systemFormulaParamValueHandler", systemFormulaParamValueHandler);
        ReflectionTestUtils.setField(service, "systemTypeParamValueHandlers",
                Collections.singletonList(systemFormulaParamValueHandler));
        service.init();
        return service;
    }

    private Map<String, String> buildSourceParams() {
        Map<String, String> outParams = new HashMap<>();
        outParams.put(SystemFormulaParamKeys.AVAILABLE_CREDIT, "10000");
        outParams.put(SystemFormulaParamKeys.CURRENT_RATE, "23.99");
        outParams.put(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, "350000");
        return outParams;
    }

    private String getCreditFormatValue(SystemTypeParamValueService service, String credit) {
        Map<String, String> outParams = new HashMap<>();
        outParams.put(SystemFormulaParamKeys.AVAILABLE_CREDIT, credit);
        return service.getValue(Collections.singletonMap(SystemFormulaParamKeys.CREDIT_FORMAT, ""),
                        ParamExecuteContext.builder().outParams(outParams).build())
                .get(SystemFormulaParamKeys.CREDIT_FORMAT);
    }

    private Map<String, AiCallTemplateParamsConfig.SystemParamFormulaConfig> buildFormulaMap() {
        Map<String, AiCallTemplateParamsConfig.SystemParamFormulaConfig> formulaMap = new HashMap<>();
        formulaMap.put(SystemFormulaParamKeys.ORIGINAL_RATE,
                formula(ORIGINAL_RATE_EXPRESSION, Collections.emptyList(),
                        asList(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, SystemFormulaParamKeys.CURRENT_RATE),
                        false,
                        2));
        formulaMap.put(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_ORIGINAL_RATE_1W,
                formula(TOTAL_INTEREST_ORIGINAL_RATE_1W_EXPRESSION,
                        Collections.singletonList(SystemFormulaParamKeys.ORIGINAL_RATE),
                        Collections.emptyList(),
                        true,
                        2));
        formulaMap.put(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W,
                formula(TOTAL_INTEREST_PRESENT_RATE_1W_EXPRESSION, Collections.emptyList(),
                        Collections.singletonList(SystemFormulaParamKeys.CURRENT_RATE),
                        true,
                        2));
        formulaMap.put(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_CREDIT,
                formula(TOTAL_INTEREST_CREDIT_EXPRESSION, Collections.emptyList(),
                        asList(SystemFormulaParamKeys.AVAILABLE_CREDIT, SystemFormulaParamKeys.CURRENT_RATE),
                        true,
                        2));
        formulaMap.put(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_ORIGINAL_RATE_1W,
                formula(SUBTRACT_ORIGINAL_1W_EXPRESSION,
                        asList(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_ORIGINAL_RATE_1W,
                                SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W),
                        Collections.emptyList(),
                        true,
                        2));
        formulaMap.put(SystemFormulaParamKeys.SAVE_MONTHLY_INTEREST_OVER_ORIGINAL_RATE_1W,
                formula(MONTHLY_ORIGINAL_1W_EXPRESSION,
                        Collections.singletonList(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_ORIGINAL_RATE_1W),
                        Collections.emptyList(),
                        true,
                        2));
        formulaMap.put(SystemFormulaParamKeys.RATE_CUT,
                formula(RATE_CUT_EXPRESSION, Collections.singletonList(SystemFormulaParamKeys.ORIGINAL_RATE),
                        Collections.singletonList(SystemFormulaParamKeys.CURRENT_RATE),
                        false));
        formulaMap.put(SystemFormulaParamKeys.CREDIT_FORMAT,
                formula(CREDIT_FORMAT_EXPRESSION, Collections.emptyList(),
                        Collections.singletonList(SystemFormulaParamKeys.AVAILABLE_CREDIT)));
        return formulaMap;
    }

    private AiCallTemplateParamsConfig.SystemParamFormulaConfig formula(String expression) {
        return formula(expression, Collections.emptyList(), Collections.emptyList());
    }

    private AiCallTemplateParamsConfig.SystemParamFormulaConfig formula(String expression,
                                                                       List<String> dependencies,
                                                                       List<String> sourceDependencies) {
        return formula(expression, dependencies, sourceDependencies, true);
    }

    private AiCallTemplateParamsConfig.SystemParamFormulaConfig formula(String expression,
                                                                       List<String> dependencies,
                                                                       List<String> sourceDependencies,
                                                                       Boolean validateSourceDependencies) {
        return formula(expression, dependencies, sourceDependencies, validateSourceDependencies, null);
    }

    private AiCallTemplateParamsConfig.SystemParamFormulaConfig formula(String expression,
                                                                       List<String> dependencies,
                                                                       List<String> sourceDependencies,
                                                                       Boolean validateSourceDependencies,
                                                                       Integer resultScale) {
        return AiCallTemplateParamsConfig.SystemParamFormulaConfig.builder()
                .formula(expression)
                .dependencies(dependencies)
                .sourceDependencies(sourceDependencies)
                .validateSourceDependencies(validateSourceDependencies)
                .resultScale(resultScale)
                .build();
    }

    private List<String> asList(String first, String second) {
        List<String> values = new ArrayList<>();
        values.add(first);
        values.add(second);
        return values;
    }
}

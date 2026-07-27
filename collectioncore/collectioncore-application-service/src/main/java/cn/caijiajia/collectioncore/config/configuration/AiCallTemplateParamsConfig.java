package cn.caijiajia.collectioncore.config.configuration;

import cn.caijiajia.collectioncore.domain.constants.SystemFormulaParamKeys;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;


/**
 * ai模板参数配置
 *
 * @author yaosongbing
 **/
@Data
public class AiCallTemplateParamsConfig {

    /**
     * 系统实现-对话过程的临时动态参数
     */
    private List<String> dialogueTempParams = Lists.newArrayList("history_message", "user_input", "intent", "script_list");


    /**
     * 系统实现-不需要处理的参数(目前主要是模型系统直接处理的参数)
     */
    private List<String> systemIgnoreParams = Lists.newArrayList("model_input", "stage");


    /**
     * 系统实现参数公式配置。
     * <p>
     * key 为系统参数 paramKey，value 为对应的计算公式或映射配置。系统参数执行时会优先使用这里的配置
     * 替换模板参数中的 featureKey，避免公式散落在模板配置里。
     * <p>
     * 电销利息参数推荐配置：
     * <ul>
     *     <li>original_rate: DXlstrat 为空时兜底使用 DXrat，非空时按编码转换</li>
     *     <li>1-6 总利息参数：可使用业务变量 DXrat、original_rate、credit；7_2% 直接写 0.072</li>
     *     <li>7-10 年节省参数：可直接使用依赖参数 key，例如 total_annual_interest_original_rate_1w</li>
     *     <li>11-14 月节省参数：可直接使用依赖参数 key，例如 save_annual_interest_over_original_rate_1w</li>
     * </ul>
     */
    private Map<String, SystemParamFormulaConfig> systemParamFormulaMap = ImmutableMap.<String, SystemParamFormulaConfig>builder()
            .put(SystemFormulaParamKeys.ORIGINAL_RATE, formula(
                    "DXlstrat == nil ? DXrat : DXlstrat == 230000 ? 23.99 : DXlstrat == 350000 ? 35.99 : DXlstrat < 100 ? DXlstrat : nil",
                    Collections.emptyList(),
                    Arrays.asList(SystemFormulaParamKeys.LAST_ADJUST_PRE_RATE, SystemFormulaParamKeys.CURRENT_RATE),
                    false,
                    2))
            .put(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W,
                    formula("10000 * (DXrat / 100) / 12 * math.pow(1 + (DXrat / 100) / 12, 12) / (math.pow(1 + (DXrat / 100) / 12, 12) - 1) * 12 - 10000",
                            Collections.emptyList(),
                            Collections.singletonList(SystemFormulaParamKeys.CURRENT_RATE),
                            true,
                            2))
            .put(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_ORIGINAL_RATE_1W,
                    formula("10000 * (original_rate / 100) / 12 * math.pow(1 + (original_rate / 100) / 12, 12) / (math.pow(1 + (original_rate / 100) / 12, 12) - 1) * 12 - 10000",
                            Collections.singletonList(SystemFormulaParamKeys.ORIGINAL_RATE),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_7_2_RATE_1W,
                    formula("10000 * 0.072 / 12 * math.pow(1 + 0.072 / 12, 12) / (math.pow(1 + 0.072 / 12, 12) - 1) * 12 - 10000",
                            Collections.emptyList(),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_CREDIT,
                    formula("credit * (DXrat / 100) / 12 * math.pow(1 + (DXrat / 100) / 12, 12) / (math.pow(1 + (DXrat / 100) / 12, 12) - 1) * 12 - credit",
                            Collections.emptyList(),
                            Arrays.asList(SystemFormulaParamKeys.AVAILABLE_CREDIT, SystemFormulaParamKeys.CURRENT_RATE),
                            true,
                            2))
            .put(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_ORIGINAL_RATE_CREDIT,
                    formula("credit * (original_rate / 100) / 12 * math.pow(1 + (original_rate / 100) / 12, 12) / (math.pow(1 + (original_rate / 100) / 12, 12) - 1) * 12 - credit",
                            Collections.singletonList(SystemFormulaParamKeys.ORIGINAL_RATE),
                            Collections.singletonList(SystemFormulaParamKeys.AVAILABLE_CREDIT),
                            true,
                            2))
            .put(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_7_2_RATE_CREDIT,
                    formula("credit * 0.072 / 12 * math.pow(1 + 0.072 / 12, 12) / (math.pow(1 + 0.072 / 12, 12) - 1) * 12 - credit",
                            Collections.emptyList(),
                            Collections.singletonList(SystemFormulaParamKeys.AVAILABLE_CREDIT),
                            true,
                            2))
            .put(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_ORIGINAL_RATE_1W,
                    formula("total_annual_interest_original_rate_1w - total_annual_interest_present_rate_1w",
                            Arrays.asList(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_ORIGINAL_RATE_1W,
                                    SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_7_2_RATE_1W,
                    formula("total_annual_interest_present_rate_1w - total_annual_interest_7_2_rate_1w",
                            Arrays.asList(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W,
                                    SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_7_2_RATE_1W),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_ORIGINAL_RATE_CREDIT,
                    formula("total_annual_interest_original_rate_credit - total_annual_interest_present_rate_credit",
                            Arrays.asList(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_ORIGINAL_RATE_CREDIT,
                                    SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_CREDIT),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_7_2_RATE_CREDIT,
                    formula("total_annual_interest_present_rate_credit - total_annual_interest_7_2_rate_credit",
                            Arrays.asList(SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_PRESENT_RATE_CREDIT,
                                    SystemFormulaParamKeys.TOTAL_ANNUAL_INTEREST_7_2_RATE_CREDIT),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.SAVE_MONTHLY_INTEREST_OVER_ORIGINAL_RATE_1W,
                    formula("save_annual_interest_over_original_rate_1w / 12",
                            Collections.singletonList(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_ORIGINAL_RATE_1W),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.SAVE_MONTHLY_INTEREST_OVER_7_2_RATE_1W,
                    formula("save_annual_interest_over_7_2_rate_1w / 12",
                            Collections.singletonList(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_7_2_RATE_1W),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.SAVE_MONTHLY_INTEREST_OVER_ORIGINAL_RATE_CREDIT,
                    formula("save_annual_interest_over_original_rate_credit / 12",
                            Collections.singletonList(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_ORIGINAL_RATE_CREDIT),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.SAVE_MONTHLY_INTEREST_OVER_7_2_RATE_CREDIT,
                    formula("save_annual_interest_over_7_2_rate_credit / 12",
                            Collections.singletonList(SystemFormulaParamKeys.SAVE_ANNUAL_INTEREST_OVER_7_2_RATE_CREDIT),
                            Collections.emptyList(),
                            true,
                            2))
            .put(SystemFormulaParamKeys.RATE_CUT,
                    formula("DXrat == nil || original_rate == nil ? false : DXrat < original_rate",
                            Collections.singletonList(SystemFormulaParamKeys.ORIGINAL_RATE),
                            Collections.singletonList(SystemFormulaParamKeys.CURRENT_RATE),
                            false))
            .put(SystemFormulaParamKeys.CREDIT_FORMAT,
                    formula("credit >= 10000 ? math.round(credit / 1000 - 0.5) * 1000 : math.round(credit / 100 - 0.5) * 100",
                            Collections.emptyList(),
                            Collections.singletonList(SystemFormulaParamKeys.AVAILABLE_CREDIT)))
            .put(SystemFormulaParamKeys.AI_ACTION_STRATEGY_IDENTITY,
                    formula("aiActionParams.strategy.identity == nil ? 'D#999' : aiActionParams.strategy.identity"))
            .put(SystemFormulaParamKeys.AI_ACTION_STRATEGY_PERSONA,
                    formula("aiActionParams.strategy.persona == nil ? 'D#999' : aiActionParams.strategy.persona"))
            .put(SystemFormulaParamKeys.AI_ACTION_STRATEGY_PRESSURE_POINTS,
                    formula("aiActionParams.strategy.pressure_points == nil ? (aiActionParams.strategy.pressurePoints == nil ? 'D#999' : aiActionParams.strategy.pressurePoints) : aiActionParams.strategy.pressure_points"))
            .put(SystemFormulaParamKeys.AI_ACTION_STRATEGY_FULL_DIALOGUE_FLOW,
                    formula("aiActionParams.strategy.full_dialogue_flow == nil ? (aiActionParams.strategy.fullDialogueFlow == nil ? 'D#999' : aiActionParams.strategy.fullDialogueFlow) : aiActionParams.strategy.full_dialogue_flow"))
            .build();

    /**
     * formula
     * @param expression expression
     * @return  SystemParamFormulaConfig
     */
    private SystemParamFormulaConfig formula(String expression) {
        return formula(expression, Collections.emptyList(), Collections.emptyList());
    }

    /**
     * formula
     * @param expression expression
     * @param dependencies dependencies
     * @param sourceDependencies sourceDependencies
     * @return  sourceDependencies
     */
    private SystemParamFormulaConfig formula(String expression, List<String> dependencies, List<String> sourceDependencies) {
        return formula(expression, dependencies, sourceDependencies, true);
    }

    /**
     * formula
     * @param expression expression
     * @param dependencies dependencies
     * @param sourceDependencies sourceDependencies
     * @param validateSourceDependencies validateSourceDependencies
     * @return SystemParamFormulaConfig
     */
    private SystemParamFormulaConfig formula(String expression, List<String> dependencies, List<String> sourceDependencies,
                                             Boolean validateSourceDependencies) {
        return formula(expression, dependencies, sourceDependencies, validateSourceDependencies, null);
    }

    /**
     * formula
     * @param expression expression
     * @param dependencies dependencies
     * @param sourceDependencies sourceDependencies
     * @param validateSourceDependencies validateSourceDependencies
     * @param resultScale resultScale
     * @return SystemParamFormulaConfig
     */
    private SystemParamFormulaConfig formula(String expression, List<String> dependencies, List<String> sourceDependencies,
                                             Boolean validateSourceDependencies, Integer resultScale) {
        return SystemParamFormulaConfig.builder()
                .formula(expression)
                .dependencies(dependencies)
                .sourceDependencies(sourceDependencies)
                .validateSourceDependencies(validateSourceDependencies)
                .resultScale(resultScale)
                .build();
    }

    /**
     * 系统实现参数公式配置。
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SystemParamFormulaConfig {

        /**
         * Aviator 计算公式。
         */
        private String formula;

        /**
         * 依赖的系统参数 key。
         */
        @Builder.Default
        private List<String> dependencies = Collections.emptyList();

        /**
         * 依赖的原始入参 key。
         */
        @Builder.Default
        private List<String> sourceDependencies = Collections.emptyList();

        /**
         * 执行公式前是否校验原始入参依赖。
         * <p>
         * 默认校验；如果公式需要自己处理 nil 兜底，可配置为 false。
         */
        @Builder.Default
        private Boolean validateSourceDependencies = true;

        /**
         * 数字结果小数位。
         * <p>
         * 不配置时默认保留整数。
         */
        private Integer resultScale;
    }

}

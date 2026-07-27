package cn.caijiajia.collectioncore.domain.constants;

/**
 * 系统公式参数 key。
 * <p>
 * 这里统一维护配置公式使用的外部依赖参数 key 和系统实现参数 key，避免各个 handler 中散落字符串常量。
 * 外部依赖参数从 {@code SystemTypeParamValueContext#outParams} 读取，系统实现参数由对应
 * {@code SystemTypeParamValueHandler} 计算并回填到执行上下文。
 *
 * @author codex
 */
public final class SystemFormulaParamKeys {

    /**
     * 工具类常量容器，不允许实例化。
     */
    private SystemFormulaParamKeys() {
    }

    /**
     * 当前最大可用额度，单位为元。
     */
    public static final String AVAILABLE_CREDIT = "credit";

    /**
     * 可用额度播报格式化结果。
     */
    public static final String CREDIT_FORMAT = "credit_format";

    /**
     * 客户当前年化利率，字段值为百分比数字，例如 35.99 表示 35.99%。
     */
    public static final String CURRENT_RATE = "DXrat";

    /**
     * 上次调整前利率原始编码，230000 表示 23.99%，350000 表示 35.99%。
     */
    public static final String LAST_ADJUST_PRE_RATE = "DXlstrat";

    /**
     * 0、原利率，计算结果为百分比数字，例如 23.99。
     */
    public static final String ORIGINAL_RATE = "original_rate";

    /**
     * 1、1万元按当前利率计算的一年总利息。
     */
    public static final String TOTAL_ANNUAL_INTEREST_PRESENT_RATE_1W = "total_annual_interest_present_rate_1w";

    /**
     * 2、1万元按原利率计算的一年总利息。
     */
    public static final String TOTAL_ANNUAL_INTEREST_ORIGINAL_RATE_1W = "total_annual_interest_original_rate_1w";

    /**
     * 3、1万元按 7.2% 利率计算的一年总利息。
     */
    public static final String TOTAL_ANNUAL_INTEREST_7_2_RATE_1W = "total_annual_interest_7_2_rate_1w";

    /**
     * 4、可用额度按当前利率计算的一年总利息。
     */
    public static final String TOTAL_ANNUAL_INTEREST_PRESENT_RATE_CREDIT = "total_annual_interest_present_rate_credit";

    /**
     * 5、可用额度按原利率计算的一年总利息。
     */
    public static final String TOTAL_ANNUAL_INTEREST_ORIGINAL_RATE_CREDIT = "total_annual_interest_original_rate_credit";

    /**
     * 6、可用额度按 7.2% 利率计算的一年总利息。
     */
    public static final String TOTAL_ANNUAL_INTEREST_7_2_RATE_CREDIT = "total_annual_interest_7_2_rate_credit";

    /**
     * 7、1万元当前利率相对原利率的一年节省利息。
     */
    public static final String SAVE_ANNUAL_INTEREST_OVER_ORIGINAL_RATE_1W = "save_annual_interest_over_original_rate_1w";

    /**
     * 8、1万元当前利率相对 7.2% 利率的一年节省利息。
     */
    public static final String SAVE_ANNUAL_INTEREST_OVER_7_2_RATE_1W = "save_annual_interest_over_7_2_rate_1w";

    /**
     * 9、可用额度当前利率相对原利率的一年节省利息。
     */
    public static final String SAVE_ANNUAL_INTEREST_OVER_ORIGINAL_RATE_CREDIT = "save_annual_interest_over_original_rate_credit";

    /**
     * 10、可用额度当前利率相对 7.2% 利率的一年节省利息。
     */
    public static final String SAVE_ANNUAL_INTEREST_OVER_7_2_RATE_CREDIT = "save_annual_interest_over_7_2_rate_credit";

    /**
     * 11、1万元当前利率相对原利率的月节省利息。
     */
    public static final String SAVE_MONTHLY_INTEREST_OVER_ORIGINAL_RATE_1W = "save_monthly_interest_over_original_rate_1w";

    /**
     * 12、1万元当前利率相对 7.2% 利率的月节省利息。
     */
    public static final String SAVE_MONTHLY_INTEREST_OVER_7_2_RATE_1W = "save_monthly_interest_over_7_2_rate_1w";

    /**
     * 13、可用额度当前利率相对原利率的月节省利息。
     */
    public static final String SAVE_MONTHLY_INTEREST_OVER_ORIGINAL_RATE_CREDIT = "save_monthly_interest_over_original_rate_credit";

    /**
     * 14、可用额度当前利率相对 7.2% 利率的月节省利息。
     */
    public static final String SAVE_MONTHLY_INTEREST_OVER_7_2_RATE_CREDIT = "save_monthly_interest_over_7_2_rate_credit";

    /**
     * 是否降息，true 表示当前利率小于上次调整前利率。
     */
    public static final String RATE_CUT = "rate_cut";

    /**
     * AI 决策外呼策略身份。
     */
    public static final String AI_ACTION_STRATEGY_IDENTITY = "identity";

    /**
     * AI 决策外呼策略人设。
     */
    public static final String AI_ACTION_STRATEGY_PERSONA = "persona";

    /**
     * AI 决策外呼策略施压点。
     */
    public static final String AI_ACTION_STRATEGY_PRESSURE_POINTS = "pressure_points";

    /**
     * AI 决策外呼策略完整对话流程。
     */
    public static final String AI_ACTION_STRATEGY_FULL_DIALOGUE_FLOW = "full_dialogue_flow";
}

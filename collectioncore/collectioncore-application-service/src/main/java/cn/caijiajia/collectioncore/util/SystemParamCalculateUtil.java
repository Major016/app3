package cn.caijiajia.collectioncore.util;

import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import com.googlecode.aviator.AviatorEvaluator;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * 系统参数计算工具。
 * <p>
 * 该工具负责系统实现参数计算的通用能力：安全取参、数字校验、BigDecimal 转换、
 * Aviator 公式执行和结果格式化。具体系统参数仍由各自独立的
 * {@code SystemTypeParamValueHandler} 实现。
 *
 * @author codex
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@Slf4j
public final class SystemParamCalculateUtil {


    private static final int AMOUNT_RESULT_SCALE = 0;


    private static final Pattern NUMBER_PATTERN = Pattern.compile("^[+-]?(\\d+(\\.\\d+)?|\\.\\d+)$");


    /**
     * 执行 Aviator 表达式并格式化结果。
     *
     * @param expression  Aviator 表达式
     * @param env         表达式变量
     * @param scene       日志场景
     * @param resultScale 数字结果小数位，null 时默认保留整数
     * @return 表达式结果字符串；数字按小数位格式化，非数字返回原值字符串，执行失败时返回空字符串
     */
    public static String executeExpression(String expression, Map<String, Object> env, String scene, Integer resultScale) {
        try {
            Object value = AviatorEvaluator.execute(expression, env, true);
            return formatExpressionResult(value, resultScale);
        } catch (Exception e) {
            log.warn("system param aviator calculate error,scene:{},expression:{},env:{}",
                    scene, expression, env, e);
            return StringUtils.EMPTY;
        }
    }


    /**
     * 判断字符串是否可作为 BigDecimal 数字参与计算。
     * <p>
     * 空值、D#999、非数字字符串都视为无效，调用方应直接返回 D#999，不能继续参与公式。
     *
     * @param value 待判断字符串
     * @return true 表示可以安全转 BigDecimal
     */
    public static boolean isValidNumber(String value) {
        return StringUtils.isNotBlank(value)
                && !ErrorResponseConstant.D_999.equals(value)
                && NUMBER_PATTERN.matcher(value.trim()).matches();
    }

    /**
     * 判断原始入参是否可以参与公式计算。
     * <p>
     * 数字、日期时间、普通枚举字符串都可以作为公式变量；空值和 D#999 视为无效。
     *
     * @param value 原始入参值
     * @return true 表示可参与公式计算
     */
    public static boolean isValidSourceValue(String value) {
        return StringUtils.isNotBlank(value) && !ErrorResponseConstant.D_999.equals(value);
    }

    /**
     * 将字符串安全转换为 BigDecimal。
     *
     * @param value 待转换字符串
     * @return 转换成功返回 BigDecimal，否则返回 Optional.empty()
     */
    public static Optional<BigDecimal> parseNumber(String value) {
        if (!isValidNumber(value)) {
            return Optional.empty();
        }
        try {
            return Optional.of(new BigDecimal(value.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    /**
     * 按指定小数位格式化输出结果。
     *
     * @param value 计算结果
     * @param scale 小数位，null 时默认保留整数
     * @return 格式化后的结果字符串，value 为空时返回空字符串
     */
    public static String format(BigDecimal value, Integer scale) {
        if (Objects.isNull(value)) {
            return StringUtils.EMPTY;
        }
        return value.setScale(Optional.ofNullable(scale).orElse(AMOUNT_RESULT_SCALE), RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * 执行 Aviator 表达式并格式化结果。
     *
     * @param expression Aviator 表达式
     * @param env        表达式变量
     * @param scene      日志场景
     * @return 表达式结果字符串；数字按场景格式化，非数字返回原值字符串，执行失败时返回空字符串
     */
    public static String executeExpression(String expression, Map<String, Object> env, String scene) {
        return executeExpression(expression, env, scene, null);
    }



    /**
     * 将 Aviator 返回值转换为 BigDecimal。
     *
     * @param value Aviator 返回值
     * @return 转换成功返回 BigDecimal，否则返回 Optional.empty()
     */
    private static Optional<BigDecimal> toBigDecimal(Object value) {
        if (Objects.isNull(value)) {
            return Optional.empty();
        }
        if (value instanceof BigDecimal) {
            return Optional.of((BigDecimal) value);
        }
        if (value instanceof Number) {
            return Optional.of(new BigDecimal(value.toString()));
        }
        return parseNumber(value.toString());
    }

    /**
     * 格式化 Aviator 表达式执行结果。
     *
     * @param value Aviator 返回值
     * @param resultScale 数字结果小数位，null 时默认保留整数
     * @return 格式化后的结果
     */
    private static String formatExpressionResult(Object value, Integer resultScale) {
        if (Objects.isNull(value)) {
            return StringUtils.EMPTY;
        }
        return toBigDecimal(value)
                .map(result -> SystemParamCalculateUtil.format(result, resultScale))
                .orElse(value.toString());
    }

}

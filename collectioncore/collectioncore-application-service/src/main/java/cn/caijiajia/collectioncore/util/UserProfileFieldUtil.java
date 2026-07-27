package cn.caijiajia.collectioncore.util;

import cn.caijiajia.collectioncore.domain.bo.UserProfileField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 用户画像字段随机值生成器
 * 根据字段配置类型生成对应的随机值
 *
 * @author system
 * @date 2025/10/22
 */
@Slf4j
public class UserProfileFieldUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 根据字段配置生成随机值
     *
     * @param field 用户画像字段配置，不能为null
     * @return 生成的随机值对象
     * @throws IllegalArgumentException 如果字段配置无效
     */
    public static Object generateRandomValue(UserProfileField field) {
        // 参数校验 - 防止NullPointerException
        if (field == null) {
            throw new IllegalArgumentException("字段配置不能为空");
        }

        if (field.getType() == null) {
            throw new IllegalArgumentException("字段类型不能为空");
        }

        try {
            // 根据字段类型生成对应的随机值
            if (field.isSingleSelect()) {
                return generateSingleSelect(field);
            } else if (field.isMultiSelect()) {
                return generateMultiSelect(field);
            } else if (field.isRange()) {
                return generateRange(field);
            } else if (field.isDateRange()) {
                return generateDateRange(field);
            } else {
                log.warn("未知的字段类型: {}", field.getType());
                return null;
            }
        } catch (Exception e) {
            log.error("生成随机值失败, 字段类型: {}", field.getType(), e);
            throw new RuntimeException("生成随机值失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成单选类型随机值
     * 从options列表中随机选择一个选项
     *
     * @param field 字段配置
     * @return 随机选中的选项字符串
     */
    private static String generateSingleSelect(UserProfileField field) {
        List<String> options = field.getOptions();

        // 校验options是否有效
        if (CollectionUtils.isEmpty(options)) {
            throw new IllegalArgumentException("单选类型字段的options不能为空");
        }

        int randomIndex = ThreadLocalRandom.current().nextInt(options.size());
        String selectedValue = options.get(randomIndex);

        log.debug("生成单选随机值 - 选项总数: {}, 选中索引: {}, 选中值: {}",
                options.size(), randomIndex, selectedValue);

        return selectedValue;
    }

    /**
     * 生成多选类型随机值
     * 从options列表中随机选择minCount到maxCount个选项
     *
     * @param field 字段配置
     * @return 随机选中的选项列表
     */
    private static List<String> generateMultiSelect(UserProfileField field) {
        List<String> options = field.getOptions();

        // 校验options是否有效
        if (CollectionUtils.isEmpty(options)) {
            throw new IllegalArgumentException("多选类型字段的options不能为空");
        }

        // 确定选择数量
        int minCount = field.getMinCount() != null ? field.getMinCount() : 1;
        int maxCount = field.getMaxCount() != null ? field.getMaxCount() : options.size();

        // 边界校验
        minCount = Math.max(1, Math.min(minCount, options.size()));
        maxCount = Math.max(minCount, Math.min(maxCount, options.size()));

        // 随机确定本次选择的数量
        int selectCount = ThreadLocalRandom.current().nextInt(minCount, maxCount + 1);

        // 打乱选项顺序并选取前selectCount个
        List<String> shuffledOptions = new ArrayList<>(options);
        Collections.shuffle(shuffledOptions, ThreadLocalRandom.current());

        List<String> selectedValues = shuffledOptions.subList(0, selectCount);

        log.debug("生成多选随机值 - 选项总数: {}, 选择数量: {}, 选中值: {}",
                options.size(), selectCount, selectedValues);

        return selectedValues;
    }

    /**
     * 生成指定范围内的随机整数值，支持步长控制
     *
     * @param field 用户配置字段，包含min、max和step参数
     * @return 生成的随机整数值，保证是step的整数倍
     * @throws IllegalArgumentException 当配置参数非法时抛出
     */
    private static Integer generateRange(UserProfileField field) {
        // 获取范围边界，设置默认值防止null
        int min = field.getMin() != null ? field.getMin() : 0;
        int max = field.getMax() != null ? field.getMax() : 100;
        // 获取步长，默认为1
        int step = field.getStep() != null ? field.getStep() : 1;

        // 参数校验：步长必须为正整数
        if (step <= 0) {
            log.error("步长配置错误: step({}) 必须为正整数", step);
            throw new IllegalArgumentException("步长必须为正整数");
        }

        // 边界校验：确保min <= max
        if (min > max) {
            log.warn("范围配置错误: min({}) > max({}), 将交换两值", min, max);
            int temp = min;
            min = max;
            max = temp;
        }

        // 将min和max调整为step的整数倍
        // min向上取整到最接近的step倍数
        int adjustedMin = ((min + step - 1) / step) * step;
        // max向下取整到最接近的step倍数
        int adjustedMax = (max / step) * step;

        // 校验调整后的范围是否有效
        if (adjustedMin > adjustedMax) {
            log.error("调整后范围无效: adjustedMin({}) > adjustedMax({}), 原始范围: [{}, {}], step: {}",
                    adjustedMin, adjustedMax, min, max, step);
            throw new IllegalArgumentException(
                    String.format("指定范围[%d, %d]在步长%d下无法生成有效值", min, max, step));
        }

        // 计算范围内有多少个step
        // 使用long类型防止整数溢出
        long stepCount = ((long) adjustedMax - adjustedMin) / step;

        // 生成随机的step倍数索引 [0, stepCount]
        int randomStepIndex = ThreadLocalRandom.current().nextInt((int) stepCount + 1);

        // 计算最终随机值 = adjustedMin + (随机索引 * step)
        int randomValue = adjustedMin + (randomStepIndex * step);

        log.debug("生成范围随机值 - 原始范围: [{}, {}], 调整后范围: [{}, {}], 步长: {}, 生成值: {}",
                min, max, adjustedMin, adjustedMax, step, randomValue);

        return randomValue;
    }

    /**
     * 生成日期范围类型随机值
     * 在minMonthsAgo和maxMonthsAgo之间生成随机日期
     *
     * @param field 字段配置
     * @return 随机生成的日期字符串（格式：yyyy-MM-dd）
     */
    private static String generateDateRange(UserProfileField field) {
        // 获取月份范围，设置默认值
        int minMonthsAgo = field.getMinMonthsAgo() != null ? field.getMinMonthsAgo() : 1;
        int maxMonthsAgo = field.getMaxMonthsAgo() != null ? field.getMaxMonthsAgo() : 12;

        // 边界校验：确保minMonthsAgo <= maxMonthsAgo
        if (minMonthsAgo > maxMonthsAgo) {
            log.warn("日期范围配置错误: minMonthsAgo({}) > maxMonthsAgo({}), 将交换两值",
                    minMonthsAgo, maxMonthsAgo);
            int temp = minMonthsAgo;
            minMonthsAgo = maxMonthsAgo;
            maxMonthsAgo = temp;
        }

        // 随机选择月份数
        int randomMonthsAgo = ThreadLocalRandom.current().nextInt(minMonthsAgo, maxMonthsAgo + 1);

        // 计算日期：当前日期减去随机月数
        LocalDate randomDate = LocalDate.now().minusMonths(randomMonthsAgo);

        // 在该月内随机选择一天
        int daysInMonth = randomDate.lengthOfMonth();
        int randomDay = ThreadLocalRandom.current().nextInt(1, daysInMonth + 1);
        randomDate = randomDate.withDayOfMonth(randomDay);

        String dateString = randomDate.format(DATE_FORMATTER);

        log.debug("生成日期范围随机值 - 月份范围: [{}, {}], 随机月数: {}, 生成日期: {}",
                minMonthsAgo, maxMonthsAgo, randomMonthsAgo, dateString);

        return dateString;
    }

    /**
     * 批量生成用户画像随机值
     *
     * @param profileFields 用户画像字段配置Map
     * @return 生成的随机值Map，Key为字段名，Value为随机值
     */
    public static Map<String, Object> generateRandomProfile(Map<String, UserProfileField> profileFields) {
        // 参数校验
        if (profileFields == null || profileFields.isEmpty()) {
            log.warn("用户画像字段配置为空，返回空Map");
            return new HashMap<>();
        }

        Map<String, Object> randomProfile = new HashMap<>();

        // 遍历所有字段并生成随机值
        for (Map.Entry<String, UserProfileField> entry : profileFields.entrySet()) {
            String fieldName = entry.getKey();
            UserProfileField field = entry.getValue();

            try {
                Object randomValue = generateRandomValue(field);
                randomProfile.put(fieldName, randomValue);

                log.debug("字段 {} 生成随机值: {}", fieldName, randomValue);
            } catch (Exception e) {
                log.error("字段 {} 生成随机值失败", fieldName, e);
                // 继续处理其他字段，不中断整个流程
            }
        }

        log.info("成功生成用户画像随机值，字段数: {}", randomProfile.size());

        return randomProfile;
    }
}
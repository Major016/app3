package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户画像字段配置
 * 支持多种字段类型：single_select、multi_select、range、date_range
 *
 * @author system
 * @date 2025/10/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileField {

    /**
     * 字段类型
     * 可选值：single_select, multi_select, range, date_range
     */
    private String type;

    /**
     * 字段描述
     */
    private String description;

    /**
     * 选项列表（用于single_select和multi_select类型）
     */
    @Builder.Default
    private List<String> options = new ArrayList<>();

    /**
     * 最小选择数量（用于multi_select类型）
     */
    private Integer minCount;

    /**
     * 最大选择数量（用于multi_select类型）
     */
    private Integer maxCount;

    /**
     * 最小值（用于range类型）
     */
    private Integer min;

    /**
     * 最大值（用于range类型）
     */
    private Integer max;

    /**
     * Step （用于range类型）
     */
    private Integer step;

    /**
     * 最少月数（用于date_range类型）
     */
    private Integer minMonthsAgo;

    /**
     * 最多月数（用于date_range类型）
     */
    private Integer maxMonthsAgo;

    /**
     * 检查是否为单选类型
     *
     * @return 是否为单选
     */
    public boolean isSingleSelect() {
        return "single_select".equals(type);
    }

    /**
     * 检查是否为多选类型
     *
     * @return 是否为多选
     */
    public boolean isMultiSelect() {
        return "multi_select".equals(type);
    }

    /**
     * 检查是否为范围类型
     *
     * @return 是否为范围
     */
    public boolean isRange() {
        return "range".equals(type);
    }

    /**
     * 检查是否为日期范围类型
     *
     * @return 是否为日期范围
     */
    public boolean isDateRange() {
        return "date_range".equals(type);
    }

    /**
     * 验证值是否在范围内（用于range类型）
     *
     * @param value 待验证的值
     * @return 是否在范围内
     */
    public boolean isValueInRange(Integer value) {
        if (!isRange() || value == null) {
            return false;
        }

        // 防止null pointer异常
        int minValue = min != null ? min : Integer.MIN_VALUE;
        int maxValue = max != null ? max : Integer.MAX_VALUE;

        return value >= minValue && value <= maxValue;
    }

    /**
     * 验证选项是否有效（用于single_select和multi_select类型）
     *
     * @param option 待验证的选项
     * @return 是否为有效选项
     */
    public boolean isValidOption(String option) {
        if (option == null || options == null) {
            return false;
        }
        return options.contains(option);
    }
}
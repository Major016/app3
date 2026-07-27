package cn.caijiajia.collectionmeasure.domain.enums;


import cn.caijiajia.collectionmeasure.domain.constant.Constants;

/**
 * 方案计算异常
 *
 * @author shijianpeng
 */
public enum MeasureExecError {
    /**
     * 方案计算异常
     */
    FORMAT_ERROR("格式异常！"),
    DATA_MISS_ERROR("数据缺失！"),
    GROUPING_DATA_MISS_ERROR("分组数据缺失！"),
    PROCESS_ERROR("加工异常！"),
    FORMULA_ERROR("公式计算异常！"),
    PLAN_INDEX_MISS_ERROR("方案公式中所含指标配置缺失！"),
    PLAN_MISS_ERROR("详单所含方案配置缺失！"),
    PLAN_INDEX_MISS_LEVEL_ERROR("方案公式中所含指标配置缺失层级！"),
    CHILD_INDEX_MISS_ERROR("计算" + Constants.VALUE_PLACEHOLDER + "指标缺少下级指标！"),
    COMPARISON_CONFIG_MISS_ERROR("对照表配置缺失！"),
    COMPARISON_RANGE_MATCH_ERROR("对照表适用范围匹配异常！"),
    COMPARISON_COMPARISON_MATCH_ERROR("对照表定义域匹配异常！"),
    COMPARISON_COMPARISON_CONFIG_ERROR("对照表定义域配置错误！"),
    PROCESS_UNKNOWN_ERROR("计算未知异常！"),
    PLAN_USER_RANGE_ERROR("该方案计算用户范围为空，建议排查指标范围配置项！"),
    REPORT_USER_RANGE_ERROR("该详单计算用户范围为空，建议排查配置项！"),
    MULTIPLE_QUEUE_NAME_ERROR("存在多队列数据！"),
    ;

    private final String desc;

    MeasureExecError(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

}

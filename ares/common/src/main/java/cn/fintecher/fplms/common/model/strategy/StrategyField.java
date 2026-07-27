package cn.fintecher.fplms.common.model.strategy;

import java.lang.annotation.*;

/**
 * @Author: jian.li
 * @Description: 可受支持的策略字段注解，需要配置在 StrategyCaseData 类里
 * @Date 2018/12/19
 */
@Target(value = ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface StrategyField {

    /**
     * 显示名称
     * 显示中文名称
     *
     * @return
     */
    String name();


    /**
     * 数据来源
     * NONE-前端为输入框
     * DICT-需要配置key,然后前端依据key来获取数据字典项，生成下拉列表
     * DATA-需要依据key，switch case 来组装dataList，提供给前端生成下拉列表
     * OTHER-其他，需要key，前端依据key，特殊处理
     *
     * @return
     */
    StrategySource dataSource();

    /**
     * 关系
     * EQUALS-相等
     * RANGE-范围，支持大于、小于等
     *
     * @return
     */
    StrategySymbol symbol();


    /**
     * key 关键词 用于 dataSource 为枚举类型 或 dataSource 为 其他，辨别数据用途
     *
     * @return
     */
    String key() default "";

    /**
     * 排序 策略字段排序
     *
     * @return
     */
    int order() default 0;

    /**
     * 字段名称
     * @return
     */
    String fieldName() default "";
}

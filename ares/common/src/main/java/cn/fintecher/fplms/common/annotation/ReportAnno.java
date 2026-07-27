package cn.fintecher.fplms.common.annotation;

import java.lang.annotation.*;

/**
 * 报表导出注解
 * @Auther: xiaqun
 * @Description: 报表导出注解
 * @Date: 14:17 2020/12/3
 */

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface ReportAnno {
    /**
     * excel列名称
     */
    String name() default "";

    /**
     * excel列顺序
     */
    int sort() default 1;

    /**
     * 是否行合并
     */
    boolean isMerge() default false;

    /**
     * 精度
     */
    int scale() default 0;

    /**
     * 是否为比率
     */
    boolean isRate() default false;

    /**
     * 日期格式化
     */
    String patten() default "yyyy-MM-dd";
}

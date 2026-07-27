package cn.caijiajia.textengine.chat.graph.test.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * SQL 测试数据注解。
 *
 * @author AI
 * @since 2026-05-21
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface SqlTest {

    /**
     * 测试方法执行前的 SQL 文件。
     *
     * @return SQL 文件路径列表
     */
    String[] before() default {};

    /**
     * 测试方法执行后的 SQL 文件。
     *
     * @return SQL 文件路径列表
     */
    String[] after() default {};

    /**
     * 是否执行前置 SQL。
     *
     * @return true 表示执行，false 表示跳过
     */
    boolean executeBefore() default true;

    /**
     * 是否执行后置 SQL。
     *
     * @return true 表示执行，false 表示跳过
     */
    boolean executeAfter() default true;

    /**
     * 数据源 Bean 名称。
     *
     * @return 数据源 Bean 名称，空字符串表示按类型选择
     */
    String dataSourceBeanName() default "";
}

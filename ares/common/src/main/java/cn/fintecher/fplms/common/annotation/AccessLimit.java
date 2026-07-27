package cn.fintecher.fplms.common.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 接口防刷统计
 */
@Retention(RUNTIME)
@Target(METHOD)
public @interface AccessLimit {
    /**
     * Seconds int.
     *
     * @return the int
     */
    int seconds();

    /**
     * Max count int.
     *
     * @return the int
     */
    int maxCount();

    /**
     * Need login boolean.
     *
     * @return the boolean
     */
    boolean needLogin() default true;
}

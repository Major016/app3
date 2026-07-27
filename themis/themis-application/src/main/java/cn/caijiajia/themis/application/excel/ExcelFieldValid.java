package cn.caijiajia.themis.application.excel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The interface Excel field valid.
 *
 * @author liuxiang2640
 * @date 2023 /11/8 description: excel字段数据校验注解
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelFieldValid {
    /**
     * Message string.
     *
     * @return the string
     */
    String message() default "字段为空";
}

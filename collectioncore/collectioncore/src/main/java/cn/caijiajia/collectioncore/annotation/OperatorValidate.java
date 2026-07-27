package cn.caijiajia.collectioncore.annotation;

import java.lang.annotation.*;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/8 12:44
 */

@Target(ElementType.METHOD)
@Documented
@Retention(RetentionPolicy.RUNTIME)
public @interface OperatorValidate {

    String value() default "";
}

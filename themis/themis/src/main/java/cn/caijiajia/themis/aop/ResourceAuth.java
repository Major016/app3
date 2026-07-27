package cn.caijiajia.themis.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 资源权限注解，用于配置接口是否需要资源权限限制
 *
 * @author shijianpeng
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ResourceAuth {

    /**
     * 资源Id
     *
     * @return long
     */
    long resourceId() default -1;

}

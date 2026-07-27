package cn.caijiajia.collectionchannel.application.service.aop;

import cn.caijiajia.feign.autoconfigure.FeignProperties;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用于设置临时的Api调用配置
 *
 * @author shijianpeng
 * @link Sentinel 如果熔断需求，请使用公司统一的Sentinel配置
 * @see FeignProperties 如有通用Api调用配置，请参考Feign全局系统配置
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface HttpClientApiConfig {

    /**
     * Key
     *
     * @return String
     */
    String key() default "";

}

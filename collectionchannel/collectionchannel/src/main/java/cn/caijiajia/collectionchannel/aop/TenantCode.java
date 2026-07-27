package cn.caijiajia.collectionchannel.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 租户Code，用于标识需要解析TenantCode，放入上下文TenantContextHolder
 *
 * @author shijianpeng
 * @see cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder TenantCode上下文
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface TenantCode {
}

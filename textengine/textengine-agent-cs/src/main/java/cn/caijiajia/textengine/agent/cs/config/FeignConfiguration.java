package cn.caijiajia.textengine.agent.cs.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/**
 * Feign 配置
 *
 * @author aibot
 * @since 2026-03-03
 */
@Configuration
@EnableFeignClients(basePackages = "cn.caijiajia.textengine.feignclient")
public class FeignConfiguration {
}

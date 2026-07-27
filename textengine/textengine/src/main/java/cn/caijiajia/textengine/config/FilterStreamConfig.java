package cn.caijiajia.textengine.config;


import cn.caijiajia.textengine.config.web.HttpLogStreamFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * Filter 配置类
 * 配置和注册 HTTP 过滤器
 * <p>
 * Copyright: 数禾科技 Copyright(c) 2025-12-15
 * Encoding: UNIX UTF-8
 *
 * @author Claude Code
 */
@Configuration
public class FilterStreamConfig {

    /**
     * 注册 HTTP 日志流式过滤器
     *
     * @return FilterRegistrationBean
     */
    @Bean
    public FilterRegistrationBean<HttpLogStreamFilter> httpLogStreamFilter() {
        FilterRegistrationBean<HttpLogStreamFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new HttpLogStreamFilter());
        registration.addUrlPatterns("/*");
        registration.setName("HttpLogStreamFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE); // 设置为最高优先级
        return registration;
    }
}

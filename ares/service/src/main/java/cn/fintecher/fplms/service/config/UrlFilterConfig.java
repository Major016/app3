package cn.fintecher.fplms.service.config;

import org.springframework.boot.web.servlet.DelegatingFilterProxyRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * FilterConfig
 *
 * @author shijianpeng
 */
@Configuration
public class UrlFilterConfig {
    @Bean("urlFilter")
    public UrlFilter urlFilter() {
        return new UrlFilter();
    }

    @Bean
    public DelegatingFilterProxyRegistrationBean delegatingFilterProxyRegistrationBean(){
        DelegatingFilterProxyRegistrationBean filterProxy = new DelegatingFilterProxyRegistrationBean("urlFilter");
        filterProxy.addUrlPatterns("/*");
        filterProxy.setName("urlFilter");
        filterProxy.setOrder(1);
        return filterProxy;
    }
}

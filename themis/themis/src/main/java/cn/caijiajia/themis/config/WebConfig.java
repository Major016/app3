package cn.caijiajia.themis.config;

import cn.caijiajia.themis.filter.IpFilter;
import cn.caijiajia.themis.filter.LoginFilter;
import org.springframework.boot.web.servlet.DelegatingFilterProxyRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * WebConfig
 *
 * @author shijianpeng
 */
@Configuration
public class WebConfig {

    /**
     * Ip filter ip filter.
     *
     * @return the ip filter
     */
    @Bean("ipFilter")
    public IpFilter ipFilter() {
        return new IpFilter();
    }

    /**
     * Login filter login filter.
     *
     * @return the login filter
     */
    @Bean("loginFilter")
    public LoginFilter loginFilter() {
        return new LoginFilter();
    }

    /**
     * Ip filter delegating filter proxy registration bean delegating filter proxy registration bean.
     *
     * @return the delegating filter proxy registration bean
     */
    @Bean
    public DelegatingFilterProxyRegistrationBean ipFilterDelegatingFilterProxyRegistrationBean() {
        DelegatingFilterProxyRegistrationBean filterProxy = new DelegatingFilterProxyRegistrationBean("ipFilter");
        filterProxy.addUrlPatterns("/*");
        filterProxy.setName("ipFilter");
        filterProxy.setOrder(1);
        return filterProxy;
    }

    /**
     * Login filter delegating filter proxy registration bean delegating filter proxy registration bean.
     *
     * @return the delegating filter proxy registration bean
     */
    @Bean
    public DelegatingFilterProxyRegistrationBean loginFilterDelegatingFilterProxyRegistrationBean() {
        DelegatingFilterProxyRegistrationBean filterProxy = new DelegatingFilterProxyRegistrationBean("loginFilter");
        filterProxy.addUrlPatterns("/*");
        filterProxy.setName("loginFilter");
        filterProxy.setOrder(2);
        return filterProxy;
    }

}

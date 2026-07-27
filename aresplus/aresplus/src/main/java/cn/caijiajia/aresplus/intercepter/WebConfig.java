package cn.caijiajia.aresplus.intercepter;

import cn.caijiajia.aresplus.resolver.CurrentOperatorMethodArgumentResolver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * @author wudi
 */
@Configuration
@Slf4j
public class WebConfig implements WebMvcConfigurer {


    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        argumentResolvers.add(currentUserMethodArgumentResolver());
    }

    @Bean
    public CurrentOperatorMethodArgumentResolver currentUserMethodArgumentResolver() {
        return new CurrentOperatorMethodArgumentResolver();
    }

}

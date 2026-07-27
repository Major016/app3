package cn.fintecher.fplms.common.config;

import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.DateFormatter;
import cn.fintecher.fplms.common.web.CurrentOperatorMethodArgumentResolver;
import cn.fintecher.fplms.common.web.MoneyDoubleSerializer;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.support.GenericConversionService;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.bind.support.ConfigurableWebBindingInitializer;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * WebConfig
 * @author
 * Created by ChenChang on 2017/10/17.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer, SmartInitializingSingleton {

    private static final Logger logger = LoggerFactory.getLogger(WebConfig.class);


    @Autowired
    private ApplicationContext applicationContext;

    @Bean(name = "mappingJackson2HttpMessageConverter")
    public MappingJackson2HttpMessageConverter getMappingJackson2HttpMessageConverter() {
        MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter = new MappingJackson2HttpMessageConverter();
        ObjectMapper objectMapper = mappingJackson2HttpMessageConverter.getObjectMapper();
        objectMapper.setSerializationInclusion(JsonInclude.Include.ALWAYS);
        SimpleModule simpleModule = new SimpleModule();
        simpleModule.addSerializer(Double.class, MoneyDoubleSerializer.INSTANCE);
        simpleModule.addSerializer(Double.TYPE, MoneyDoubleSerializer.INSTANCE);
        objectMapper.registerModule(simpleModule);
        objectMapper.setDateFormat(new DateFormatter());
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, true);
        mappingJackson2HttpMessageConverter.setObjectMapper(objectMapper);
        return mappingJackson2HttpMessageConverter;
    }

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        converters.add(new StringHttpMessageConverter());
          converters.add(0, getMappingJackson2HttpMessageConverter());
    }

    /**
     * addArgumentResolvers
     * @param argumentResolvers
     */
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        argumentResolvers.add(currentUserMethodArgumentResolver());
    }

    /**
     * currentUserMethodArgumentResolver
     *
     * @return CurrentOperatorMethodArgumentResolver
     */
    @Bean
    public CurrentOperatorMethodArgumentResolver currentUserMethodArgumentResolver() {
        return new CurrentOperatorMethodArgumentResolver();
    }

    /**
     * afterSingletonsInstantiated
     */
    @Override
    public void afterSingletonsInstantiated() {
        RequestMappingHandlerAdapter handlerAdapter=applicationContext.getBean(RequestMappingHandlerAdapter.class);
        ConfigurableWebBindingInitializer initializer = (ConfigurableWebBindingInitializer) handlerAdapter.getWebBindingInitializer();
        if (Objects.requireNonNull(initializer).getConversionService() != null) {
            GenericConversionService genericConversionService = (GenericConversionService) initializer.getConversionService();
            Objects.requireNonNull(genericConversionService).addConverter(String.class, Date.class, source -> {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat(Constants.DATE_TIME_PATTERN);
                    return sdf.parse(source);
                } catch (Exception ignored) {

                }
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    return sdf.parse(source);
                } catch (Exception ignored) {

                }
                try {
                    return new Date(Long.parseLong(source));
                } catch (Exception ignored) {
                    logger.error(ignored.getMessage(), ignored);
                }
                return null;
            });
        }
    }
}

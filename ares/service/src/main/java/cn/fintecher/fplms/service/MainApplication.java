package cn.fintecher.fplms.service;

import cn.fintecher.fplms.common.utils.Snowflake;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.persistence.EntityManager;
import java.util.Locale;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 10:15 2020/12/28
 */

@SpringBootApplication()
@ComponentScan(basePackages = {"cn.fintecher.fplms.common","cn.fintecher.fplms.service","cn.caijiajia"})
@EntityScan({"cn.fintecher.fplms.entity*"})
@ImportResource(value = {"classpath:consumer.xml","classpath:applicationContext.xml"})
@EnableJpaRepositories(basePackages = {"cn.fintecher.fplms.service.repository"})
@EnableAsync
@EnableSwagger2
@Configuration
@EnableAutoConfiguration(exclude = {org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration.class})
@EnableFeignClients(basePackages = {"cn.fintecher.fplms.service.feign","cn.sunline"})
public class MainApplication  extends SpringBootServletInitializer{
    private static final Logger log = LoggerFactory.getLogger(MainApplication.class);

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(MainApplication.class);
    }

    public static void main(String[] args) {
        try {
            SpringApplication app = new SpringApplication(MainApplication.class);
            Environment env = app.run(args).getEnvironment();
            String portStr = env.getProperty("server.port");
            log.info("\n----------------------------------------------------------\n\t" +
                            "Application '{}' is running! Access URLs:\n\t" +
                            "Local: \t\thttp://localhost:{}\n\t" +
                            "External: \thttp://{}:{}\n\t" +
                            "SwaggerUI: \thttp://localhost:{}/ares/swagger-ui.html\n" +
                            "----------------------------------------------------------",
                    env.getProperty("spring.application.name"),
                    portStr,
//                    InetAddress.getLocalHost().getHostAddress(),
                    "",
                    portStr,
                    portStr);
        } catch (Exception e) {
            // 临时修改：输出详细错误信息到文件
            try {
                java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter("/tmp/ares_error.log"));
                pw.println("=== Application startup failed ===");
                e.printStackTrace(pw);
                pw.close();
            } catch (Exception ex) {}
            e.printStackTrace();
            System.err.println("\n\n=== STARTUP FAILED ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace(System.err);
            System.err.println("========================\n\n");
            System.err.flush();
        }
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean("messageSource")
    public MessageSource messageSource() {
        Locale.setDefault(Locale.CHINESE);
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setUseCodeAsDefaultMessage(true);
        return messageSource;
    }

    @Bean
    public ModelMapper strictModelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        return modelMapper;
    }

    @Bean
    public LocalValidatorFactoryBean validator() {
        LocalValidatorFactoryBean bean = new LocalValidatorFactoryBean();
        bean.setValidationMessageSource(messageSource());
        return bean;
    }

    @Bean
    public Snowflake snowflake() {
        return new Snowflake(2);
    }

    @Bean
    public FilterRegistrationBean corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.addAllowedOrigin("*");
        config.addAllowedHeader("*");
        config.addAllowedMethod("*");
        source.registerCorsConfiguration("/**", config);
        FilterRegistrationBean bean = new FilterRegistrationBean(new CorsFilter(source));
        bean.setOrder(0);
        return bean;
    }
    @Bean
    public JPAQueryFactory jpaQuery(EntityManager entityManager) {
        return new JPAQueryFactory(entityManager);
    }

}

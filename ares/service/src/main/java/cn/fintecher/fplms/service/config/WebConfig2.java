package cn.fintecher.fplms.service.config;

import cn.fintecher.fplms.service.auth.UserAuthComponent;
import cn.fintecher.fplms.service.repository.SysLogRepo;
import cn.fintecher.fplms.service.service.auth.CaseAuthService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;


/**
 * @author Created by ChenChang on 2017/10/17.
 */
@Configuration
public class WebConfig2 implements WebMvcConfigurer {
    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Autowired
    private SysLogRepo sysLogRepo;
    @Autowired
    private Configs configs;
    @Autowired
    private UserAuthComponent userAuthComponent;
    @Resource
    private BlackCaseInterceptor blackCaseInterceptor;

    private final String[] specialPath = {
            "/api/**"
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ResourceAuthInterceptor(jacksonObjectRedisTemplate, sysLogRepo, configs, userAuthComponent))
                .addPathPatterns(Arrays.asList(specialPath))
                .excludePathPatterns(configs.getWebConfig2Url());

        registry.addInterceptor(new RepeatRequestInterceptor(jacksonObjectRedisTemplate)).addPathPatterns(Arrays.asList(specialPath)).excludePathPatterns(configs.getWebConfig2Url());
        // 注册案件黑名单拦截器
        List<String> blackCaseFilterUrl = configs.getBlackCaseFilterUrl();
        if (CollectionUtils.isNotEmpty(blackCaseFilterUrl)) {
            registry.addInterceptor(blackCaseInterceptor)
                    .addPathPatterns(blackCaseFilterUrl);
        }
    }

}

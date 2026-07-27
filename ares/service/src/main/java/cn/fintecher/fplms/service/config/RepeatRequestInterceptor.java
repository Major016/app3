package cn.fintecher.fplms.service.config;


import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.AccessLimit;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.RequestHeaderUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName RepeatRequestInterceptor 重复调用接口 接口防刷
 * @Description:
 * @Auther: Administrator
 * @Date: 2022/4/18 21:25
 * @Version: 1.0.0
 */
@Component
public class RepeatRequestInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(RepeatRequestInterceptor.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplateTemplate;


    public RepeatRequestInterceptor(RedisTemplate<String, Object> inJacksonObjectRedisTemplate) {
        this.redisTemplateTemplate = inJacksonObjectRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        //判断请求是否属于方法的请求
        if (handler instanceof HandlerMethod) {
            HandlerMethod hm = (HandlerMethod) handler;
            //获取方法中的注解,看是否有该注解
            AccessLimit accessLimit = hm.getMethodAnnotation(AccessLimit.class);
            if (accessLimit == null) {
                return true;
            }
            int seconds = accessLimit.seconds();
            int maxCount = accessLimit.maxCount();
            boolean isLogin = accessLimit.needLogin();
            String key = "user:" + request.getRequestURI();
            String accessToken = request.getHeader("X-UserToken");
            if (StringUtils.isBlank(accessToken)) {
                LOGGER.info("用户未登录:{}", RequestHeaderUtil.getHeaderInfo(request));
                throw new CjjClientException(403,ErrorResponseConstant.USER_NOT_LOGIN_CODE,
                        ErrorResponseConstant.USER_NOT_LOGIN_MSG);
            }
            //如果需要登录
            String userId = (String) redisTemplateTemplate.opsForValue().get(Constants.USER_ID_REDIS + accessToken);
            if (isLogin) {
                //获取登录的session进行判断
                //.....
                key += ":" + userId;  //这里假设用户是1,项目中是动态获取的userId
            }
            Integer count;
            Object userAccoutCount = redisTemplateTemplate.opsForValue().get(key);
            if (userAccoutCount == null) {
                count = 0;
            } else {
                count = Integer.valueOf(userAccoutCount.toString());
            }
            if (count == null || count == 0) {
                // 第一次访问
                count++;
                redisTemplateTemplate.opsForValue().set(key, count, seconds, TimeUnit.MILLISECONDS);
            } else if (count < maxCount) {
                // 加1
                redisTemplateTemplate.opsForValue().increment(key);
            } else {
                // 超出访问次数 "请不要重复点击"
                response.setContentType("application/json;charset=UTF-8");
                response.sendError(Constants.RETURN_INFO_CODE, "请不要重复点击");
                return false;
            }
            LOGGER.info("用户:{},接口:{},点击数:{}", userId, key, count++);
        }
        return true;
    }

}

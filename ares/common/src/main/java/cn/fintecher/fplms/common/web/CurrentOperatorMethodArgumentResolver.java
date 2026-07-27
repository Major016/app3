package cn.fintecher.fplms.common.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Objects;

/**
 *  @author
 * Created by ChenChang on 2018/9/4.
 */


public class CurrentOperatorMethodArgumentResolver implements HandlerMethodArgumentResolver {

    @Autowired
      private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().isAssignableFrom(UserModel.class)
                && parameter.hasParameterAnnotation(CurrentOperator.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        String accessToken = webRequest.getHeader("X-UserToken");
        String userId = (String) jacksonObjectRedisTemplate.opsForValue().get("user:id:" + accessToken);
        UserModel userModel  = (UserModel) jacksonObjectRedisTemplate.opsForValue().get("user:entity:" + userId);
        if (Objects.nonNull(userModel)) {
            return userModel;
        }
        throw new CjjClientException(403,ErrorResponseConstant.USER_AUTO_LOGOUT_CODE,
                ErrorResponseConstant.USER_AUTO_LOGOUT_MSG);
    }

}

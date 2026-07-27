package cn.caijiajia.themis.aop;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.service.system.SysLoginService;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * ResourceAuthAop
 *
 * @author shijianpeng
 */
@Slf4j
@Aspect
@Component
public class ResourceAuthAop {
    @Resource
    private SysLoginService sysLoginService;

    /**
     * 切点
     */
    @Pointcut("@annotation(cn.caijiajia.themis.aop.ResourceAuth)")
    public void resourceAuth() {
    }

    /**
     * before
     *
     * @param point point
     */
    @Before("resourceAuth()")
    public void before(JoinPoint point) {
        // 获取方法签名
        MethodSignature methodSignature = (MethodSignature) point.getSignature();
        // 获取注解
        ResourceAuth resourceAuth = methodSignature.getMethod().getAnnotation(ResourceAuth.class);
        // 获取资源Id
        long resourceId = resourceAuth.resourceId();
        // 判断资源Id
        if (resourceId == -1) {
            // 资源Id为-1，表示不需要校验权限
            log.warn("@ResourceAuth need resourceId");
            return;
        }
        // 校验权限
        boolean isAuth = sysLoginService.isCurrentUserAuth(resourceId);
        if (!isAuth) {
            // 权限校验不通过
            throw new CjjClientException(ResponseCode.AUTH_ERROR.getCode(), ResponseCode.AUTH_ERROR.getMsg());
        }
    }

}

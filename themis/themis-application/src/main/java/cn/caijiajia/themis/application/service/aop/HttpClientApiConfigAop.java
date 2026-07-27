package cn.caijiajia.themis.application.service.aop;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * HttpClientApiConfigAop
 *
 * @author shijianpeng
 */
@Slf4j
@Aspect
@Component
public class HttpClientApiConfigAop {
    @Resource
    private HttpClientApiConfigService httpClientApiConfigService;

    /**
     * Pointcut.
     */
    @Pointcut("@annotation(cn.caijiajia.themis.application.service.aop.HttpClientApiConfig)")
    public void pointcut() {
    }

    /**
     * around
     *
     * @param joinPoint  joinPoint
     * @param annotation the annotation
     * @return the object
     * @throws Throwable the throwable
     */
    @Around(value = "pointcut() && @annotation(annotation)")
    public Object around(ProceedingJoinPoint joinPoint, HttpClientApiConfig annotation) throws Throwable {
        // 保存之前的值
        final Integer connectTimeout = HttpClientThreadLocal.getConnectTimeout();
        final Integer readTimeout = HttpClientThreadLocal.getReadTimeout();
        // 设置ApiConfig
        this.setApiConfig(annotation);
        try {
            // 执行原方法
            return joinPoint.proceed();
        } finally {
            // exception will throw after finally
            // 还原
            HttpClientThreadLocal.setConnectTimeout(connectTimeout);
            HttpClientThreadLocal.setReadTimeout(readTimeout);
        }
    }

    /**
     * 设置ApiConfig
     *
     * @param annotation annotation
     */
    private void setApiConfig(HttpClientApiConfig annotation) {
        // 设置ApiConfig
        Optional.ofNullable(httpClientApiConfigService.getHttpClientApiConfig(annotation.key()))
                .ifPresent(feignClientApiConfigDTO -> {
                    // 设置超时时间
                    HttpClientThreadLocal.setConnectTimeout(feignClientApiConfigDTO.getConnectTimeout());
                    HttpClientThreadLocal.setReadTimeout(feignClientApiConfigDTO.getReadTimeout());
                    log.debug("set http client api config:{}", feignClientApiConfigDTO);
                });
    }

}

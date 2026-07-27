package cn.caijiajia.collectionchannel.application.service.aop;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * HttpClientApiConfigAop
 *
 * @author shijianpeng
 */
@Aspect
@Component
public class HttpClientApiConfigAop {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private HttpClientApiConfigService httpClientApiConfigService;

    /**
     * Pointcut.
     */
    @Pointcut("@annotation(cn.caijiajia.collectionchannel.application.service.aop.HttpClientApiConfig)")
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
        final Integer connectTimeout = HttpClientThreadLocal.getConnectTimeout();
        final Integer readTimeout = HttpClientThreadLocal.getReadTimeout();
        this.setApiConfig(annotation);
        try {
            return joinPoint.proceed();
        } finally {
            // exception will throw after finally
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
        Optional.ofNullable(httpClientApiConfigService.getHttpClientApiConfigDTO(annotation.key()))
                .ifPresent(feignClientApiConfigDTO -> {
                    HttpClientThreadLocal.setConnectTimeout(feignClientApiConfigDTO.getConnectTimeout());
                    HttpClientThreadLocal.setReadTimeout(feignClientApiConfigDTO.getReadTimeout());
                    if (logger.isDebugEnabled()) {
                        logger.debug("set http client api config:{}", feignClientApiConfigDTO);
                    }
                });
    }

}

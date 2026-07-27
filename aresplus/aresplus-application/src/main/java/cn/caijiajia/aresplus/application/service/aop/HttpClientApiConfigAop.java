package cn.caijiajia.aresplus.application.service.aop;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.net.SocketTimeoutException;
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

    @Pointcut("@annotation(cn.caijiajia.aresplus.application.service.aop.HttpClientApiConfig)")
    public void pointcut() {
    }

    /**
     * around
     *
     * @param joinPoint joinPoint
     */
    @Around(value = "pointcut() && @annotation(annotation)")
    public Object around(ProceedingJoinPoint joinPoint, HttpClientApiConfig annotation) throws Throwable {
        final Integer connectTimeout = HttpClientThreadLocal.getConnectTimeout();
        final Integer readTimeout = HttpClientThreadLocal.getReadTimeout();
        this.setApiConfig(annotation);
        try {
            return joinPoint.proceed();
        } catch (Exception e) {
            if (e.getCause() instanceof SocketTimeoutException) {
                throw new CjjClientException(ErrorResponseConstant.REQUEST_API_TIMEOUT_CODE,
                        ErrorResponseConstant.REQUEST_API_TIMEOUT_MSG);
            }
            throw e;
        } finally {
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

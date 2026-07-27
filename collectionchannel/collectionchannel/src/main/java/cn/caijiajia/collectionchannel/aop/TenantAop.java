package cn.caijiajia.collectionchannel.aop;

import cn.caijiajia.collectionchannel.dto.req.BaseReq;
import cn.caijiajia.collectionchannel.infrastructure.configuration.Configs;
import cn.caijiajia.collectionchannel.infrastructure.context.TenantContextHolder;
import cn.caijiajia.collectionchannel.infrastructure.dto.TenantConfig;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 租户拦截器
 *
 * @author shijianpeng
 */
@Aspect
@Component
public class TenantAop {
    @Resource
    private Configs configs;

    /**
     * 切点
     */
    @Pointcut("@annotation(cn.caijiajia.collectionchannel.aop.TenantCode)")
    public void tenantCode() {
    }

    /**
     * before
     *
     * @param point point
     */
    @Before("tenantCode()")
    public void before(JoinPoint point) {
        Object[] args = point.getArgs();
        if (args == null) {
            return;
        }
        for (Object par : args) {
            if (par instanceof BaseReq) {
                this.unsetTenantConfig();
                this.setTenantConfig((BaseReq) par);
            }
        }
    }

    /**
     * after
     *
     * @param point point
     */
    @After("tenantCode()")
    public void after(JoinPoint point) {
        this.unsetTenantConfig();
    }

    /**
     * 设置
     *
     * @param baseReq baseReq
     */
    private void setTenantConfig(BaseReq baseReq) {
        String tenantCode = baseReq.getTenantCode();
        if (StringUtils.isBlank(tenantCode)) {
            return;
        }
        Map<String, TenantConfig> collectionChannelTenantConfig = configs.getCollectionChannelTenantConfig();
        if (collectionChannelTenantConfig == null) {
            return;
        }
        TenantConfig tenantConfig = collectionChannelTenantConfig.get(tenantCode);
        if (tenantConfig != null) {
            TenantContextHolder.set(tenantConfig);
        }
    }

    /**
     * 不设置
     */
    private void unsetTenantConfig() {
        TenantContextHolder.remove();
    }

}

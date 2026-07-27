package cn.caijiajia.collection.aspect;

import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.jasmine.RateLimiterClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
@Slf4j
@Aspect
@Component
public class ApiShieldAspect {

    @Autowired
    private Configs configs;

    @Autowired
    private RateLimiterClient rateLimiterClient;

    @Around(value = "@annotation(annotation))", argNames = "pjp, annotation")
    public Object processApiShield(ProceedingJoinPoint pjp, ApiShield annotation) throws Throwable {

        // 服务保护
        String key = annotation.key();
        if (StringUtils.isBlank(key)) {
            throw new CjjServerException(500, "key of ApiShield can not be null");
        }
        if (!isEnabled(key)) {
            throw new CjjServerException(500, pjp.getSignature().getName() + "服务已关闭");
        }
        if (!rateLimiterClient.acquire(key)) {
            throw new CjjServerException(500, pjp.getSignature().getName() + "请求超频，请稍后再试");
        }

        // 方法执行
        return pjp.proceed();
    }

    /**
     * 判断是否打开开关
     *
     * @param toggleKey 功能开关
     * @return true or false
     */
    public boolean isEnabled(String toggleKey) {

        if (configs.getToggleMapping() == null) {
            log.info("collection_toggle_mapping - 系统功能开关控制集 - 不存在", toggleKey);
            return false;
        }

        return configs.getToggleMapping().containsKey(toggleKey) && configs.getToggleMapping().get(toggleKey) == 1;
    }

}

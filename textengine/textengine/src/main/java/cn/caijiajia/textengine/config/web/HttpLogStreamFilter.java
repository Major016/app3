package cn.caijiajia.textengine.config.web;

import cn.caijiajia.mvc.filter.HttpLogFilter;
import cn.caijiajia.textengine.util.StreamResponseUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * log out http call related info based on user config
 *
 *
 *
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 *
 * @author machao
 * @date 2018-10-25 下午5:41
 */
@Slf4j
public class HttpLogStreamFilter extends OncePerRequestFilter {

    private HttpLogFilter httpLogFilter = new HttpLogFilter();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (StreamResponseUtils.isStreamResponse(request, response)) {
            chain.doFilter(request, response);
        } else {
            try {
                // 反射调用httpLogFilter 中的同名方法
                java.lang.reflect.Method method = httpLogFilter.getClass()
                        .getDeclaredMethod("doFilterInternal", HttpServletRequest.class,
                                HttpServletResponse.class, FilterChain.class);
                method.setAccessible(true);
                method.invoke(httpLogFilter, request, response, chain);
            } catch (Exception e) {
                log.error("Failed to invoke HttpLogFilter.doFilterInternal", e);
                throw new ServletException("Failed to invoke HttpLogFilter.doFilterInternal", e);
            }
        }
    }

}
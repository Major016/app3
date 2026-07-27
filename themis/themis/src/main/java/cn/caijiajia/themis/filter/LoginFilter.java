package cn.caijiajia.themis.filter;


import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.global.ErrorResponse;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysLoginManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.LogOperation;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.domain.config.UrlFilterConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import javax.annotation.Resource;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * LoginFilter
 *
 * @author shijianpeng
 */
@Slf4j
public class LoginFilter implements Filter, InitializingBean {
    @Resource
    private Configs configs;
    @Resource
    private SysLoginManger sysLoginManger;
    @Resource
    private OperationLogManger operationLogManger;
    /**
     * 白名单正则
     */
    private List<Pattern> whitelistPatterns;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        // 清空上下文用户
        UserContext.remove();
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        // 是否白名单
        if (this.isWhiteUrlMatch(request.getRequestURI())) {
            // 放行
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }
        // userId
        String userId = request.getHeader(Constants.X_THEMIS_ID);
        // token
        String token = request.getHeader(Constants.X_THEMIS_TOKEN);
        log.debug("userId:{},token:{}", userId, token);
        try {
            // 获取登录用户
            SysUserBO sysUserBO = sysLoginManger.getLoginUserByToken(userId, token);
            if (sysUserBO == null) {
                // 未登录
                ErrorResponse errorResponse = new ErrorResponse(HttpStatus.UNPROCESSABLE_ENTITY.value(),
                        ResponseCode.NO_LOGIN_ERROR.getCode(), ResponseCode.NO_LOGIN_ERROR.getMsg(), null);
                response.setStatus(errorResponse.getStatus());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                // 返回
                response.getWriter().write(JsonUtil.writeValueAsString(errorResponse));
                // 添加操作日志
                this.addOperationLog(userId, token);
                return;
            }
            // 存在等了用户，设置上下文用户
            UserContext.set(sysUserBO);
            // 续期登录用户缓存
            this.renewalLoginUserCache(sysUserBO);
        } catch (CjjException e) {
            // 检查异常
            log.warn("warn", e);
            response.setStatus(e.getHttpStatus());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(JsonUtil.writeValueAsString(e));
            // 添加操作日志
            this.addOperationLog(userId, token);
            return;
        } catch (Exception e) {
            // 未知异常
            log.error("error", e);
            ErrorResponse errorResponse = new ErrorResponse(HttpStatus.UNPROCESSABLE_ENTITY.value(),
                    ResponseCode.VALID_LOGIN_ERROR.getCode(), ResponseCode.VALID_LOGIN_ERROR.getMsg(), null);
            response.setStatus(errorResponse.getStatus());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(JsonUtil.writeValueAsString(errorResponse));
            // 添加操作日志
            this.addOperationLog(userId, token);
            return;
        }
        // 放行
        filterChain.doFilter(servletRequest, servletResponse);
        // 移除上下文
        UserContext.remove();
    }

    @Override
    public void afterPropertiesSet() {
        // 初始化白名单
        this.initWhiteList();
    }

    /**
     * 登录用户-续期缓存
     *
     * @param sysUserBO 登录用户
     */
    private void renewalLoginUserCache(SysUserBO sysUserBO) {
        try {
            // 续期
            sysLoginManger.renewalLoginUserCache(sysUserBO);
        } catch (Exception e) {
            log.error("expireLoginUserCache fail", e);
        }
    }

    /**
     * 白名单url是否匹配
     *
     * @param requestUrl requestUrl
     * @return boolean true 是 false 否
     */
    private boolean isWhiteUrlMatch(String requestUrl) {
        // 获取白名单
        UrlFilterConfig urlFilterConfig = configs.getUrlFilterConfig();
        // 白名单
        Set<String> whiteList = urlFilterConfig.getWhiteList();
        // 当配置发生变化时，重新初始化
        if (whitelistPatterns.size() != whiteList.size()) {
            // 初始化
            this.initWhiteList();
        }
        // 匹配
        return whitelistPatterns.stream()
                .anyMatch(pattern -> {
                    Matcher matcher = pattern.matcher(requestUrl);
                    return matcher.matches();
                });
    }

    /**
     * 初始化白名单正则
     */
    private void initWhiteList() {
        // 获取白名单
        UrlFilterConfig urlFilterConfig = configs.getUrlFilterConfig();
        Set<String> whiteList = urlFilterConfig.getWhiteList();
        log.info("initWhiteList,whiteList:{}", whiteList);
        if (CollectionUtils.isEmpty(whiteList)) {
            // 无配置
            whitelistPatterns = Collections.emptyList();
            return;
        }
        // 遍历
        whitelistPatterns = whiteList.parallelStream().map(patternStr -> {
                    try {
                        // 编译
                        return Pattern.compile(patternStr);
                    } catch (Exception e) {
                        log.error("compile pattern error,patternStr:{}", patternStr, e);
                        return null;
                    }
                })
                // 过滤掉空的
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 添加操作日志
     *
     * @param userId userId
     */
    private void addOperationLog(String userId, String token) {
        if (StringUtils.isBlank(token)) {
            return;
        }
        // 添加登录失效日志
        Map<String, String> param = new HashMap<>(1);
        param.put("userId", Optional.ofNullable(userId).orElse(StringUtils.EMPTY));
        operationLogManger.addOperationLog(LogOperation.LOGIN_EXPIRATION, param);
    }
}

package cn.fintecher.fplms.service.config;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.RequestHeaderUtil;
import cn.fintecher.fplms.common.vo.ResourceAuthVo;
import cn.fintecher.fplms.entity.managentment.SysLog;
import cn.fintecher.fplms.service.auth.UserAuthComponent;
import cn.fintecher.fplms.service.repository.SysLogRepo;
import cn.fintecher.fplms.service.utils.AddressUtils;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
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
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;




/**
 * @ClassName ResourceCodeBasedAuthInterceptor
 * @Description:
 * @Auther: Administrator
 * @Date: 2021/10/23 20:48
 * @Version: 1.0.0
 */
@Component
public class ResourceAuthInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(ResourceAuthInterceptor.class);
    //请求开始时间标识
    private static final String LOGGER_SEND_TIME = "_send_time";
    //请求日志实体标识
    private static final String LOGGER_ENTITY = "_logger_entity";
    @Autowired
    private RedisTemplate<String, Object> redisTemplateTemplate;
    @Autowired
    private SysLogRepo sysLogRepo;
    @Autowired
    private Configs configs;
    private UserAuthComponent userAuthComponent;

    public ResourceAuthInterceptor(RedisTemplate<String, Object> inJacksonObjectRedisTemplate, SysLogRepo sysLogRepo, Configs configs, UserAuthComponent userAuthComponent) {
        this.redisTemplateTemplate = inJacksonObjectRedisTemplate;
        this.sysLogRepo = sysLogRepo;
        this.configs = configs;
        this.userAuthComponent = userAuthComponent;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        // 只有当权限校验通过，不抛出异常的时候才能通过
        return checkRolePermission(request, response, method);
    }

    private Boolean checkRolePermission(HttpServletRequest request, HttpServletResponse response, Method method) throws Exception {
        Integer isVerticalAuthSwitch = configs.getIsVerticalAuthSwitch();
        if (null == isVerticalAuthSwitch || isVerticalAuthSwitch == 0) {
            return true;
        }

        Boolean otherChackVertical;
        long dt = System.currentTimeMillis();
        String accessToken = request.getHeader("X-UserToken");
        if (StringUtils.isBlank(accessToken)) {
            LOGGER.debug("用户未登录:{}", RequestHeaderUtil.getHeaderInfo(request));
            throw new CjjClientException(403,ErrorResponseConstant.USER_NOT_LOGIN_CODE,
                    ErrorResponseConstant.USER_NOT_LOGIN_MSG);
        }
        // 不存在DB中的URL的处理
        otherChackVertical = getChackVertical(request);
        LOGGER.debug("本次{}请求url的结果:{}", dt, otherChackVertical);
        if (!Boolean.TRUE.equals(otherChackVertical)) {
            LOGGER.debug("这次：{}=={}及请求方式{}未记录在DB中", dt, request.getMethod(), request.getRequestURL());
            return true;
        }
        String userId = (String) redisTemplateTemplate.opsForValue().get(Constants.USER_ID_REDIS + accessToken);
        List<ResourceAuthVo> userResourcesVo = (List<ResourceAuthVo>) redisTemplateTemplate.opsForValue().get(Constants.USER_RESOURCE_REDIS + userId);

        if (null == userResourcesVo || userResourcesVo.isEmpty()) {
            LOGGER.debug("垂直越权-用户redis资源查询为空,用户id:{}", userId);
            response.setContentType("application/json;charset=UTF-8");
            response.sendError(Constants.RETURN_INFO_CODE, "你没有访问该资源的权限");
            extractedLog(request, userId);
            return false;
        }

        Boolean flag = checkUserResource(request, method, otherChackVertical, userResourcesVo);
        if (Boolean.FALSE.equals(flag)) {
            response.setContentType("application/json;charset=UTF-8");
            response.sendError(Constants.RETURN_INFO_CODE, "你没有访问该资源的权限");
            extractedLog(request, userId);
            return false;
        }
        return true;
    }

    private Boolean checkUserResource(HttpServletRequest request, Method method, Boolean otherChackVertical, List<ResourceAuthVo> userResources) {
        for (ResourceAuthVo r : userResources) {
            if (Boolean.TRUE.equals(otherChackVertical)) {
                if (null != request.getParameter("urlid")) {
                    if (r.getId().equals(Long.parseLong(request.getParameter("urlid")))) {
                        LOGGER.debug("公共URL验证：{}权限校验通过, 当前用户的资源列表为{},当前用户资源请求方式{}, 当前资源的code为{}", method.getName(), r.getRestUrl(), r.getRestMethod(), request.getRequestURL());
                        return true;
                    }
                } else {
                    if (!"".equals(r.getRestUrl()) && r.getRestUrl() != null && StringUtils.contains(request.getRequestURL().toString(), r.getRestUrl())) {
                        LOGGER.debug("独有URL验证：{}权限校验通过, 当前用户的资源列表为{},当前用户资源请求方式{}, 当前资源的code为{}", method.getName(), r.getRestUrl(), r.getRestMethod(), request.getRequestURL());
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 查询在日志必须检验的URL结果 不存在则返回 false
     *
     * @param request
     * @return
     */
    private Boolean getChackVertical(HttpServletRequest request) {
        List<ResourceAuthVo> resourceVoList = userAuthComponent.getResourceAuthVo();
        if (null == resourceVoList || resourceVoList.size() < 1) {
            return false;
        }
        for (ResourceAuthVo res : resourceVoList) {
            String requestUrlStr = request.getRequestURL().toString();
            String urlStr = requestUrlStr.substring(requestUrlStr.indexOf("/api"));
            if (!"".equals(res.getRestUrl()) && res.getRestUrl() != null
                    && urlContains(urlStr, res.getRestUrl())
                    && request.getMethod().equals(res.getRestMethod())) {
                LOGGER.debug("该{}及请求方式{}未记录在DB中", request.getMethod(), request.getRequestURL());
                return true;
            }
        }
        return false;
    }

    private boolean urlContains(String reqUri, String resUri) {
        if (resUri.contains("http")) {
            return reqUri.equalsIgnoreCase(resUri);
        }

        if (reqUri.contains("/") && resUri.contains("/")) {
            String[] resArray = resUri.split("/");
            String[] reqArray = reqUri.split("/");
            int resLength = resArray.length;

            if (reqArray.length == resLength) {
                return reqUri.equalsIgnoreCase(resUri);
            }

            String reqUriCheck = ArrayUtil.join(Arrays.stream(reqArray).limit(resLength).toArray(), "/");
            return reqUriCheck.equalsIgnoreCase(resUri);
        }

        return reqUri.equalsIgnoreCase(resUri);
    }

    /**
     * 保存日志
     *
     * @param request
     * @param userId 用户id
     */
    public void extractedLog(HttpServletRequest request, String userId) {
        //创建日志实体
        SysLog sysLog = new SysLog();
        //获取请求参数信息
        String param = JSON.toJSONString(request.getParameterMap(),
                SerializerFeature.DisableCircularReferenceDetect,
                SerializerFeature.WriteMapNullValue);
        //设置请求参数
        sysLog.setParams(param);
        // 设置IP地址
        sysLog.setIp(AddressUtils.getIpAddr(request));
        //设置请求方法,GET,POST...
        sysLog.setMethod(request.getMethod());
        //设置请求路径
        sysLog.setUrl(request.getRequestURI());
        //设置请求开始时间
        request.setAttribute(LOGGER_SEND_TIME, System.currentTimeMillis());
        //设置请求实体到request内，方便afterCompletion方法调用
        request.setAttribute(LOGGER_ENTITY, sysLog);
        //当前时间
        long currentTime = System.currentTimeMillis();
        //请求开始时间
        long time = Long.parseLong(request.getAttribute(LOGGER_SEND_TIME).toString());
        //获取本次请求日志实体
        UserModel userModel = (UserModel) redisTemplateTemplate.opsForValue().get("user:entity:" + userId);
        if (null != userModel) {
            sysLog.setUserId(null != userModel.getUserId() ? userModel.getUserId() : 0);
            sysLog.setUserName(StringUtils.isNotEmpty(userModel.getUserName()) ? userModel.getUserName() : "未知");
            sysLog.setRealName(StringUtils.isNotEmpty(userModel.getRealName()) ? userModel.getRealName() : "未知");
        } else {
            sysLog.setUserName("未知");
            sysLog.setUserName("未知");
        }
        //设置请求时间差
        sysLog.setTime((currentTime - time) + "ms");
        sysLogRepo.save(sysLog);
    }
}

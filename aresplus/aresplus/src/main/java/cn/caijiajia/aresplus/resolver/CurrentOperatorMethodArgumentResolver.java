package cn.caijiajia.aresplus.resolver;

import cn.caijiajia.aresplus.annotation.CurrentOperator;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.collectionbase.enums.DepartmentType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;
import org.springframework.core.MethodParameter;
import org.springframework.data.redis.core.BoundValueOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import javax.annotation.Resource;
import java.util.*;

/**
 *  @author
 * Created by ChenChang on 2018/9/4.
 */


@Slf4j
public class CurrentOperatorMethodArgumentResolver implements HandlerMethodArgumentResolver {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().isAssignableFrom(UserModel.class)
                && parameter.hasParameterAnnotation(CurrentOperator.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        String accessToken = webRequest.getHeader("X-UserToken");
        String userId = JSON.parseObject(stringRedisTemplate.opsForValue().get("user:id:" + accessToken), String.class) ;
        BoundValueOperations<String, String> boundValueOps = stringRedisTemplate.boundValueOps("user:entity:" + userId);
        JSONArray jsonArray = JSONArray.parseArray(boundValueOps.get());

        if (Objects.isNull(jsonArray)) {
            throw new CjjClientException(HttpStatus.SC_FORBIDDEN, ErrorResponseConstant.USER_AUTO_LOGOUT_CODE,
                    ErrorResponseConstant.USER_AUTO_LOGOUT_MSG);
        }

        UserModel userModel = null;
        try{
            JSONObject userModelHashMap = (JSONObject) jsonArray.get(1);
            userModel = getUserModel(userId, userModelHashMap);

        }catch (Exception e){
            log.error("error,userId:{}", userId, e);
            throw new CjjClientException(ErrorResponseConstant.USER_AUTO_USER_DATA_ERROR_CODE,
                    ErrorResponseConstant.USER_AUTO_USER_DATA_ERROR_MSG,e);
        }
        if(null == userModel){
            throw new CjjClientException(ErrorResponseConstant.USER_AUTO_USER_DATA_NULL_CODE,
                    ErrorResponseConstant.USER_AUTO_USER_DATA_NULL_MSG);
        }

        return userModel;

    }

    /**
     * 反序列化
     * 受限于 ares Redis 的序列化方式，ares 在序列化时写入了全类名，此处无法做到直接映射。
     * 有一下两种解决方式：1. 需要 ares 执行技术改造。 2.引入 Ares 类包，这会导致 应用互相依赖
     * @param userId
     * @param userModelHashMap
     * @return
     */
    private UserModel getUserModel(String userId, JSONObject userModelHashMap) {

        JSONArray deptIds = null;
        List<Long> deptIdList = new ArrayList<>();
        List<Long> dataAuthDeptIds = null;
        JSONArray deptAllUserId = null;
        List<Long> deptAllUserIdList = new ArrayList<>();
        JSONArray roleIds = null;
        Set<Long> roleIdSet = new HashSet<>();

        if(null == userModelHashMap){
            log.warn(ErrorResponseConstant.USER_AUTO_USER_DATA_NULL_MSG + "userModelHashMap: {}", userModelHashMap);
            return null;
        }

        if (null == userId || null == userModelHashMap.get("isAdmin") || null == userModelHashMap.get("deptIds") ||
                null == userModelHashMap.get("token") || null == userModelHashMap.get("selectTenantCode")) {
            log.warn(ErrorResponseConstant.USER_AUTO_USER_DATA_NULL_MSG + "userModelHashMap: {}", userModelHashMap);
            return null;
        }

        if (Objects.nonNull(userModelHashMap.get("deptIds"))) {
            deptIds = JSON.parseArray(userModelHashMap.get("deptIds").toString()).getJSONArray(1);
        }
        if (!CollectionUtils.isEmpty(deptIds)) {
            for (Object o : deptIds) {
                deptIdList.add(Long.valueOf(o.toString()));
            }
        }

        if(null != userModelHashMap.get("dataAuthDeptIds")){
            dataAuthDeptIds = JsonUtil.readValue(((JSONArray) userModelHashMap.get("dataAuthDeptIds")).get(1).toString(), new TypeReference<List<Long>>() {
            });
        }

        if(Objects.nonNull(userModelHashMap.get("deptAllUserId"))){
            deptAllUserId = JSON.parseArray(userModelHashMap.get("deptAllUserId").toString()).getJSONArray(1);
        }
        if(!CollectionUtils.isEmpty(deptAllUserId)){
            for (Object o : deptAllUserId) {
                deptAllUserIdList.add(Long.valueOf(o.toString()));
            }
        }
        if (Objects.nonNull(userModelHashMap.get("roleIds"))) {
            roleIds = JSON.parseArray(userModelHashMap.get("roleIds").toString()).getJSONArray(1);
        }
        if (!CollectionUtils.isEmpty(roleIds)) {
            for (Object o : roleIds) {
                roleIdSet.add(Long.valueOf(o.toString()));
            }
        }
        UserModel userModel = UserModel.builder()
                .userId(Long.parseLong(userId))
                .deptIds(deptIdList)
                .isAdmin((Integer) userModelHashMap.get("isAdmin"))
                .token(userModelHashMap.get("token").toString())
                .selectTenantCode(userModelHashMap.get("selectTenantCode").toString())
                .deptId(Long.parseLong(userModelHashMap.get("deptId").toString()))
                .dataAuth(userModelHashMap.get("dataAuth") == null ? null : userModelHashMap.get("dataAuth").toString())
                .dataAuthDeptIds(dataAuthDeptIds)
                .userName(userModelHashMap.get("userName").toString())
                .deptAllUserId(deptAllUserIdList)
                .realName(userModelHashMap.get("realName").toString())
                .handCode(userModelHashMap.get("handCode").toString())
                .uid(Objects.nonNull(userModelHashMap.get("uid")) ? userModelHashMap.get("uid").toString() : null)
                .roleIds(roleIdSet)
                .departmentType(INameConvertEnumUtils.convertToEnum(DepartmentType.class, userModelHashMap.getString("departmentType")))
                .build();
        return userModel;
    }

}

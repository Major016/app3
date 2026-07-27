package cn.fintecher.fplms.service.auth;

import cn.fintecher.fplms.common.enums.ResourceType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.vo.ResourceAuthVo;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.repository.RoleRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * The type User auth component.
 */
@Slf4j
@Component
public class UserAuthComponent {
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AuthRedisComponent authRedisComponent;
    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    /**
     * 缓存资源
     */
    private volatile static List<ResourceAuthVo> RESOURCE_VO_LIST;
    private static final String CACHE_USER_PREFIX = "ares.hor.auth.user.res-";

    /**
     * 查询用户的部门组织架构树
     *
     * @param userId the user id
     * @return department
     */
    public Department findUserDept(Long userId) {
        // 查询当前用户名下部门信息
        Optional<User> one = userRepository.findOne(QUser.user.id.eq(userId));
        if (one.isPresent()) {
            User user = one.get();
            return user.getDepartment();
        }

        return null;
    }

    // 综合查询权限
    private static final Long synthesizeQueryId = 12101L;
    // Inbound查询权限
    private static final Long inBoundQuery = 12104L;
    // 电催个人案件池
    private static final Long telPersonQuery = 202L;
    // 电催团队案件池
    private static final Long telTeamQuery = 203L;
    // 电催全部案件池
    private static final Long telAllQuery = 206L;
    // 委外团队案件池
    private static final Long outTeamQuery = 25155L;
    // 委外个人案件池
    private static final Long outPersonQuery = 25156L;

    // 调解个人案件池
    private static final Long medPersonQuery = 906L;
    // 调解团队案件池
    private static final Long medTeamQuery = 942L;
    // 调解全部案件池
    private static final Long medAllQuery = 990L;

    // 综合查询-注记
    private static final Long synRemark = 12101002L;
    // 电催工作台-注记
    private static final Long telRemark = 15001006L;
    // 委外工作台-注记
    private static final Long outRemark = 16001006L;

    /**
     * Find user auth user auth.
     *
     * @param userModel the user model
     * @return the user auth
     */
    public UserAuth findUserAuth(UserModel userModel) {
        UserAuth userAuth = findUserAuthByRedis(userModel);
        if (null == userAuth) {
            return saveUserAuthToRedis(userModel);
        }

        return userAuth;
    }

    /**
     * Find user auth by redis user auth.
     *
     * @param userModel the user model
     * @return the user auth
     */
    public UserAuth findUserAuthByRedis(UserModel userModel) {
        UserAuth userAuth = new UserAuth();
        Set<Long> roleIdSet = userModel.getRoleIds();
        if (roleIdSet.isEmpty()) {
            return userAuth;
        }

        String key = CACHE_USER_PREFIX + userModel.getUserId();
        Boolean hasKey = authRedisComponent.hasKey(key);
        if (!hasKey) {
            return null;
        }

        String value = authRedisComponent.getValue(key);
        JSONArray jsonArray = JSON.parseArray(value);

        jsonArray.forEach(resource -> {
            if (Objects.equals(resource.toString(), synthesizeQueryId.toString())) {
                userAuth.setSynthesizeQuery(true);
            }
            if (Objects.equals(resource.toString(), inBoundQuery.toString())) {
                userAuth.setInBoundQuery(true);
            }
            if (Objects.equals(resource.toString(), telAllQuery.toString())) {
                userAuth.setTelAllQuery(true);
            }
            if (Objects.equals(resource.toString(), telTeamQuery.toString())) {
                userAuth.setTelTeamQuery(true);
            }
            if (Objects.equals(resource.toString(), telPersonQuery.toString())) {
                userAuth.setTelPersonQuery(true);
            }
            if (Objects.equals(resource.toString(), outTeamQuery.toString())) {
                userAuth.setOutTeamQuery(true);
            }
            if (Objects.equals(resource.toString(), outPersonQuery.toString())) {
                userAuth.setOutPersonQuery(true);
            }
            // 调解个人
            if (Objects.equals(resource.toString(), medPersonQuery.toString())) {
                userAuth.setMedPersonQuery(true);
            }
            // 调解团队
            if (Objects.equals(resource.toString(), medTeamQuery.toString())) {
                userAuth.setMedTeamQuery(true);
            }
            // 调解全部
            if (Objects.equals(resource.toString(), medAllQuery.toString())) {
                userAuth.setMedAllQuery(true);
            }
        });

        return userAuth;
    }

    /**
     * Find user auth by db user auth.
     *
     * @param userModel the user model
     * @return the user auth
     */
    public UserAuth findUserAuthByDb(UserModel userModel) {
        UserAuth userAuth = new UserAuth();
        Set<Long> roleIdSet = userModel.getRoleIds();
        if (roleIdSet.isEmpty()) {
            return userAuth;
        }

        Set<Long> resourceIdSet = new HashSet<>();
        roleIdSet.forEach(roleId -> {
            Optional<Role> byId = roleRepository.findById(roleId);
            if (byId.isPresent()) {
                Role role = byId.get();
                Set<Resource> resources = role.getResources();

                resources.forEach(resource -> {
                    if (resource.getType().equals(ResourceType.MENU)) {
                        if (Objects.equals(resource.getId(), synthesizeQueryId)) {
                            userAuth.setSynthesizeQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                        if (Objects.equals(resource.getId(), inBoundQuery)) {
                            userAuth.setInBoundQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                        if (Objects.equals(resource.getId(), telAllQuery)) {
                            userAuth.setTelAllQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                        if (Objects.equals(resource.getId(), telTeamQuery)) {
                            userAuth.setTelTeamQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                        if (Objects.equals(resource.getId(), telPersonQuery)) {
                            userAuth.setTelPersonQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                        if (Objects.equals(resource.getId(), outTeamQuery)) {
                            userAuth.setOutTeamQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                        if (Objects.equals(resource.getId(), outPersonQuery)) {
                            userAuth.setOutPersonQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                        // 调解个人
                        if (Objects.equals(resource.getId(), medPersonQuery)) {
                            userAuth.setMedPersonQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                        // 调解团队
                        if (Objects.equals(resource.getId(), medTeamQuery)) {
                            userAuth.setMedTeamQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                        // 调解全部
                        if (Objects.equals(resource.getId(), medAllQuery)) {
                            userAuth.setMedAllQuery(true);
                            resourceIdSet.add(resource.getId());
                        }
                    }
                });

            }
        });

        userAuth.setResourceIdSet(resourceIdSet);
        return userAuth;
    }

    /**
     * Save user auth to redis.
     *
     * @param userAuth  the user auth
     * @param userModel the user model
     */
    public void saveUserAuthToRedis(UserAuth userAuth, UserModel userModel) {
        // 保存数据进redis
        Set<Long> resourceIdSet = userAuth.getResourceIdSet();
        String value = JSON.toJSONString(resourceIdSet);
        String key = CACHE_USER_PREFIX + userModel.getUserId();
        authRedisComponent.setDataToRedis(key, value);
    }

    /**
     * Save user auth to redis user auth.
     *
     * @param userModel the user model
     * @return the user auth
     */
    public UserAuth saveUserAuthToRedis(UserModel userModel) {
        UserAuth userAuth = findUserAuthByDb(userModel);

        // 异步保存进redis
        new Thread(() -> saveUserAuthToRedis(userAuth, userModel)).start();
        return userAuth;
    }

    /**
     * Save user auth to redis.
     *
     * @param userId the user id
     * @param roles  the roles
     */
    public void saveUserAuthToRedis(Long userId, Set<Role> roles) {
        Set<Long> resourceIdSet = new HashSet<>();

        roles.forEach(role -> {
            Set<Resource> resources = role.getResources();

            resources.forEach(resource -> {
                if (resource.getType().equals(ResourceType.MENU)) {
                    if (Objects.equals(resource.getId(), synthesizeQueryId)) {
                        resourceIdSet.add(resource.getId());
                    }
                    if (Objects.equals(resource.getId(), inBoundQuery)) {
                        resourceIdSet.add(resource.getId());
                    }
                    if (Objects.equals(resource.getId(), telAllQuery)) {
                        resourceIdSet.add(resource.getId());
                    }
                    if (Objects.equals(resource.getId(), telTeamQuery)) {
                        resourceIdSet.add(resource.getId());
                    }
                    if (Objects.equals(resource.getId(), telPersonQuery)) {
                        resourceIdSet.add(resource.getId());
                    }
                    if (Objects.equals(resource.getId(), outTeamQuery)) {
                        resourceIdSet.add(resource.getId());
                    }
                    if (Objects.equals(resource.getId(), outPersonQuery)) {
                        resourceIdSet.add(resource.getId());
                    }
                    // 调解个人
                    if (Objects.equals(resource.getId(), medPersonQuery)) {
                        resourceIdSet.add(resource.getId());
                    }
                    // 调解团队
                    if (Objects.equals(resource.getId(), medTeamQuery)) {
                        resourceIdSet.add(resource.getId());
                    }
                    // 调解全部
                    if (Objects.equals(resource.getId(), medAllQuery)) {
                        resourceIdSet.add(resource.getId());
                    }
                }
            });
        });

        String key = CACHE_USER_PREFIX + userId;
        String value = JSON.toJSONString(resourceIdSet);
        authRedisComponent.setDataToRedis(key, value);
    }

    /**
     * Del user resource.
     *
     * @param userId the user id
     */
    public void delUserResource(Long userId) {
        String key = CACHE_USER_PREFIX + userId;
        authRedisComponent.deleteKey(key);
    }

    /**
     * 获取资源
     *
     * @return List<ResourceAuthVo> resource auth vo
     */
    public List<ResourceAuthVo> getResourceAuthVo() {
        if (CollectionUtils.isEmpty(RESOURCE_VO_LIST)) {
            synchronized (this) {
                if (CollectionUtils.isEmpty(RESOURCE_VO_LIST)) {
                    try {
                        RESOURCE_VO_LIST = (List<ResourceAuthVo>) jacksonObjectRedisTemplate.opsForValue().get(Constants.YES_RESOURCE_REDIS);
                        log.debug("get from redis,key:{}", Constants.YES_RESOURCE_REDIS);
                    } catch (Exception e) {
                        log.error("failed to get resource from redis", e);
                        RESOURCE_VO_LIST = new ArrayList<>();
                    }
                }
            }
        }
        return RESOURCE_VO_LIST;
    }

    /**
     * 更新资源
     *
     * @param resourceAuthVoList 资源
     */
    public void setResourceAuthVo(List<ResourceAuthVo> resourceAuthVoList) {
        RESOURCE_VO_LIST = resourceAuthVoList;
        jacksonObjectRedisTemplate.opsForValue().set(Constants.YES_RESOURCE_REDIS, resourceAuthVoList);
        log.debug("set memory and redis,key:{}", Constants.YES_RESOURCE_REDIS);
    }

}

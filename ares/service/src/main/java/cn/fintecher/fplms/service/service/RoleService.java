package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.OperationTypeEnum;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.OperatorUtil;
import cn.fintecher.fplms.common.vo.ResourceAuthVo;
import cn.fintecher.fplms.entity.domain.PlcRoleDataAuth;
import cn.fintecher.fplms.entity.domain.PlcRoleTenant;
import cn.fintecher.fplms.entity.domain.RoleConstantRelation;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.RoleModel;
import cn.fintecher.fplms.service.model.request.AddUserRoleRequest;
import cn.fintecher.fplms.service.model.request.RoleAllotAuthRequest;
import cn.fintecher.fplms.service.model.request.RoleBatchAllotAuthRequest;
import cn.fintecher.fplms.service.model.request.RoleCopyRequest;
import cn.fintecher.fplms.service.model.response.ResourceResponse;
import cn.fintecher.fplms.service.model.response.RoleAuthResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.hutool.core.lang.Pair;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.transaction.Transactional;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Author: qijigui
 * @Date: 2018-09-12 12:01
 * @Description:
 */
@Service
public class RoleService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ResourceService resourceService;
    @Autowired
    private TenantService tenantService;
    @Autowired
    private ConstantConfigService constantConfigService;
    @Autowired
    private UserRoleRepository userRoleRepository;
    @Autowired
    private PlcRoleTenantRepository plcRoleTenantRepository;
    @Autowired
    private PlcRoleDataAuthRepository plcRoleDataAuthRepository;
    @Autowired
    private RoleResourceRepository roleResourceRepository;
    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;
    @javax.annotation.Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Value("${overdue.time}")
    private Integer overdueTime;
    @javax.annotation.Resource
    private Configs configs;

    @Async
    public void refreshRoleResourceCache() {
        List<Role> roleRepositoryAll = roleRepository.findAll();
        Multimap<Long, Set<ResourceResponse>> roleModelListMultimap = ArrayListMultimap.create();
        roleRepositoryAll.forEach(e -> {
            RoleModel roleModel = modelMapper.map(e, RoleModel.class);
            Type resourceType = new TypeToken<Set<ResourceResponse>>() {
            }.getType();
            Set<ResourceResponse> resourceResponses = modelMapper.map(e.getResources(), resourceType);
            roleModelListMultimap.put(roleModel.getId(), resourceResponses);
            jacksonObjectRedisTemplate.opsForValue().set(Constants.ROLE_RESOURCES_REDIS + e.getId(), resourceResponses, 1, TimeUnit.MINUTES);
            logger.info("refresh, roleId:{}", e.getId());
        });
    }

    public void getUserResource(Long userId, int ov) {
        List<ResourceAuthVo> resourceAuthVoList = new ArrayList<>();
        Set<Long> roleIds = new HashSet<>();
        List<Long> userRoleList = userRoleRepository.getUserIdAndRoleList(userId);
        roleIds.addAll(userRoleList);
        List<Resource> lsitResource = resourceService.getAllByResource("Y", new ArrayList<>(roleIds));
        List<Long> dependenciesList = new ArrayList<>();
        if (lsitResource != null && lsitResource.size() > 0) {
            HashSet hs;
            for (Resource res: lsitResource) {
                if (res.getDependencies() != null) {
                    // 比较依赖接口|依赖CODE|依赖ID “,“分隔 Join interface
                    String[] joinInterfaces = res.getDependencies().split(",");
                    if (joinInterfaces != null) {
                        for (String str: joinInterfaces) {
                            if (!"".equals(str)) {
                                dependenciesList.add(Long.parseLong(str));
                            }
                        }
                    }
                }
            }
            if (dependenciesList.size() > 0) {
                List<Resource> dependenciesResource = resourceService.getDependenciesByResource("Y", dependenciesList.size() == 0 ? null :dependenciesList);
                lsitResource.addAll(dependenciesResource);
                hs = new HashSet(lsitResource);
                lsitResource.clear();
                lsitResource.addAll(hs);
            }
            for (Resource res: lsitResource) {
                ResourceAuthVo vo = new ResourceAuthVo();
                vo.setId(res.getId());
                vo.setName(res.getName());
                vo.setIsAuthentication(res.getIsAuthentication());
                vo.setRestMethod(res.getRestMethod());
                vo.setRestUrl(res.getRestUrl());
                resourceAuthVoList.add(vo);
            }
        }
        jacksonObjectRedisTemplate.opsForValue().set(Constants.USER_RESOURCE_REDIS + userId, resourceAuthVoList != null ? resourceAuthVoList : null, ov, TimeUnit.MINUTES);
    }

    public void addUserRole(AddUserRoleRequest req) {
        List<Long> userIds = req.getUserIds();
        Long roleId = req.getRoleId();
        if (!CollectionUtils.isEmpty(userIds)) {
            for (Long userId : userIds) {
                boolean exists = userRoleRepository.exists(QUserRole.userRole.userId.eq(userId).and(QUserRole.userRole.roleId.eq(roleId)));
                if(!exists){
                    userRoleRepository.saveRole(userId, roleId);
                    getUserResource(userId, overdueTime);
                }
            }
        }
    }

    /**
     * 删除角色，校验所删除的角色是否最后一个角色
     * @param userIds
     * @param roleId
     * @return
     */
    public String checkLastRole(List<Long> userIds, long roleId) {
        List<Long> userIdList = Lists.newArrayList();
        userIds.forEach(v -> userIdList.add(v));
        StringJoiner joiner = new StringJoiner(",");
        Iterable<User> users = userRepository.findAll(QUser.user.id.in(userIdList).and(QUser.user.roles.any().id.ne(roleId)));
        List<User> userList = IterableUtils.toList(users);
        if (!CollectionUtils.isEmpty(userList)) {
            if (userList.size() != userIdList.size()) {
                List<Long> ids = userList.stream().map(u -> u.getId()).collect(Collectors.toList());
                userIdList.removeAll(ids);
            }else {
                return joiner.toString();
            }
        }
        List<User> allById = userRepository.findAllById(userIdList);
        allById.forEach(u -> joiner.add(u.getRealName()));
        return joiner.toString();
    }

    /**
     * 获取角色资源权限
     *
     * @param roleId roleId
     * @return RoleAuthResponse
     */
    public RoleAuthResponse getAuthByRoleId(Long roleId) {
        RoleAuthResponse response = new RoleAuthResponse();
        response.setResources(this.getResourceByRoleId(roleId));
        response.setDataAuth(plcRoleDataAuthRepository.queryDataAuthByRoleId(roleId));
        return response;
    }

    /**
     * 获取角色资源
     *
     * @param roleId 角色Id
     * @return List<ResourceResponse>
     */
    public List<ResourceResponse> getResourceByRoleId(Long roleId) {
        Iterable<Role> roleIterable = roleRepository.findAll(QRole.role.id.eq(roleId));
        List<ResourceResponse> resourceResponseList = new ArrayList<>();
        roleIterable.forEach(e -> resourceResponseList.addAll(modelMapper.map(e.getResources(), new TypeToken<Set<ResourceResponse>>() {
        }.getType())));
        return resourceResponseList;
    }

    /**
     * 复制角色
     *
     * @param roleCopyRequest roleCopyRequest
     * @param userModel userModel
     */
    @Transactional(rollbackOn = Exception.class)
    public void copyRole(RoleCopyRequest roleCopyRequest, UserModel userModel) {
        Long sourceRoleId = roleCopyRequest.getSourceRoleId();
        String roleName = roleCopyRequest.getRoleName();
        this.checkBeforeCopyRole(roleName);
        Role sourceRole = roleRepository.findById(sourceRoleId)
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.ROLE_IS_NOT_EXIST_CODE, ErrorResponseConstant.ROLE_IS_NOT_EXIST_MSG));
        Long targetRoleId = this.copyNewRole(roleCopyRequest, userModel);
        this.copyNewRoleResource(sourceRole, targetRoleId);
        this.copyNewRoleConstantRelation(sourceRoleId, targetRoleId, userModel);
        this.copyNewRoleTenant(sourceRoleId, targetRoleId);
        this.copyNewRoleDataAuth(sourceRoleId, targetRoleId);
    }

    /**
     * 校验-复制角色
     *
     * @param roleName roleName
     */
    private void checkBeforeCopyRole(String roleName) {
        boolean roleNameExists = roleRepository.exists(QRole.role.roleName.eq(roleName));
        if (roleNameExists) {
            throw new CjjClientException(ErrorResponseConstant.ROLE_NAME_IS_EXIST_CODE, ErrorResponseConstant.ROLE_NAME_IS_EXIST_MSG);
        }
    }

    /**
     * 复制角色
     *
     * @param roleCopyRequest req
     * @param userModel 用户
     * @return Long
     */
    private Long copyNewRole(RoleCopyRequest roleCopyRequest, UserModel userModel) {
        Date now = new Date();
        Role targetRole = new Role();
        targetRole.setRoleName(roleCopyRequest.getRoleName());
        targetRole.setRoleStatus(roleCopyRequest.getRoleStatus());
        if (!OperatorUtil.isAdministrator(userModel)) {
            targetRole.setCompanyCode(userModel.getCompanyCode());
        }
        targetRole.setDescription(roleCopyRequest.getDescription());
        targetRole.setUpdateRealName(userModel.getRealName());
        targetRole.setUpdateTime(now);
        targetRole.setUpdateUserId(userModel.getUserId());
        targetRole.setTimeCreated(now);
        targetRole.setTimeModified(now);
        targetRole.setOperatorId(userModel.getUserId());
        targetRole.setOperatorRealName(userModel.getRealName());
        targetRole.setOperatorCode(userModel.getUserCode());
        targetRole.setCreateTime(now);
        targetRole.setCreatedAt(now);
        targetRole.setUpdatedAt(now);
        roleRepository.save(targetRole);
        return targetRole.getId();
    }

    /**
     * 复制角色资源
     *
     * @param sourceRole 原角色
     * @param targetRoleId 目标角色
     */
    private void copyNewRoleResource(Role sourceRole, Long targetRoleId) {
        Set<Resource> resourceSet = sourceRole.getResources();
        if (CollectionUtils.isEmpty(resourceSet)) {
            return;
        }
        List<RoleResource> roleResourceList = resourceSet.stream().map(resource -> {
            RoleResource roleResource = new RoleResource();
            roleResource.setRoleId(targetRoleId);
            roleResource.setResoId(resource.getId());
            return roleResource;
        }).collect(Collectors.toList());
        roleResourceRepository.saveAll(roleResourceList);
    }

    /**
     * 复制角色常量
     *
     * @param sourceRoleId 原角色
     * @param targetRoleId 目标角色
     * @param userModel userModel
     */
    private void copyNewRoleConstantRelation(Long sourceRoleId, Long targetRoleId, UserModel userModel) {
        List<RoleConstantRelation> roleConstantRelationList = constantConfigService.constantRelationByRoleId(sourceRoleId);
        if (CollectionUtils.isEmpty(roleConstantRelationList)) {
            return;
        }
        List<String> paramCodeList = roleConstantRelationList.stream().map(RoleConstantRelation::getParamCode).collect(Collectors.toList());
        constantConfigService.saveRoleConstantRelation(targetRoleId, paramCodeList, userModel);
    }

    /**
     * 复制角色租户
     *
     * @param sourceRoleId 原角色
     * @param targetRoleId 目标角色
     */
    private void copyNewRoleTenant(Long sourceRoleId, Long targetRoleId) {
        List<String> tenants = plcRoleTenantRepository.findTenantsByRoleId(sourceRoleId);
        if (CollectionUtils.isEmpty(tenants)) {
            return;
        }
        List<PlcRoleTenant> plcRoleTenantList = tenants.stream().map(tenant -> {
            PlcRoleTenant plcRoleTenant = new PlcRoleTenant();
            plcRoleTenant.setTenantCode(tenant);
            plcRoleTenant.setRoleId(targetRoleId);
            return plcRoleTenant;
        }).collect(Collectors.toList());
        plcRoleTenantRepository.saveAll(plcRoleTenantList);
    }

    /**
     * 复制数据权限类型
     *
     * @param sourceRoleId 原来角色id
     * @param targetRoleId 目标角色id
     */
    private void copyNewRoleDataAuth(Long sourceRoleId, Long targetRoleId) {
        String authType = plcRoleDataAuthRepository.queryDataAuthByRoleId(sourceRoleId);
        if (StringUtils.isBlank(authType)) {
            return;
        }
        PlcRoleDataAuth plcRoleDataAuth = new PlcRoleDataAuth();
        plcRoleDataAuth.setAuthType(authType);
        plcRoleDataAuth.setRoleId(targetRoleId);
        plcRoleDataAuthRepository.save(plcRoleDataAuth);
    }

    /**
     * 批量操作角色资源权限
     *
     * @param request req
     * @param userModel userModel
     */
    @Transactional(rollbackOn = Exception.class)
    public void batchAllotRoleAuth(RoleBatchAllotAuthRequest request, UserModel userModel) {
        String operationType = request.getOperationType();
        List<Long> roleIds = request.getRoleIds();
        List<Long> resourceIds = request.getResourceIds();
        List<String> tenants = request.getTenants();
        List<String> contactRelations = request.getContactRelations();
        String dataAuth = request.getDataAuth();
        if (CollectionUtils.isEmpty(resourceIds) && CollectionUtils.isEmpty(tenants)
                && CollectionUtils.isEmpty(contactRelations) && StringUtils.isBlank(dataAuth)) {
            return;
        }
        if (OperationTypeEnum.ADD.name().equals(operationType)) {
            roleIds.forEach(roleId -> {
                this.updateRole(roleId, userModel);
                this.allotRoleDataAuth(roleId, dataAuth);
                this.allotRoleResourceWhenAdd(roleId, resourceIds);
                this.allotRoleTenantWhenAdd(roleId, tenants);
                this.allotRoleConstantRelationsWhenAdd(roleId, contactRelations, userModel);
            });
            return;
        }
        if (OperationTypeEnum.DEL.name().equals(operationType)) {
            this.allotRoleDataAuthWhenDel(dataAuth);
            roleIds.forEach(roleId -> {
                this.updateRole(roleId, userModel);
                this.allotRoleResourceWhenDel(roleId, resourceIds);
                this.allotRoleTenantWhenDel(roleId, tenants);
                this.allotRoleConstantRelationsWhenDel(roleId, contactRelations);
            });
        }
    }

    /**
     * 删除资源
     *
     * @param roleId 角色Id
     * @param resourceIds 资源
     */
    private void allotRoleResourceWhenDel(Long roleId, List<Long> resourceIds) {
        if (CollectionUtils.isEmpty(resourceIds)) {
            return;
        }
        roleResourceRepository.deleteByRoleIdAndResourceId(roleId, resourceIds);
    }

    /**
     * 删除角色租户
     *
     * @param roleId 角色Id
     * @param tenants 租户
     */
    private void allotRoleTenantWhenDel(Long roleId, List<String> tenants) {
        if (CollectionUtils.isEmpty(tenants)) {
            return;
        }
        tenantService.delTenantByRoleIdAndTenantCode(roleId, tenants);
    }

    /**
     * 删除角色常量
     *
     * @param roleId 角色Id
     * @param contactRelations 常量
     */
    private void allotRoleConstantRelationsWhenDel(Long roleId, List<String> contactRelations) {
        if (CollectionUtils.isEmpty(contactRelations)) {
            return;
        }
        List<RoleConstantRelation> roleConstantRelationList = constantConfigService.constantRelationByRoleIdAndParamCode(roleId, contactRelations);
        if (!CollectionUtils.isEmpty(roleConstantRelationList)) {
            roleConstantRelationList.forEach(relation -> relation.setIsDeleted((byte) 1));
            constantConfigService.updateRelation(roleConstantRelationList);
        }
    }

    /**
     * 分配角色数据权限类型
     *
     * @param dataAuth 数据权限类型
     */
    private void allotRoleDataAuthWhenDel(String dataAuth) {
        if (StringUtils.isNotBlank(dataAuth)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "不允许批量删除权限类型");
        }
    }

    /**
     * 分配角色资源
     *
     * @param roleId 角色Id
     * @param resourceIds 资源Id
     */
    private void allotRoleResourceWhenAdd(Long roleId, List<Long> resourceIds) {
        if (CollectionUtils.isEmpty(resourceIds)) {
            return;
        }
        List<Long> roleResourceIdList = roleResourceRepository.queryByRoleId(roleId);
        // 如果角色没有资源，则直接新增
        if (CollectionUtils.isEmpty(roleResourceIdList)) {
            this.addRoleResource(roleId, resourceIds);
            return;
        }
        // 过滤出新增的资源
        List<Long> missResourceIds = resourceIds.stream()
                .filter(resourceId -> !roleResourceIdList.contains(resourceId))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(missResourceIds)) {
            return;
        }
        // 新增资源
        this.addRoleResource(roleId, missResourceIds);
    }

    /**
     * 分配角色租户
     *
     * @param roleId 角色Id
     * @param tenants 租户
     */
    private void allotRoleTenantWhenAdd(Long roleId, List<String> tenants) {
        if (CollectionUtils.isEmpty(tenants)) {
            return;
        }
        List<String> roleTenantList = plcRoleTenantRepository.findTenantsByRoleId(roleId);
        // 如果角色没有租户，则直接新增
        if (CollectionUtils.isEmpty(roleTenantList)) {
            tenantService.setRoleTenant(roleId, tenants);
            return;
        }
        // 过滤出新增的资源
        List<String> missTenants = tenants.stream()
                .filter(tenantCode -> !roleTenantList.contains(tenantCode))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(missTenants)) {
            return;
        }
        tenantService.setRoleTenant(roleId, missTenants);
    }

    /**
     * 分配角色常量
     *
     * @param roleId 角色Id
     * @param contactRelations 常量
     * @param userModel 用户
     */
    private void allotRoleConstantRelationsWhenAdd(Long roleId, List<String> contactRelations, UserModel userModel) {
        if (CollectionUtils.isEmpty(contactRelations)) {
            return;
        }
        // 已经拥有的常量
        Set<String> roleConstantRelationCodeSet = constantConfigService.findParamCodeByRoleIdAndIsDeletedAndParamCodeIn(roleId, contactRelations);
        // 如果角色没有常量，则直接新增
        if (CollectionUtils.isEmpty(roleConstantRelationCodeSet)) {
            constantConfigService.saveRoleConstantRelation(roleId, contactRelations, userModel);
            return;
        }
        // 过滤出新增的常量
        List<String> missRoleConstantRelationList = contactRelations.stream()
                .filter(contactRelation -> !roleConstantRelationCodeSet.contains(contactRelation))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(missRoleConstantRelationList)) {
            return;
        }
        // 保存缺少的常量
        constantConfigService.saveRoleConstantRelation(roleId, missRoleConstantRelationList, userModel);
    }

    /**
     * 调整角色资源权限
     *
     * @param request req
     * @param userModel 用户
     */
    @Transactional(rollbackOn = Exception.class)
    public void allotRoleAuth(RoleAllotAuthRequest request, UserModel userModel) {
        Long roleId = request.getRoleId();
        List<Long> resourceIds = request.getResourceIds();
        List<String> tenants = request.getTenants();
        List<String> contactRelations = request.getContactRelations();
        String dataAuth = request.getDataAuth();
        this.updateRole(roleId, userModel);
        this.allotResource(roleId, resourceIds);
        this.allotRoleTenant(roleId, tenants);
        this.allotRoleConstantRelations(roleId, contactRelations, userModel);
        this.allotRoleDataAuth(roleId, dataAuth);
    }

    /**
     * 更新角色
     *
     * @param roleId 角色id
     * @param userModel 用户
     */
    private void updateRole(Long roleId, UserModel userModel) {
        int row = roleRepository.updateRole(userModel.getUserId(), userModel.getRealName(), new Date(), roleId);
        if (row == 0) {
            throw new CjjClientException(ErrorResponseConstant.ROLE_IS_NOT_EXIST_CODE, ErrorResponseConstant.ROLE_IS_NOT_EXIST_MSG);
        }
    }

    /**
     * 给角色分配资源
     *
     * @param roleId 角色id
     * @param resourceIds 资源Id
     */
    private void allotResource(Long roleId, List<Long> resourceIds) {
        roleResourceRepository.deleteByRoleId(roleId);
        if (!CollectionUtils.isEmpty(resourceIds)) {
            this.addRoleResource(roleId, resourceIds);
        }
    }

    /**
     * 给角色分配租户
     *
     * @param roleId 角色id
     * @param tenants 租户
     */
    private void allotRoleTenant(Long roleId, List<String> tenants) {
        tenantService.setTenantAndRole(roleId, tenants);
    }

    /**
     * 给角色分配常量
     *
     * @param roleId 角色id
     * @param contactRelations 常量
     * @param userModel 用户
     */
    private void allotRoleConstantRelations(Long roleId, List<String> contactRelations, UserModel userModel) {
        List<RoleConstantRelation> roleConstantRelationList = constantConfigService.constantRelationByRoleId(roleId);
        if (!CollectionUtils.isEmpty(roleConstantRelationList)) {
            List<RoleConstantRelation> deleteRoleConstantRelationList = roleConstantRelationList.stream()
                    .filter(roleConstantRelation -> !contactRelations.remove(roleConstantRelation.getParamCode()))
                    .peek(roleConstantRelation -> roleConstantRelation.setIsDeleted((byte) CommonFlag.YES.getCode().intValue()))
                    .collect(Collectors.toList());
            constantConfigService.updateRelation(deleteRoleConstantRelationList);
        }
        constantConfigService.saveRoleConstantRelation(roleId, contactRelations, userModel);
    }

    /**
     * 给角色分配数据权限
     *
     * @param roleId 角色id
     * @param dataAuth 数据权限
     */
    private void allotRoleDataAuth(Long roleId, String dataAuth) {
        if (StringUtils.isBlank(dataAuth)) {
            return;
        }
        int row = plcRoleDataAuthRepository.updateDataAuthByRoleId(roleId, dataAuth);
        if (row == 0) {
            PlcRoleDataAuth plcRoleDataAuth = new PlcRoleDataAuth();
            plcRoleDataAuth.setAuthType(dataAuth);
            plcRoleDataAuth.setRoleId(roleId);
            plcRoleDataAuthRepository.save(plcRoleDataAuth);
        }
    }

    /**
     * 更新角色权限缓存
     *
     * @param roleId roleId
     */
    public void updateRoleAuthCache(Long roleId) {
        threadPoolTaskExecutor.execute(() -> {
            List<Long> userIdList = roleRepository.queryUserIdByRoleId(roleId);
            if (CollectionUtils.isEmpty(userIdList)) {
                return;
            }
            this.updateUserRoleAuthCacheByUserId(userIdList);
            resourceService.cacheResourceToRedisBySwitch();
        });
    }

    /**
     * 更新角色权限缓存
     *
     * @param roleIdList roleIdList
     */
    public void updateRoleAuthCache(List<Long> roleIdList) {
        threadPoolTaskExecutor.execute(() -> {
            List<Long> userIdList = userRepository.selectUserIdByRoleId(roleIdList);
            if (CollectionUtils.isEmpty(userIdList)) {
                return;
            }
            this.updateUserRoleAuthCacheByUserId(userIdList);
            resourceService.cacheResourceToRedisBySwitch();
        });
    }

    /**
     * 更新用户角色权限缓存
     *
     * @param userIdList userIdList
     */
    public void updateUserRoleAuthCacheByUserId(List<Long> userIdList) {
        userIdList.forEach(userId -> {
            List<Long> userRoleIdList = userRoleRepository.getUserIdAndRoleList(userId);
            Iterable<Role> userRoleList = roleRepository.findAll(QRole.role.id.in(userRoleIdList));
            horizontalUltraViresAuth.updateUserAuth(userId, Sets.newHashSet(userRoleList));
            this.getUserResource(userId, overdueTime);
        });
    }

    /**
     * 给角色添加资源
     *
     * @param roleId 角色Id
     * @param resourceIds 资源Id
     */
    private void addRoleResource(Long roleId, List<Long> resourceIds) {
        List<RoleResource> roleResourceList = resourceIds.stream().map(resourceId -> {
            RoleResource roleResource = new RoleResource();
            roleResource.setRoleId(roleId);
            roleResource.setResoId(resourceId);
            return roleResource;
        }).collect(Collectors.toList());
        roleResourceRepository.saveAll(roleResourceList);
    }

    /**
     * 获取佩戴最大数量
     *   "251560012259": 5,  经办
     *   "251560012260": 10  管理
     * @param userId userId
     * @return Pair<Integer, List<Integer>>
     */
    public Pair<Integer, List<Integer>> getWearMaxCount(Long userId) {
        //获取这个用户拥有的权限
        Long newResoId = 0L;
        Integer count = 0;
        List<Long> resoIds = Lists.newArrayList(251560012259L, 251560012260L);
        List<Long> roleIds = roleRepository.queryRoleIdsBUserId(userId);
        //先判空
        if(org.apache.commons.collections4.CollectionUtils.isEmpty(roleIds)){
            return null;
        }
        //然后到plc_role_resource查询是否有对应的权限
        List<Long> newResoIds = roleResourceRepository.queryByRoleIdsAndResourceIds(resoIds, roleIds);

        if(newResoIds.size() == 2) {
            newResoId = 251560012260L;
        } else {
            newResoId = newResoIds.get(0);
        }
        //获取配置
        Map<String, Integer> aresBadgeWearMaxCount = configs.getAresBadgeWearMaxCount();
        count = aresBadgeWearMaxCount.get(String.valueOf(newResoId));

        List<Integer> wearType = null;
        //判断角色因为查询什么样的wearType
        if(251560012260L == newResoId){
            wearType = Lists.newArrayList(1, 2);
        } else {
            wearType = Lists.newArrayList(1);
        }
        Pair<Integer, List<Integer>> res = new Pair<>(count, wearType);
        return res;
    }
}

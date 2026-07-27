package cn.fintecher.fplms.service.web;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.OperatorUtil;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.model.RoleModel;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.PlcRoleNameWithNotMatchSponse;
import cn.fintecher.fplms.service.model.response.ResourceResponse;
import cn.fintecher.fplms.service.model.response.RoleAuthResponse;
import cn.fintecher.fplms.service.repository.ResourceRepository;
import cn.fintecher.fplms.service.repository.RoleRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.repository.UserRoleRepository;
import cn.fintecher.fplms.service.service.RoleService;
import com.google.common.collect.Sets;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: SunHao
 * @Date: 2018-09-04 16:58
 * @Description:
 */
@RestController
@Api(value = "角色管理")
public class RoleController {
    private Logger logger = LoggerFactory.getLogger(RoleController.class);
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserRoleRepository userRoleRepository;
    @Value("${overdue.time}")
    private Integer overdueTime;
    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;
    @Autowired
    private RoleService roleService;

    @ApiOperation(value = "新建角色", notes = "新建角色")
    @PostMapping(value = "/api/roleController/createRole")
    public ResponseEntity<Void> createRole(@Valid @RequestBody RoleModel createRoleRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        Role role = new Role();
        MyBeanUtils.copyProperties(createRoleRequest, role);
        boolean roleNameExists = roleRepository.exists(QRole.role.roleName.eq(createRoleRequest.getRoleName()));
        if (roleNameExists) {
            throw new CjjClientException(ErrorResponseConstant.ROLE_NAME_IS_EXIST_CODE,
                    ErrorResponseConstant.ROLE_NAME_IS_EXIST_MSG);
        }
        if (!OperatorUtil.isAdministrator(userModel)) {
            role.setCompanyCode(userModel.getCompanyCode());
        }
        role.setTimeCreated(new Date());
        role.setOperatorRealName(userModel.getRealName());
        role.setOperatorId(userModel.getUserId());
        role.setCreatedAt(new Date());
        role.setUpdatedAt(new Date());
        roleRepository.save(role);
        // 修改水平redis
        if (role.getRoleStatus().equals(CommonState.ENABLED)) {
            List<Long> userIdList = roleRepository.queryUserIdByRoleId(role.getId());
            horizontalUltraViresAuth.updateUserAuth(userIdList);
        }
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "修改角色", notes = "修改角色")
    @PutMapping(value = "/api/roleController/updateRole")
    public ResponseEntity<Void> updateRole(@Valid @RequestBody RoleModel modifyRoleRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        Role role = roleRepository.findById(modifyRoleRequest.getId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.ROLE_IS_NOT_EXIST_CODE,
                        ErrorResponseConstant.ROLE_IS_NOT_EXIST_MSG));
        boolean roleNameExists = roleRepository.exists(QRole.role.roleName.eq(modifyRoleRequest.getRoleName()));
        if (!modifyRoleRequest.getRoleName().equals(role.getRoleName()) && roleNameExists) {
            throw new CjjClientException(ErrorResponseConstant.ROLE_NAME_IS_EXIST_CODE,
                    ErrorResponseConstant.ROLE_NAME_IS_EXIST_MSG);
        }
        if (Objects.equals(modifyRoleRequest.getRoleStatus(), CommonState.DISABLED)) {
            boolean roleUserExists = userRepository.exists(QUser.user.roles.any().id.eq(modifyRoleRequest.getId()));
            if (roleUserExists) {
                throw new CjjClientException(ErrorResponseConstant.ROLE_USER_IS_EXIST_CODE,
                        ErrorResponseConstant.ROLE_USER_IS_EXIST_MSG);
            }
        }
        MyBeanUtils.copyProperties(modifyRoleRequest, role);
        role.setUpdateTime(new Date());
        role.setUpdatedAt(new Date());
        role.setUpdateRealName(userModel.getRealName());
        role.setUpdateUserId(userModel.getUserId());
        roleRepository.save(role);
        List<Long> userIdList = roleRepository.queryUserIdByRoleId(role.getId());
        // 启用 禁用 刷新对应资源
        for (Long uid:userIdList) {
            roleService.getUserResource(uid, overdueTime);
        }
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "删除角色", notes = "删除角色")
    @DeleteMapping(value = "/api/roleController/deleteRole")
    public ResponseEntity<Void> deleteRole(@RequestParam long id) {
        boolean roleUserExists = userRepository.exists(QUser.user.roles.any().id.eq(id));
        if (roleUserExists) {
            throw new CjjClientException(ErrorResponseConstant.ROLE_USER_BIND_ALREADY_CODE,
                    ErrorResponseConstant.ROLE_USER_BIND_ALREADY_MSG);
        }
        roleRepository.deleteById(id);
        // 删除水平redis
        List<Long> userIdList = roleRepository.queryUserIdByRoleId(id);
        horizontalUltraViresAuth.updateUserAuth(userIdList);
        return ResponseEntity.ok().body(null);
    }

    /**
     *
     * 原来绑定在这个角色下的用户 解绑并去除对应用户中属于该角色的 资源ID 同时 如果要删除的用户 同时拥有多个角色，而不同角色中有共同的资源ID需要保留
     * 重新刷新删除的用户redis(剔除本次角色但原用户在别的角色上未包含的资源)
     *
     * @param userIds
     * @param roleId
     * @param userModel
     * @return
     */
    @ApiOperation(value = "批量删除用户角色", notes = "批量删除用户角色")
    @DeleteMapping(value = "/api/roleController/delUserRole")
    public ResponseEntity<String> delUser(@RequestParam String userIds, @RequestParam long roleId, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to delete id: {}", userIds);
        List<Long> userIdList = Arrays.stream(userIds.split(",")).map(l -> Long.parseLong(l.trim())).collect(Collectors.toList());
        String checkRes = roleService.checkLastRole(userIdList, roleId);
        if (StringUtils.isNotBlank(checkRes)) {
            return ResponseEntity.status(422).body(checkRes+" 删除后无角色，请返回修改！");
        }
        roleRepository.deleteByUserIdAndRoleId(userIdList,roleId);
        for (Long userId : userIdList) {
            roleService.getUserResource(userId, overdueTime);
        }
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "角色分配资源权限", notes = "角色分配资源权限")
    @PostMapping(value = "/api/roleController/roleAttachResource")
    public ResponseEntity<Void> roleAttachResource(@Valid @RequestBody RoleResourceRequest roleResourceRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to distribute resource to role :{}", roleResourceRequest);
        Role role = roleRepository.findById(roleResourceRequest.getRoleId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.ROLE_IS_NOT_EXIST_CODE,
                        ErrorResponseConstant.ROLE_IS_NOT_EXIST_MSG));
        Iterable<Resource> resourceRepositoryAll = resourceRepository.findAll(QResource.resource.id.in(roleResourceRequest.getResourceIds()));
        role.setResources(Sets.newHashSet(resourceRepositoryAll));
        role.setUpdateTime(new Date());
        role.setUpdatedAt(new Date());
        role.setUpdateRealName(userModel.getRealName());
        role.setUpdateUserId(userModel.getUserId());
        roleRepository.saveAndFlush(role);
        roleService.updateRoleAuthCache(role.getId());
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "查询所有的角色信息", notes = "查询所有的角色信息")
    @PostMapping(value = "/api/roleController/getAllRoles")
    public ResponseEntity<PlcRoleNameWithNotMatchSponse> getAllRoles(@Valid @RequestBody RoleRequestBase roleRequest, @ApiIgnore @CurrentOperator UserModel userModel,
                                                                     Pageable pageable) {
        List<String> roleNames=roleRequest.getRoleNames();
        BooleanBuilder booleanBuilder = roleRequest.generateQueryBuilder();
        Page<Role> roleRepositoryAll = roleRepository.findAll(booleanBuilder, pageable);
        Type listType = new TypeToken<List<RoleModel>>() {
        }.getType();
        List<RoleModel> roleModels = modelMapper.map(roleRepositoryAll.getContent(), listType);
        Page<RoleModel> roleResponsePage = new PageImpl<>(roleModels, roleRepositoryAll.getPageable(), roleRepositoryAll.getTotalElements());
        if(CollectionUtils.isNotEmpty(roleNames) && roleNames.size()>0){
            Set<String> matchSet=new HashSet<>();
            Iterable<Role> roles=roleRepository.findAll(booleanBuilder);
            if(roles.iterator().hasNext()){
                roles.forEach(x->{
                    matchSet.add(x.getRoleName());
                });
            }
            Optional.ofNullable(roleNames).ifPresent(list -> list.removeAll(matchSet));
        }
        PlcRoleNameWithNotMatchSponse plcRoleNameWithNotMatchSponse=new PlcRoleNameWithNotMatchSponse();
        plcRoleNameWithNotMatchSponse.setData(roleResponsePage);
        plcRoleNameWithNotMatchSponse.setRoleNamesNotFind(roleNames);
        return ResponseEntity.ok().body(plcRoleNameWithNotMatchSponse);
    }

    @ApiOperation(value = "查询所有的角色信息", notes = "查询所有的角色信息")
    @GetMapping(value = "/api/roleController/getAllRolesByUserName")
    public List<Map<String,Object>>  getAllRolesByUserName(String userName,String roleId,String type) {
        List<Map<String,Object>>  roles = new ArrayList<>();
        try {
            if(StringUtils.isNotEmpty(userName)&&StringUtils.isEmpty(roleId)&&StringUtils.isEmpty(type)){
                Long userId = userRepository.findUserIdByUserName(userName);
                if (userId != null) {
                    List<String> userRoleList = userRoleRepository.getRoleId(userId);
                    if (CollectionUtils.isNotEmpty(userRoleList)) {
                        roles = roleRepository.queryAllByRoleIds(userRoleList);
                    }
                }
                return roles;
            }
            if(StringUtils.isNotEmpty(roleId)&&StringUtils.isEmpty(userName)&&StringUtils.isEmpty(type)){
                List<String> list = new ArrayList<>();
                list.add(roleId);
                roles = roleRepository.queryAllByRoleIds(list);
                return  roles;
            }
            if(StringUtils.isNotEmpty(type)&&"all".equals(type)&&StringUtils.isEmpty(roleId)&&StringUtils.isEmpty(userName)){
                roles = roleRepository.queryAll();
                return  roles;
            }
            Map<String,Object> map = new HashMap<>();
            map.put("result","请检查入参");
            roles.add(map);
        }catch (Exception e){
            logger.error("error", e);
        }
        return  roles;
    }

    @ApiOperation(value = "获取所有的资源信息", notes = "获取所有的资源信息")
    @GetMapping(value = "/api/roleController/getAllResources")
    public ResponseEntity<List<ResourceResponse>> getAllResources(@ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get all resource");
        List<Resource> resources = resourceRepository.findAll();
        Type listType = new TypeToken<List<ResourceResponse>>() {
        }.getType();
        return ResponseEntity.ok().body(modelMapper.map(resources, listType));
    }

    @ApiOperation(value = "获取登录用户的资源信息", notes = "获取登录用户的资源信息")
    @GetMapping(value = "/api/roleController/getSelfResources")
    public ResponseEntity<Set<ResourceResponse>> getSelfResources(RoleRequestBase roleRequest,
                                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get self resource");
        Iterable<Role> roleIterable = roleRepository.findAll(QRole.role.id.eq(roleRequest.getRoleId()));
        Set<ResourceResponse> resourceResponses = new HashSet<>();
        Type listType = new TypeToken<Set<ResourceResponse>>() {
        }.getType();
        roleIterable.forEach(e -> resourceResponses.addAll(modelMapper.map(e.getResources(), listType)));
        return ResponseEntity.ok().body(resourceResponses);
    }

    @ApiOperation(value = "查询所有的角色信息不分页", notes = "查询所有的角色信息不分页")
    @GetMapping(value = "/api/roleController/getAllRolesList")
    public ResponseEntity<List<RoleModel>> getAllRolesList(@ApiIgnore @CurrentOperator UserModel userModel) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QRole.role.roleStatus.eq(CommonState.ENABLED));
        Iterable<Role> all = roleRepository.findAll(booleanBuilder);
        List<Role> roleList = IterableUtils.toList(all);
        Type listType = new TypeToken<List<RoleModel>>() {
        }.getType();
        List<RoleModel> roleModels = modelMapper.map(roleList, listType);
        return ResponseEntity.ok().body(roleModels);
    }

    @ApiOperation(value = "批量添加用户角色", notes = "批量添加用户角色")
    @PostMapping(value = "/api/roleController/addUserRole")
    public ResponseEntity<Void> addUserRole(@RequestBody AddUserRoleRequest req) {
        roleService.addUserRole(req);
        return ResponseEntity.ok().body(null);
    }

    /**
     * 获取角色资源权限
     *
     * @param roleId 角色Id
     * @return RoleAuthResponse
     */
    @GetMapping("/api/role/auth/{roleId}")
    public RoleAuthResponse getAuthByRoleId(@PathVariable Long roleId) {
        return roleService.getAuthByRoleId(roleId);
    }

    /**
     * 复制角色
     *
     * @param roleCopyRequest roleCopyRequest
     * @param userModel       userModel
     * @return ResponseEntity<Void>
     */
    @PostMapping("/api/role/copy")
    public ResponseEntity<Void> copyRole(@Valid @RequestBody RoleCopyRequest roleCopyRequest,
                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        roleService.copyRole(roleCopyRequest, userModel);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * 批量操作角色资源权限
     *
     * @param request request
     */
    @PostMapping("/api/role/batch/allot/auth")
    public void batchAllotRoleAuth(@Valid @RequestBody RoleBatchAllotAuthRequest request,
                                   @ApiIgnore @CurrentOperator UserModel userModel) {
        roleService.batchAllotRoleAuth(request, userModel);
        roleService.updateRoleAuthCache(request.getRoleIds());
    }

    /**
     * 调整角色资源权限
     *
     * @param request request
     */
    @PostMapping("/api/role/allot/auth")
    public void allotRoleAuth(@Valid @RequestBody RoleAllotAuthRequest request,
                              @ApiIgnore @CurrentOperator UserModel userModel) {
        roleService.allotRoleAuth(request, userModel);
        roleService.updateRoleAuthCache(request.getRoleId());
    }

}

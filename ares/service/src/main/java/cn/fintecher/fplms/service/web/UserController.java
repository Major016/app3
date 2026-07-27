package cn.fintecher.fplms.service.web;


import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.user.BatchUpdateUserRequest;
import cn.caijiajia.aresplus.dto.resp.user.ViolationResultResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.enums.BusinessType;
import cn.caijiajia.collectionbase.req.GetAllUsersRequest;
import cn.caijiajia.collectionbase.resp.GetAllUsersResponse;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Md5;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.SystemParamKey;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.model.UserExcelModel;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.CaseInfoRecordResource;
import cn.fintecher.fplms.service.resource.HandlerResource;
import cn.fintecher.fplms.service.service.*;
import cn.fintecher.fplms.service.utils.TextUtil;
import cn.fintecher.fplms.service.validator.ModifyUserRequestValidator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.base.Joiner;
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
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.entity.managentment.QUser.user;

/**
 * The type User controller.
 *
 * @Author: SunHao
 * @Date: 2018 -09-04 18:13
 * @Description:
 */
@RestController
@RequestMapping("/api/userController")
@Api(value = "用户信息管理")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    /**
     * The Department repository.
     */
    @Autowired
    DepartmentRepository departmentRepository;
    /**
     * The System param service.
     */
    @Autowired
    SystemParamService systemParamService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RegionalConfigRepository regionalConfigRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private ModifyUserRequestValidator modifyUserRequestValidator;
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private HandlerResource domainClient;
    @Autowired
    private UserService userService;
    @Autowired
    private OrgOutRepository orgOutRepository;
    @Autowired
    private CaseInfoRecordResource caseInfoRecordResource;
    @Autowired
    private OutsourceSyncService outsourceSyncService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private PlcUserAgentRecordService plcUserAgentRecordService;
    @Autowired
    private UserChangeLogRepository userChangeLogRepository;
    @Autowired
    private UserFieldRepository userFieldRepository;

    @Autowired
    private InnerssoUserRepository innerssoUserRepository;

    @Autowired
    private UserFieldConfigService userFieldConfigService;
    @Autowired
    private UserFieldService userFieldService;
    @Autowired
    private UserFieldConfigRepository userFieldConfigRepository;
    @Autowired
    private UserChangeLogService userChangeLogService;
    @Autowired
    private UserRoleDataAuthService userRoleDataAuthService;

    @Value("${overdue.time}")
    private Integer overdueTime;
    @Autowired
    private RoleService roleService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private PlcUserAgentInfoService plcUserAgentInfoService;
    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;
    @Autowired
    private SystemBasisFeignClient systemBasisFeignClient;
    @Autowired
    private CloudMobileAccountService cloudMobileAccountService;
    @Autowired
    private MobileAccountService mobileAccountService;
    @Autowired
    private PlcUserHccService plcUserHccService;


    /**
     * Create user response entity.
     *
     * @param createUserRequest the create user request
     * @param userModel         the user model
     * @return the response entity
     */
    @ApiOperation(value = "新建用户", notes = "新建用户")
    @PostMapping(value = "/createUser")
    public ResponseEntity<Void> createUser(@Valid @RequestBody CreateUserRequestBase createUserRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        if (userRoleDataAuthService.isDataAuthSelf(userModel)) {
            throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
        }
        User user = new User();
        createUserRequest.setUserName(StringUtils.trim(createUserRequest.getUserName()));
        createUserRequest.setIsDel(1);

        BeanUtils.copyProperties(createUserRequest, user);
        Department department = departmentRepository.findById(createUserRequest.getDeptId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_CODE, ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_MSG));
        user.setDepartment(department);

        boolean userNameExist = userRepository.exists(QUser.user.userName.eq(createUserRequest.getUserName()).and(QUser.user.isDel.eq(1)));
        if (userNameExist) {
            throw new CjjClientException(ErrorResponseConstant.USER_NAME_IS_EXIST_CODE,
                    ErrorResponseConstant.USER_NAME_IS_EXIST_MSG);
        }
        boolean employeeNumberExists = userRepository.exists(QUser.user.employeeNumber.eq(createUserRequest.getEmployeeNumber()).and(QUser.user.isDel.eq(1)));
        if (employeeNumberExists) {
            throw new CjjClientException(ErrorResponseConstant.USER_EMPLOYEE_NUMBER_IS_EXIST_CODE,
                    ErrorResponseConstant.USER_EMPLOYEE_NUMBER_IS_EXIST_MSG);
        }
        Date now = new Date();
        user.setPassword(Md5.mD5Encode(Md5.mD5Encode(systemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, userModel.getCompanyCode()))));
        user.setOperatorRealName(userModel.getRealName());
        user.setOperatorId(userModel.getUserId());
        user.setCreatedAt(now);
        user.setUpdatedAt(user.getCreatedAt());
        user.setIsDel(1);
        user.setDeptChangeDate(now);
        // 通过userName去查北森员工表数据
        List<InnerssoUser> innerssoUserList = innerssoUserRepository.findByUserNameAndIsDeleted(user.getUserName(), (byte) 0);
        if (CollectionUtils.isNotEmpty(innerssoUserList)) {
            InnerssoUser innerssoUser = innerssoUserList.get(0);
            // 若北森为离职员工,则不允许添加用户
            if (innerssoUser.getActive() == (byte) 0) {
                throw new CjjClientException(ErrorResponseConstant.USER_REGISTER_WHEN_DIMISSION_CODE,
                        ErrorResponseConstant.USER_REGISTER_WHEN_DIMISSION_MSG);
            }
            user.setUserUid(innerssoUser.getUserUid());
        }
        // 默认累计违规次数
        user.setViolationTimes(0);
        // 默认账号状态
        user.setAccountStatus(AccountStatus.NORMAL.name());
        User save = userRepository.save(user);
        if (CollectionUtils.isNotEmpty(createUserRequest.getFieldCodeList())) {
            userService.saveUserProfileField(save, userModel, createUserRequest.getFieldCodeList());
        }
        return ResponseEntity.ok().body(null);
    }

    /**
     * Check user name exist response entity.
     *
     * @param userName the user name
     * @return the response entity
     */
    @ApiOperation(value = "检查用户名是否存在", notes = "检查用户名是否存在")
    @GetMapping(value = "/checkUserNameExist")
    public ResponseEntity<Void> checkUserNameExist(@RequestParam String userName) {
        logger.debug("REST request to check user name : {}", userName);
        if (userRepository.exists(user.userName.eq(userName).and(user.isDel.eq(1)))) {
            throw new CjjClientException(ErrorResponseConstant.USER_NAME_IS_EXIST_CODE,
                    ErrorResponseConstant.USER_NAME_IS_EXIST_MSG);
        }
        return ResponseEntity.ok().body(null);
    }

    /**
     * Del user response entity.
     *
     * @param id        the id
     * @param userModel the user model
     * @return the response entity
     */
    @ApiOperation(value = "删除用户", notes = "删除用户")
    @DeleteMapping(value = "/delUser/{id}")
    public ResponseEntity<Void> delUser(@PathVariable Long id, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to delete id: {}", id);
        Optional<User> userOptional = userRepository.findById(id);
        if (!userOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.USER_ID_NOT_EXIST_CODE,
                    ErrorResponseConstant.USER_ID_NOT_EXIST_MSG);
        }
        User user = userOptional.get();
        boolean existsDept = caseInfoRecordResource.existCaseInfoByUserId(id);
        if (existsDept) {
            throw new CjjClientException(ErrorResponseConstant.USER_CASE_INFO_IS_EXIST_CODE,
                    ErrorResponseConstant.USER_CASE_INFO_IS_EXIST_MSG);
        }
        //当用户离职的时候判断是否机构负责人
        List<Department> ownerByUserName = departmentRepository.findOwnerByUserName(user.getUserName());
        if(CollectionUtils.isNotEmpty(ownerByUserName)){
            List<String> collect = ownerByUserName.stream().map(Department::getDeptName).collect(Collectors.toList());
            throw new CjjClientException(200,user.getUserName()+"为" +collect+"机构负责人，请先取消机构负责人！[离职]");
        }
        // 删除关系。权限。角色。回收座席资源。有案件则不让删除用户
        plcUserAgentRecordService.delUserAgentRecordByUserId(user.getId(), userModel);
        plcUserHccService.delUserAgentRecordByUserId(user.getId(), userModel);
        //回收度言账号
        plcUserAgentInfoService.remove(user.getId(), userModel);
        cloudMobileAccountService.removeCloudMobileAccount(user.getUserName(), userModel.getUserName());

        // 删除工作手机配置
        mobileAccountService.deleteMobileAccountsByUserName(user.getUserName(), userModel);

        //        user.setIsDel(2);
        user.setIsDel(1);
        // 删除 关系，状态 联动
        user.setCaseSwitch(SwitchState.CLOSE);
        user.setUserStatus(ProfessionalStatus.DIMISSION);
        user.setOperatorRealName(userModel.getRealName());
        user.setOperatorId(userModel.getUserId());
        user.setUpdatedAt(new Date());
        Date deptChangeDate = user.getDeptChangeDate();
        user.setDeptChangeDate(new Date());
        User save = userRepository.save(user);
        UserChangeLog userChangeLog = new UserChangeLog();
        BeanUtils.copyProperties(user, userChangeLog);
        userChangeLog.setUserId(save.getId());
        userChangeLog.setIsDelete(user.getIsDel());
        userChangeLog.setCreatedAt(new Date());
        userChangeLog.setUpdatedAt(new Date());
        userChangeLog.setPreDeptId(user.getDepartment().getId());
        userChangeLog.setPreDeptChangeDate(deptChangeDate);
        List<UserField> fields = userFieldRepository.findByUserId(user.getId());
        if (!fields.isEmpty()) {
            Map<String, String> collect = fields.stream()
                    .collect(Collectors.toMap(UserField::getFieldCode, f -> Optional.ofNullable(f.getFieldValue()).orElse(""),
                            (key1, key2) -> key2));
            userChangeLog.setDataInfo(JSONObject.toJSONString(collect));
        }
        userChangeLogRepository.save(userChangeLog);
        return ResponseEntity.ok().body(null);
    }


    /**
     * Modify user response entity.
     *
     * @param modifyUserRequest the modify user request
     * @param userModel         the user model
     * @return the response entity
     * @throws Exception the exception
     */
    @ApiOperation(value = "修改用户", notes = "修改用户")
    @PostMapping(value = "/modifyUser")
    public ResponseEntity<Void> modifyUser(@Valid @RequestBody ModifyUserRequestBase modifyUserRequest, @ApiIgnore @CurrentOperator UserModel userModel) throws Exception {
        User user = userRepository.findById(modifyUserRequest.getId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.USER_ID_NOT_EXIST_CODE, ErrorResponseConstant.USER_ID_NOT_EXIST_MSG));
        Date date = new Date();
        int num = userRepository.countByEmployeeNumberAndNotId(modifyUserRequest.getEmployeeNumber(), modifyUserRequest.getId());
        if (num > 0) {
            throw new CjjClientException(ErrorResponseConstant.USER_EMPLOYEE_NUMBER_IS_EXIST_CODE,
                    ErrorResponseConstant.USER_EMPLOYEE_NUMBER_IS_EXIST_MSG);
        }
        boolean existsCase = caseInfoRecordResource.existCaseInfoByUserId(modifyUserRequest.getId());
        boolean realNameExist = userRepository.exists(QUser.user.userName.eq(modifyUserRequest.getUserName()).and(QUser.user.id.ne(modifyUserRequest.getId())));
        if (realNameExist) {
            throw new CjjClientException(ErrorResponseConstant.USER_USERNAME_IS_EXIST_CODE,
                    ErrorResponseConstant.USER_USERNAME_IS_EXIST_MSG);
        }
        // OR  OR  OR  SQL
        boolean employeeNumberExist = userRepository.exists(QUser.user.employeeNumber.eq(modifyUserRequest.getEmployeeNumber()).and(QUser.user.id.ne(modifyUserRequest.getId())));
        if (employeeNumberExist) {
            throw new CjjClientException(ErrorResponseConstant.USER_EMPLOYEE_NUMBER_IS_EXIST_CODE,
                    ErrorResponseConstant.USER_EMPLOYEE_NUMBER_IS_EXIST_MSG);
        }

        if ("ONTHEJOB".equals(user.getUserStatus().toString()) && "DIMISSION".equals(modifyUserRequest.getUserStatus().toString())) {
            if (existsCase) {
                throw new CjjClientException(ErrorResponseConstant.CASE_EXIST_USER_STATUS_CODE,
                        ErrorResponseConstant.CASE_EXIST_USER_STATUS_MSG);
            }
        }
        //编辑或批量编辑操作取消”管理员“时（管理员字段为“否”），需要校验取消管理员的用户是否为”机构负责人“
        if(modifyUserRequest.getIsAdmin() == 0 && user.getIsAdmin() == 1){
            List<Department> ownerByUserName = departmentRepository.findOwnerByUserName(user.getUserName());
            if(CollectionUtils.isNotEmpty(ownerByUserName)){
                List<String> collect = ownerByUserName.stream().map(Department::getDeptName).collect(Collectors.toList());
                throw new CjjClientException(200,user.getUserName()+"为" +collect+"机构负责人，请先取消机构负责人！");
            }

        }
        //当用户离职的时候判断是否机构负责人
        if("DIMISSION".equals(modifyUserRequest.getUserStatus().toString())){
            List<Department> ownerByUserName = departmentRepository.findOwnerByUserName(user.getUserName());
            if(CollectionUtils.isNotEmpty(ownerByUserName)){
                List<String> collect = ownerByUserName.stream().map(Department::getDeptName).collect(Collectors.toList());
                throw new CjjClientException(200,user.getUserName()+"为" +collect+"机构负责人，请先取消机构负责人！[离职]");
            }
        }
        Department department = departmentRepository.findById(modifyUserRequest.getDeptId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_CODE, ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_MSG));

        //变更前 机构id、机构变更时间
        Long preDeptId = user.getDepartment().getId();
        Date preDeptChangeDate = user.getDeptChangeDate();
        //机构变更，更改机构变更时间
        if (user.getDepartment().getId() != department.getId()) {
            user.setDeptChangeDate(date);
        }
        //更新队列设置的经办分案开关
        domainClient.updateHandlerSwitchCase(Collections.singletonList(modifyUserRequest.getId()), modifyUserRequest.getCaseSwitch());
        MyBeanUtils.copyPropertiesIgnoreNull(modifyUserRequest, user);
        user.setDepartment(department);
        user.setOperatorRealName(userModel.getRealName());
        user.setOperatorId(userModel.getUserId());

        user.setCaseSwitch(userModel.getUserStatus() == CommonState.DISABLED ? SwitchState.CLOSE : modifyUserRequest.getCaseSwitch());
        user.setIsDel(1);
        user.setUpdatedAt(date);
        userService.permissionClosingDate(modifyUserRequest, user);
        userRepository.save(user);
        userChangeLogService.saveChangeLog(user, preDeptId, preDeptChangeDate);
        //修改当前经办下的案件
        caseInfoRecordResource.updateCaseInfoRecordDept(modifyUserRequest);
        if ("DIMISSION".equals(modifyUserRequest.getUserStatus().toString())) {
            // 离职移除坐席号
            AllPlcUserAgentRequest request = new AllPlcUserAgentRequest();
            request.setEmployeeNums(user.getEmployeeNumber());
            plcUserAgentRecordService.batchRemove(request, userModel);
            //移除度言账号
            plcUserAgentInfoService.remove(user.getId(), userModel);
            AllPlcUserHccRequest heccRequest = new AllPlcUserHccRequest();
            heccRequest.setEmployeeNums(user.getEmployeeNumber());
            plcUserHccService.batchRemove(heccRequest, userModel);
            // 移除云手机号
            cloudMobileAccountService.removeCloudMobileAccount(user.getUserName(), userModel.getUserName());

            // 新增：删除工作手机配置
            mobileAccountService.deleteMobileAccountsByUserName(user.getUserName(), userModel);
        }
        if (CollectionUtils.isNotEmpty(modifyUserRequest.getFieldCodeList())) {
            userService.updateUserProfileField(user, userModel, modifyUserRequest.getFieldCodeList());
        }
        return ResponseEntity.ok().body(null);
    }

    /**
     * Gets all users.
     *
     * @param getAllUsersRequest the get all users request
     * @param userModel          the user model
     * @param pageable           the pageable
     * @return the all users
     */
    @ApiOperation(value = "根据查询所有用户", notes = "根据查询所有用户")
    @PostMapping(value = "/getAllUsers")
    public Page<GetAllUsersResponse> getAllUsers(@RequestBody GetAllUsersRequest getAllUsersRequest,
                                                          @ApiIgnore @CurrentOperator UserModel userModel,
                                                          Pageable pageable) {
        getAllUsersRequest.setPageNo(pageable.getPageNumber()+1);
        getAllUsersRequest.setPageSize(pageable.getPageSize());

        logger.debug("REST request to get all user: {}", getAllUsersRequest);
        PageResponse<GetAllUsersResponse> pageInfo =  aresPlusFeignClient.getAllUsersByDistribute(getAllUsersRequest);
        return new PageImpl<>(pageInfo.getContent(),  PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()), pageInfo.getTotalElements());
    }

    /**
     * Gets rule all users.
     *
     * @param getAllUsersRequest the get all users request
     * @param userModel          the user model
     * @return the rule all users
     */
    @ApiOperation(value = "根据查询所有用户", notes = "根据查询所有用户")
    @PostMapping(value = "/getRuleAllUsers")
    public List<GetAllUsersResponse> getRuleAllUsers(@RequestBody GetAllUsersRequest getAllUsersRequest,
                                                 @ApiIgnore @CurrentOperator UserModel userModel) {
        getAllUsersRequest.setPageNo(1);
        getAllUsersRequest.setPageSize(10000);
        // 默认为催收
        String businessType = StringUtils.isBlank(getAllUsersRequest.getBusinessType()) ? BusinessType.COLLECTION.name() : getAllUsersRequest.getBusinessType();
        getAllUsersRequest.setBusinessType(businessType);
        return aresPlusFeignClient.getAllUsersByDistribute(getAllUsersRequest).getContent();
    }

    /**
     * The Rule code repository.
     */
    @Autowired
    RuleCodeRepository ruleCodeRepository;

    /**
     * Gets all users order by rule.
     *
     * @param createUserRequest the create user request
     * @return the all users order by rule
     */
    @ApiOperation(value = "根据查询所有用户", notes = "根据查询所有用户")
    @GetMapping(value = "/getAllUsersOrderByRule")
    public ResponseEntity<List<UserResponse>> getAllUsersOrderByRule(CreateUserRequestBaseOrderByRule createUserRequest) {
        logger.debug("REST request to get all user order by rule: {}", createUserRequest);
        createUserRequest.setUserName(createUserRequest.getUserName() == null ? createUserRequest.getUserName() : "%" + createUserRequest.getUserName() + "%");
        createUserRequest.setEmployeeNumber(createUserRequest.getEmployeeNumber() == null ? createUserRequest.getEmployeeNumber() : "%" + createUserRequest.getEmployeeNumber() + "%");
        BooleanBuilder booleanBuilderUser = createUserRequest.generateAllQueryBuilder();

        List<Long> deptIds = new ArrayList<>();

        if (Objects.nonNull(createUserRequest.getDeptCode())) {
            Department department = departmentRepository.getCodeByDepartment(createUserRequest.getDeptCode());
            if (null == department) {
                throw new CjjClientException(ErrorResponseConstant.CASE_EXIST_FOR_DEPARTMENT_CODE,
                        ErrorResponseConstant.CASE_EXIST_FOR_DEPARTMENT_MSG);
            }
            List<Department> subDept = departmentService.getParentIdBySubDepartments(department.getId());
            subDept.forEach(e -> deptIds.add(e.getId()));
            booleanBuilderUser.and(QUser.user.department.id.in(deptIds));
        }
        booleanBuilderUser.and(QUser.user.isDel.eq(1));

        Iterable<User> userRepositoryAll = userRepository.findAll(booleanBuilderUser);
        List<User> userList = IterableUtils.toList(userRepositoryAll);
        List<UserResponse> userResponses = new ArrayList<>();
        for (User u : userList) {
            UserResponse userResponse = modelMapper.map(u, UserResponse.class);
            userResponse.setAgentId(u.getId());
            userResponse.setDeptName(u.getDepartment().getDeptName());
            if (Objects.nonNull(u.getRoles())) {
                List<String> collect = u.getRoles().stream().map(Role::getRoleName).collect(Collectors.toList());
                List<Long> roleIds = u.getRoles().stream().map(Role::getId).collect(Collectors.toList());
                String roleName = Joiner.on(",").join(collect);
                userResponse.setRoleName(roleName);
                userResponse.setRoleIds(roleIds);
            }
            userResponses.add(userResponse);
        }
        return ResponseEntity.ok().body(userResponses);
    }

    /**
     * Batch case switch response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    @PostMapping("/batchCaseSwitch")
    @ApiOperation(value = "用户批量操作分案开关", notes = "用户批量操作分案开关")
    public ResponseEntity<Void> batchCaseSwitch(@RequestBody BatchEditUserRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to batch case switch : {}", request);

        Iterable<User> userRepositoryAll = userRepository.findAll(QUser.user.id.in(request.getUserIds()));
        userRepositoryAll.forEach(e -> {
            e.setCaseSwitch(request.getCaseSwitch());
            e.setOperatorId(userModel.getUserId());
            e.setOperatorRealName(userModel.getRealName());
            e.setUpdatedAt(new Date());
        });
        userRepository.saveAll(userRepositoryAll);
        //更新队列设置的经办分案开关
        domainClient.updateHandlerSwitchCase(request.getUserIds(), request.getCaseSwitch());
        return ResponseEntity.ok().body(null);
    }

    /**
     * Batch update user level response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    @PostMapping("/batchUpdateUserLevel")
    @ApiOperation(value = "批量设置催收员等级", notes = "批量设置催收员等级")
    public ResponseEntity<Void> batchUpdateUserLevel(@RequestBody BatchEditUserRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to batch update user level : {}", request);

        Iterable<User> userRepositoryAll = userRepository.findAll(QUser.user.id.in(request.getUserIds()));
        userRepositoryAll.forEach(e -> {
            e.setOperatorId(userModel.getUserId());
            e.setOperatorRealName(userModel.getRealName());
            e.setUpdatedAt(new Date());
        });
        userRepository.saveAll(userRepositoryAll);
        return ResponseEntity.ok().body(null);
    }

    /**
     * Modify user password response entity.
     *
     * @param request   the request
     * @param userModel the user model
     * @return the response entity
     */
    @PostMapping("/modifyUserPassword")
    @ApiOperation(value = "重置密码", notes = "重置密码")
    public ResponseEntity<Void> modifyUserPassword(@RequestBody BatchEditUserRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to batch update user password : {}", request);

        Iterable<User> userRepositoryAll = userRepository.findAll(QUser.user.id.in(request.getUserIds()));
        userRepositoryAll.forEach(e -> {
            e.setPassword(Md5.mD5Encode(Md5.mD5Encode(systemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, userModel.getCompanyCode()))));
            e.setOperatorId(userModel.getUserId());
            e.setOperatorRealName(userModel.getRealName());
            e.setUpdatedAt(new Date());
        });
        userRepository.saveAll(userRepositoryAll);
        return ResponseEntity.ok().body(null);
    }

    /**
     * Batch allot role.
     *
     * @param request   the request
     * @param userModel the user model
     */
    @PostMapping("/batchAllotRole")
    @ApiOperation(value = "批量分配角色", notes = "批量分配角色")
    public void batchAllotRole(@RequestBody BatchEditUserRequest request,
                                               @ApiIgnore @CurrentOperator UserModel userModel) {
        if(request.getOperationType().equals(OperationTypeEnum.COVER.getCode())){
            Iterable<User> userRepositoryAll = userRepository.findAll(QUser.user.id.in(request.getUserIds()));
            Iterable<Role> roleRepositoryAll = roleRepository.findAll(QRole.role.id.in(request.getRoleIds()));
            Set<Role> roles = Sets.newHashSet(roleRepositoryAll);
            userRepositoryAll.forEach(user -> {
                user.setRoles(roles);
                user.setOperatorId(userModel.getUserId());
                user.setOperatorRealName(userModel.getRealName());
                user.setUpdatedAt(new Date());
            });
            userRepository.saveAll(userRepositoryAll);
            userService.updateUserRoleAuthCache(request.getUserIds());
        } else if (request.getOperationType().equals(OperationTypeEnum.DEL.getCode())) {
            List<Long> userIdList = userService.batchAllotRoleWhenDel(request);
            userService.updateUserRoleAuthCache(userIdList);
        }else{
            //追加
            Iterable<User> userRepositoryAll = userRepository.findAll(QUser.user.id.in(request.getUserIds()));
            Iterable<Role> roleRepositoryAll = roleRepository.findAll(QRole.role.id.in(request.getRoleIds()));
            //添加新角色
            userRepositoryAll.forEach(user -> {
                //需要配置的新角色
                Set<Role> roles = Sets.newHashSet(roleRepositoryAll);
                // 获取当前用户下的老角色
                List<Long> roleOld=userRepository.selectRoleIdByUserId(Arrays.asList(user.getId()));
                //当前用户老角色
                Iterable<Role> roleRepositoryOld = roleRepository.findAll(QRole.role.id.in(roleOld));
                Set<Role> rolesOld = Sets.newHashSet(roleRepositoryOld);
                roles.addAll(rolesOld);
                user.setRoles(roles);
                user.setOperatorId(userModel.getUserId());
                user.setOperatorRealName(userModel.getRealName());
                user.setUpdatedAt(new Date());
                horizontalUltraViresAuth.updateUserAuth(user.getId(), roles);
                roleService.getUserResource(user.getId(), overdueTime);
            });
            userRepository.saveAll(userRepositoryAll);
            userService.updateUserRoleAuthCache(request.getUserIds());
        }
    }

    /**
     * Gets all users list.
     *
     * @param userQueryRequest the user query request
     * @param userModel        the user model
     * @return the all users list
     */
    @ApiOperation(value = "根据查询所有用户不分页", notes = "根据查询所有用户不分页")
    @GetMapping(value = "/getAllUsersList")
    public ResponseEntity<List<UserResponse>> getAllUsersList(UserQueryRequestBase userQueryRequest,
                                                              @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get all user: {}", userQueryRequest);
        BooleanBuilder booleanBuilder = userQueryRequest.generateQueryBuilder();
        Iterable<User> all = userRepository.findAll(booleanBuilder);
        List<User> userList = IterableUtils.toList(all);
        Type listType = new TypeToken<List<UserResponse>>() {
        }.getType();
        List<UserResponse> userResponses = modelMapper.map(userList, listType);
        return ResponseEntity.ok().body(userResponses);
    }

    /**
     * Gets all user base info.
     *
     * @return the all user base info
     */
    @ApiOperation(value = "获取所有用户基本信息", notes = "获取所有用户基本信息")
    @GetMapping("/getAllUserBaseInfo")
    public Object getAllUserBaseInfo() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        List<Map<String, Object>> baseInfo = userRepository.findBaseInfo();
        stopWatch.stop();
        logger.info("workphone获取所有用户基本信息完成,耗时：{} 秒", stopWatch.getTotalTimeSeconds());
        return ResponseEntity.ok().body(baseInfo);
    }

    /**
     * Sets modify user request binder.
     *
     * @param binder the binder
     */
    @InitBinder("modifyUserRequest")
    public void setupModifyUserRequestBinder(WebDataBinder binder) {
        binder.addValidators(modifyUserRequestValidator);
    }

    /*************************************************地区码配置*************************************************************/
    /**
     * 根据条件查询地区码配置表信息
     *
     * @param regionalConfigRequest the regional config request
     * @param userModel             the user model
     * @param pageable              the pageable
     * @return the all area config info
     */
    @ApiOperation(value = "根据查询条件查询所有的地区配置信息", notes = "根据查询条件查询所有的地区配置信息")
    @PostMapping(value = "/getAllAreaConfigInfo")
    public ResponseEntity<Page<RegionalConfig>> getAllAreaConfigInfo(@RequestBody RegionalConfigRequest regionalConfigRequest,
                                                                     @ApiIgnore @CurrentOperator UserModel userModel, Pageable pageable) {
        logger.debug("REST request to create user: {}", regionalConfigRequest);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (StringUtils.isNotBlank(regionalConfigRequest.getAreaName())) {
            booleanBuilder.and(QRegionalConfig.regionalConfig.areaName.eq(regionalConfigRequest.getAreaName()));
        }
        if (StringUtils.isNotBlank(regionalConfigRequest.getAreaCode())) {
            booleanBuilder.and(QRegionalConfig.regionalConfig.areaCode.eq(regionalConfigRequest.getAreaCode()));
        }
        Page<RegionalConfig> regionalConfigs = regionalConfigRepository.findAll(booleanBuilder, pageable);
        List<RegionalConfig> list = regionalConfigs.getContent();
        Page<RegionalConfig> result = new PageImpl<>(list, regionalConfigs.getPageable(), regionalConfigs.getTotalElements());

        return ResponseEntity.ok().body(result);
    }

    /**
     * 新增地区码
     *
     * @param regionalConfigRequest the regional config request
     * @param userModel             the user model
     * @return response entity
     */
    @ApiOperation(value = "新增地区码", notes = "新增地区码")
    @PostMapping(value = "/addRegionalConfig")
    public ResponseEntity<Void> addRegionalConfig(@Valid @RequestBody RegionalConfigRequest regionalConfigRequest,
                                                  @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to create user: {}", regionalConfigRequest);
        RegionalConfig regionalConfig = new RegionalConfig();
        BeanUtils.copyProperties(regionalConfigRequest, regionalConfig);
        boolean areaNameExist = regionalConfigRepository.exists(QRegionalConfig.regionalConfig.areaName.eq(regionalConfigRequest.getAreaName()));
        if (areaNameExist) {
            throw new CjjClientException(ErrorResponseConstant.AREA_NAME_IS_EXIST_CODE, ErrorResponseConstant.AREA_NAME_IS_EXIST_MSG);
        }
        boolean areaCodeExist = regionalConfigRepository.exists(QRegionalConfig.regionalConfig.areaCode.eq(regionalConfigRequest.getAreaCode()));
        if (areaCodeExist) {
            throw new CjjClientException(ErrorResponseConstant.AREA_CODE_IS_EXIST_CODE,
                    ErrorResponseConstant.AREA_CODE_IS_EXIST_MSG);
        }
        regionalConfig.setOperatorId(userModel.getUserId());
        regionalConfig.setOperatorRealName(userModel.getRealName());
        regionalConfig.setTimeCreated(new Date());
        regionalConfigRepository.save(regionalConfig);
        return ResponseEntity.ok().body(null);
    }

    /**
     * 编辑地区码
     *
     * @param regionalConfigRequest the regional config request
     * @param userModel             the user model
     * @return response entity
     */
    @ApiOperation(value = "编辑地区码", notes = "编辑地区码")
    @PostMapping(value = "/updateRegionalConfig")
    public ResponseEntity<Void> updateRegionalConfig(@Valid @RequestBody RegionalConfigRequest regionalConfigRequest,
                                                     @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to create user: {}", regionalConfigRequest);
        RegionalConfig regionalConfig = regionalConfigRepository.findById(regionalConfigRequest.getId())
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.REGIONAL_CONFIG_IS_NOT_EXIST_CODE,
                        ErrorResponseConstant.REGIONAL_CONFIG_IS_NOT_EXIST_MSG));
        boolean areaNameExist = regionalConfigRepository.exists(QRegionalConfig.regionalConfig.areaName.eq(regionalConfigRequest.getAreaName()));
        if (areaNameExist && !regionalConfigRequest.getAreaName().equals(regionalConfig.getAreaName())) {
            throw new CjjClientException(ErrorResponseConstant.AREA_NAME_IS_EXIST_CODE, ErrorResponseConstant.AREA_NAME_IS_EXIST_MSG);
        }
        boolean areaCodeExist = regionalConfigRepository.exists(QRegionalConfig.regionalConfig.areaCode.eq(regionalConfigRequest.getAreaCode()));
        if (areaCodeExist && !regionalConfigRequest.getAreaCode().equals(regionalConfig.getAreaCode())) {
            throw new CjjClientException(ErrorResponseConstant.AREA_CODE_IS_EXIST_CODE,
                    ErrorResponseConstant.AREA_CODE_IS_EXIST_MSG);
        }
        BeanUtils.copyProperties(regionalConfigRequest, regionalConfig);
        regionalConfig.setUpdateName(userModel.getRealName());
        regionalConfig.setUpdateId(userModel.getUserId());
        regionalConfig.setUpdateTime(new Date());
        regionalConfigRepository.save(regionalConfig);
        return ResponseEntity.ok().body(null);
    }

    /**
     * 地区码配置详情
     *
     * @param id        the id
     * @param userModel the user model
     * @return regional config by id
     */
    @ApiOperation(value = "地区码配置详情", notes = "地区码配置详情")
    @GetMapping(value = "/getRegionalConfigById")
    public ResponseEntity<RegionalConfigResponse> getRegionalConfigById(@RequestParam Long id,
                                                                        @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to create user: {}", id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (id != null) {
            booleanBuilder.and(QRegionalConfig.regionalConfig.id.eq(id));
        }
        RegionalConfigResponse regionalConfigResponse = userService.getRegionalConfigById(id);
        return ResponseEntity.ok().body(regionalConfigResponse);
    }






















    /*****************************************外包机构管理******************************************************/
    /**
     * 查询外包机构管理
     *
     * @param orgOutRequest the org out request
     * @param pageable      the pageable
     * @param userModel     the user model
     * @return the all out org info
     */
    @ApiOperation(value = "查询外包机构管理", notes = "查询外包机构管理")
    @GetMapping(value = "/getAllOutOrgInfo")
    public ResponseEntity<Page<OrgOut>> getAllOutOrgInfo(OrgOutRequest orgOutRequest, Pageable pageable,
                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get all user: {}", orgOutRequest);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (StringUtils.isNotBlank(orgOutRequest.getOutOrgName())) {
            booleanBuilder.and(QOrgOut.orgOut.outOrgName.like(orgOutRequest.getOutOrgName().concat("%")));
        }
        if (StringUtils.isNotBlank(orgOutRequest.getDivisionCode())) {
            booleanBuilder.and(QOrgOut.orgOut.divisionCode.eq(orgOutRequest.getDivisionCode()));
        }
        if (StringUtils.isNotBlank(orgOutRequest.getCollectionArea())) {
            booleanBuilder.and(QOrgOut.orgOut.collectionArea.like("%".concat(orgOutRequest.getCollectionArea()).concat("%")));
        }
        if (orgOutRequest.getDivisionStatus() == null) {
            booleanBuilder.and(QOrgOut.orgOut.divisionStatus.in(0, 1));
        } else {
            booleanBuilder.and(QOrgOut.orgOut.divisionStatus.eq(orgOutRequest.getDivisionStatus()));
        }
        if (Objects.nonNull(orgOutRequest.getSignTime()) && Objects.nonNull(orgOutRequest.getSignEndTime())) {
            booleanBuilder.and(QOrgOut.orgOut.signTime.between(orgOutRequest.getSignTime(), orgOutRequest.getSignEndTime()));
        }

        if (Objects.nonNull(orgOutRequest.getContractDueDate()) && Objects.nonNull(orgOutRequest.getContractDueEndDate())) {
            booleanBuilder.and(QOrgOut.orgOut.contractDueDate.between(orgOutRequest.getContractDueDate(), orgOutRequest.getContractDueEndDate()));
        }
        Page<OrgOut> orgOuts = orgOutRepository.findAll(booleanBuilder, pageable);
        List<OrgOut> aList = orgOuts.getContent();
        Page<OrgOut> result = new PageImpl<>(aList, orgOuts.getPageable(), orgOuts.getTotalElements());
        return ResponseEntity.ok().body(result);
    }

    /**
     * 外包机构管理-添加机构
     *
     * @param orgOutRequest the org out request
     * @param userModel     the user model
     * @return the response entity
     */
    @ApiOperation(value = "外包机构管理-添加机构", notes = "外包机构管理-添加机构")
    @PostMapping(value = "/addOrgInfo")
    public ResponseEntity<List<OrgOut>> addOrgInfo(@RequestBody OrgOutRequest orgOutRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get all user: {}", orgOutRequest);
        if (orgOutRequest.getDivisionCode() == null || orgOutRequest.getDivisionCode().length() > 4) {
            throw new CjjClientException(ErrorResponseConstant.ORG_OUT_DIVISION_CODE_LENGTH_CODE,
                    ErrorResponseConstant.ORG_OUT_DIVISION_CODE_LENGTH_MSG);
        }
        OrgOut orgOut = new OrgOut();
        BeanUtils.copyProperties(orgOutRequest, orgOut);
        boolean orgNameExist = orgOutRepository.exists(QOrgOut.orgOut.outOrgName.eq(orgOutRequest.getOutOrgName()));
        if (orgNameExist) {
            throw new CjjClientException(ErrorResponseConstant.ORG_OUT_OUTORGNAME_IS_EXIST_CODE,
                    ErrorResponseConstant.ORG_OUT_OUTORGNAME_IS_EXIST_MSG);
        }
        boolean divisionCodeExist = orgOutRepository.exists(QOrgOut.orgOut.divisionCode.eq(orgOutRequest.getDivisionCode()));
        if (divisionCodeExist) {
            throw new CjjClientException(ErrorResponseConstant.ORG_OUT_DIVISIONCODE_IS_EXIST_CODE,
                    ErrorResponseConstant.ORG_OUT_DIVISIONCODE_IS_EXIST_MSG);
        }
        boolean registrationCodeExist = orgOutRepository.exists(QOrgOut.orgOut.registrationCode.eq(orgOutRequest.getRegistrationCode()));
        if (registrationCodeExist) {
            throw new CjjClientException(ErrorResponseConstant.ORG_OUT_REGISTRATION_CODE_IS_EXIST_CODE,
                    ErrorResponseConstant.ORG_OUT_REGISTRATION_CODE_IS_EXIST_MSG);
        }
        orgOut.setTimeCreated(new Date());
        orgOut.setStatus(0);
        orgOut.setOperatorId(userModel.getUserId());
        orgOut.setOperatorRealName(userModel.getUserName());
        orgOutRepository.save(orgOut);
        //同步外包公司到外包平台的机构树下（二级机构）
        OutCompanySyncRequest outCompanySyncRequest = new OutCompanySyncRequest();
        outCompanySyncRequest.setDivisionCode(orgOutRequest.getDivisionCode());
        outCompanySyncRequest.setOutOrgName(orgOutRequest.getOutOrgName());
        outCompanySyncRequest.setRealName(userModel.getRealName());
        outCompanySyncRequest.setRemark(orgOutRequest.getRemark());
        outCompanySyncRequest.setUserId(userModel.getUserId());
        outsourceSyncService.outCompanyToOrg(outCompanySyncRequest);
        return ResponseEntity.ok().body(null);
    }

    /**
     * 编辑
     *
     * @param orgOutRequest the org out request
     * @param userModel     the user model
     * @return the response entity
     */
    @ApiOperation(value = "编辑外包机构管理", notes = "编辑外包机构管理")
    @PostMapping(value = "/updateOrgInfo")
    public ResponseEntity<List<OrgOut>> updateOrgInfo(@RequestBody OrgOutRequest orgOutRequest, @ApiIgnore @CurrentOperator UserModel userModel) {
        logger.debug("REST request to get all user: {}", orgOutRequest);
        OrgOut orgOut = new OrgOut();
        BeanUtils.copyProperties(orgOutRequest, orgOut);
        boolean idExist = orgOutRepository.exists(QOrgOut.orgOut.id.eq(orgOutRequest.getId()));
        if (!idExist) {
            throw new CjjClientException(ErrorResponseConstant.ORG_OUT_ID_IS_EXIST_CODE,
                    ErrorResponseConstant.ORG_OUT_ID_IS_EXIST_MSG);
        }
        boolean orgNameExist = orgOutRepository.exists(QOrgOut.orgOut.outOrgName.eq(orgOutRequest.getOutOrgName()).and(QOrgOut.orgOut.id.ne(orgOutRequest.getId())));
        if (orgNameExist) {
            throw new CjjClientException(ErrorResponseConstant.ORG_OUT_OUTORGNAME_IS_EXIST_CODE,
                    ErrorResponseConstant.ORG_OUT_OUTORGNAME_IS_EXIST_MSG);
        }
        boolean registrationCodeExist = orgOutRepository.exists(QOrgOut.orgOut.registrationCode.eq(orgOutRequest.getRegistrationCode()).and(QOrgOut.orgOut.id.ne(orgOutRequest.getId())));
        if (registrationCodeExist) {
            throw new CjjClientException(ErrorResponseConstant.ORG_OUT_REGISTRATION_CODE_IS_EXIST_CODE,
                    ErrorResponseConstant.ORG_OUT_REGISTRATION_CODE_IS_EXIST_MSG);
        }
        //更新队列设置的经办分案开关
        if (orgOut.getDivisionStatus() == 0) {
            domainClient.updateHandlerSwitchCase(Collections.singletonList(orgOut.getId()), SwitchState.OPEN);
        } else {
            domainClient.updateHandlerSwitchCase(Collections.singletonList(orgOut.getId()), SwitchState.CLOSE);
        }
        orgOut.setTimeModified(new Date());
        orgOut.setUpdateUserId(userModel.getUserId());
        orgOut.setUpdateRealName(userModel.getUserName());
        orgOutRepository.save(orgOut);
        //同步外包公司到外包平台的机构树下（二级机构）
        OutCompanySyncRequest outCompanySyncRequest = new OutCompanySyncRequest();
        outCompanySyncRequest.setDivisionCode(orgOutRequest.getDivisionCode());
        outCompanySyncRequest.setOutOrgName(orgOutRequest.getOutOrgName());
        outCompanySyncRequest.setRealName(userModel.getRealName());
        outCompanySyncRequest.setRemark(orgOutRequest.getRemark());
        outCompanySyncRequest.setUserId(userModel.getUserId());
        outsourceSyncService.outCompanyToOrg(outCompanySyncRequest);
        return ResponseEntity.ok().body(null);
    }

    /**
     * 查看详情
     *
     * @param id the id
     * @return the org info by id
     */
    @ApiOperation(value = "外包机构管理-查看详情", notes = "外包机构管理-查看详情")
    @GetMapping(value = "/getOrgInfoById")
    public ResponseEntity<OrgOut> getOrgInfoById(@RequestParam Long id) {
        logger.debug("REST request to get all user: {}", id);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        if (id != null) {
            booleanBuilder.and(QOrgOut.orgOut.id.eq(id));
        }
        OrgOut orgOut = orgOutRepository.findById(id).orElseThrow(CjjClientException::new);
        OrgOutResponse orgOutResponse = new OrgOutResponse();
        BeanUtils.copyProperties(orgOut, orgOutResponse);
        return ResponseEntity.ok().body(orgOut);
    }

    /**
     * Upload response entity.
     *
     * @param multipartFile the multipart file
     * @param type          the type
     * @param userModel     the user model
     * @return the response entity
     * @throws Exception the exception
     */
    @PostMapping("/upload")
    @ApiOperation(value = "用户导入", notes = "用户导入")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile multipartFile, String type,
                                                      @ApiIgnore @CurrentOperator UserModel userModel) throws Exception {
        ExcelImportResult<UserExcelModel> result = userService.getUserExcelModelExcelImportResult(multipartFile, type,
                userModel);
        List<UserExcelModel> failList = result.getFailList();
        List<UserExcelModel> userExcelModelList = result.getList();
        List<UserExcelModel> resultList = new ArrayList<>();
        resultList.addAll(failList);
        resultList.addAll(userExcelModelList);
        for (UserExcelModel inputEntity : resultList) {
            StringJoiner joiner = new StringJoiner(",");
            joiner.add(inputEntity.getErrorMsg());
            inputEntity.setErrorMsg(joiner.toString());
        }
        if (CollectionUtils.isNotEmpty(failList)) {
            Map<String, Object> map = new HashMap<>(3);
            map.put("msg", "failure");
            map.put("data", userService.getErrorText(result));
            map.put("errorNum", failList.size());
            return ResponseEntity.ok().body(map);
        }
        userService.checkDataAuthBeforeUpload(userExcelModelList, type, userModel);
        Map<String, Object> map = new HashMap<>(1);
        List<String> fieldConfigList = Optional.ofNullable(userFieldConfigRepository.findByIsDeleted(CommonFlag.NO.getCode()))
                .flatMap(list -> Optional.of(list.stream().map(UserFieldConfig::getFieldCode).collect(Collectors.toList())))
                .orElse(Collections.emptyList());
        userExcelModelList.parallelStream().forEach(userExcelModel -> {
            String userName = userExcelModel.getUserName();
            String lockKey = DistributedLockConstant.USER_SAVE_LOCK + userName;
            boolean isLock = distributedLock.tryLock(lockKey);
            if (isLock) {
                try {
                    userService.saveOrUpdateUser(userExcelModel, fieldConfigList, userModel);
                } catch (Exception e) {
                    logger.error("error,userName:{}", userName, e);
                } finally {
                    distributedLock.unlock(lockKey);
                }
            }
        });
        map.put("msg", "succeed");
        return ResponseEntity.ok().body(map);
    }

    /**
     * Export log.
     *
     * @param response the response
     * @param text     the text
     * @throws UnsupportedEncodingException the unsupported encoding exception
     */
    @GetMapping("/exportTxt")
    @ApiOperation(value = "导出text", notes = "导出text")
    public void exportLog(HttpServletResponse response, @RequestParam("text") String text) throws UnsupportedEncodingException {
        String[] split = text.split("￥");
        StringBuilder content = new StringBuilder();
        for (String s : split) {
            content.append(s);
            //换行字符
            content.append("\r\n");
        }
        TextUtil textUtil = new TextUtil();
        textUtil.exportTxt(response, content.toString(), "error");
    }

    /**
     * Export log new.
     *
     * @param response          the response
     * @param createUserRequest the create user request
     * @throws UnsupportedEncodingException the unsupported encoding exception
     */
    @PostMapping("/exportTxtNew")
    @ApiOperation(value = "导出text", notes = "导出text")
    public void exportLogNew(HttpServletResponse response, @RequestBody CreateUserRequestBase createUserRequest) throws UnsupportedEncodingException {
        String text=createUserRequest.getText();
        String[] split = text.split("￥");
        StringBuilder content = new StringBuilder();
        for (String s : split) {
            content.append(s);
            //换行字符
            content.append("\r\n");
        }
        TextUtil textUtil = new TextUtil();
        textUtil.exportTxt(response, content.toString(), "error");
    }

    /**
     * Export error txt.
     *
     * @param response        the response
     * @param errorMsgRequest the error msg request
     * @throws UnsupportedEncodingException the unsupported encoding exception
     */
    @PostMapping("/exportErrorTxt")
    @ApiOperation(value = "导出text", notes = "导出text")
    public void exportErrorTxt(HttpServletResponse response, @RequestBody ErrorMsgRequest errorMsgRequest) throws UnsupportedEncodingException {
        List<String> errorMsgs = errorMsgRequest.getErrorMsg();
        StringBuilder content = new StringBuilder();
        errorMsgs.forEach(msg -> {
            content.append(msg);
            //换行字符
            content.append("\r\n");
        });
        TextUtil textUtil = new TextUtil();
        textUtil.exportTxt(response, content.toString(), "error");
    }

    /**
     * Gets fields.
     *
     * @param userId the user id
     * @param page   the page
     * @return the fields
     */
    @GetMapping("/getFields")
    @ApiOperation(value = "获取用户信息字段", notes = "获取用户信息字段")
    public ResponseEntity getFields(@RequestParam("userId") Long userId, @RequestParam("page") String page) {
        List<FieldsResponse> fieldsResponse = userFieldService.getFields(userId, page);
        return ResponseEntity.ok().body(fieldsResponse);
    }

    /**
     * Gets field configs.
     *
     * @param page the page
     * @return the field configs
     */
    @GetMapping("/getFieldConfigs")
    @ApiOperation(value = "获取用户信息字段配置", notes = "获取用户信息字段配置")
    public ResponseEntity getFieldConfigs(@RequestParam("page") String page) {
        List<UserFieldConfig> configs = userFieldConfigService.getFieldConfigs(page);
        return ResponseEntity.ok().body(configs);
    }

    /**
     * Gets entry emp.
     *
     * @param pageable the pageable
     * @param date     the date
     * @return the entry emp
     */
    @GetMapping("/getEntryEmp")
    @ApiOperation(value = "获取入职人员列表(未添加系统账号的)", notes = "获取入职人员列表")
    public ResponseEntity getEntryEmp(Pageable pageable, @RequestParam(value = "date", required = false) String date) {
        Page<UserResponse> UserResponse = userService.getEntryEmp(pageable,date);
        return ResponseEntity.ok().body(UserResponse);
    }

    /**
     * Gets leave emp.
     *
     * @param pageable the pageable
     * @return the leave emp
     */
    @GetMapping("/getLeaveEmp")
    @ApiOperation(value = "获取离职人员列表", notes = "获取离职人员列表")
    public ResponseEntity getLeaveEmp(Pageable pageable) {
        Page<UserResponse> userResponse = userService.getLeaveEmp(pageable);
        return ResponseEntity.ok().body(userResponse);
    }

    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;

    /**
     * Get sum today money response entity.
     *
     * @param userModel the user model
     * @return the response entity
     */
    @GetMapping(value = "/getSumTodayMoney")
    public ResponseEntity<Map<String,String>> getSumTodayMoney(@ApiIgnore @CurrentOperator UserModel userModel){
        Map<String, String> resMap = userService.getSumTodayMoney(userModel);
        return ResponseEntity.ok(resMap);
    }

    /**
     * 批量更新用户
     *
     * @param request   the request
     * @param userModel the user model
     */
    @PostMapping("batchUpdateUsers")
    public void batchUpdateUsers(@RequestBody @Valid BatchUpdateUserRequest request, @CurrentOperator UserModel userModel) {
        aresPlusFeignClient.batchUpdateUsers(request, userModel.getToken());
    }

    /**
     * Get all users by dept response entity.
     *
     * @param deptCode the dept code
     * @return the response entity
     */
    @ApiOperation(value = "手机号查询uid（质检）", notes = "手机号查询uid（质检）")
    @GetMapping(value = "/getAllUsersByDept")
    public ResponseEntity getAllUsersByDept(String deptCode){
        List<User> users  = userService.findUsersByDeptCode(deptCode);
        String result = JSON.toJSONString(users, SerializerFeature.DisableCircularReferenceDetect);
        return ResponseEntity.ok(result);
    }

    /**
     * Get user by user name response entity.
     *
     * @param userName the user name
     * @return the response entity
     */
    @ApiOperation(value = "查询用户信息（质检）", notes = "查询用户信息（质检）")
    @GetMapping(value = "/getUserByUserName")
    public ResponseEntity getUserByUserName(String userName){
        List<User> byUserName = userRepository.findByUserName(userName);
        if(CollectionUtils.isNotEmpty(byUserName)){
            return ResponseEntity.ok(byUserName.get(0));
        }
        return null;
    }

    /**
     * Query all users response entity.
     *
     * @param req      the req
     * @param pageable the pageable
     * @return the response entity
     */
    @ApiOperation(value = "角色管理-用户列表查询", notes = "角色管理-用户列表查询")
    @PostMapping(value = "/queryAllUsers")
    public ResponseEntity<Page<QueryAllUsersResponse>> queryAllUsers(@RequestBody QueryAllUsersRequest req, Pageable pageable){
        Page<QueryAllUsersResponse> res = userService.queryAllUsers(req, pageable);
        return ResponseEntity.ok(res);
    }

    /**
     * 角色违规情况
     *
     * @param userModel the user model
     * @return the response entity
     */
    @ApiOperation(value = "角色违规情况", notes = "角色违规情况")
    @GetMapping(value = "/isViolation")
    public ResponseEntity<ViolationResultResponse> isViolation(@CurrentOperator UserModel userModel){
        return systemBasisFeignClient.newIsViolation(userModel.getUserName());
    }

    /**
     * 根据用户名获取用户基本信息
     *
     * @param userName the user name
     * @return the user list by user name
     */
    @ApiOperation(value = "根据用户名获取用户基本信息", notes = "根据用户名获取用户基本信息")
    @GetMapping("/getUserListByUserName")
    public Object getUserListByUserName(@RequestParam(value = "userName", required = false) String userName) {
        if(StringUtils.isBlank(userName)){
            return ResponseEntity.ok().body(new ArrayList<>());
        }
        List<Map<String, Object>> baseInfo = userRepository.getUserListByUserName(userName);
        return ResponseEntity.ok().body(baseInfo);
    }
}



package cn.fintecher.fplms.service.web;

import cn.caijiajia.aresplus.dto.req.DepartmentReq;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.annotation.CurrentOperator;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.resultutils.ResultResponse;
import cn.fintecher.fplms.common.resultutils.ResultResponseUtil;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.OperatorUtil;
import cn.fintecher.fplms.common.utils.ShortUUID;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.QOutSourceBatchRecordTemp;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.model.request.CreateDepartmentRequest;
import cn.fintecher.fplms.service.model.request.UpdateDepartmentRequest;
import cn.fintecher.fplms.service.model.response.QueryUserOrDeptResponse;
import cn.fintecher.fplms.service.model.response.SubDepartmentResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.resource.CaseInfoRecordResource;
import cn.fintecher.fplms.service.service.DepartmentService;
import cn.fintecher.fplms.service.service.UserRoleDataAuthService;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.common.enums.ProfessionalStatus.ONTHEJOB;

/**
 * @Author: SunHao
 * @Date: 2018-09-04 18:13
 * @Description:
 */
@RestController
@RequestMapping("/api/departmentController")
@Api(value = "机构信息管理")
@Slf4j
public class DepartmentController {

    private static final Logger logger = LoggerFactory.getLogger(DepartmentController.class);

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CaseInfoRecordResource domainClient;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private UserRoleDataAuthService userRoleDataAuthService;

    @Autowired
    private OutSourceCompanyRepository outSourceCompanyRepository;

    @Autowired
    private OutSourceBatchRecordTempRepository outSourceBatchRecordTempRepository;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;

    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    @ApiOperation(value = "创建组织机构", notes = "创建组织机构")
    @PostMapping(value = "/createDepartment")
    public ResponseEntity<Void> createDepartment(@Valid @RequestBody CreateDepartmentRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        if (userRoleDataAuthService.isDataAuthSelf(userModel)) {
            throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
        }
        // 找到父部门
        List<User> users = userRepository.findByUserNameAndUserStatus(request.getDeptOwnerUserName(), ONTHEJOB);
        if (StringUtils.isNotBlank(request.getDeptOwnerUserName()) && CollectionUtils.isEmpty(users)) {
            throw new CjjClientException(ErrorResponseConstant.DEPT_OWNER_USERNAME_IS_NULL_CODE,
                    ErrorResponseConstant.DEPT_OWNER_USERNAME_IS_NULL_MSG);
        }
        //查询填写机构负责人是否为管理员
        User byUserNameAndIsDel = userRepository.findByUserNameAndIsAdminAndIsDel(request.getDeptOwnerUserName(), 1,1);
        if(byUserNameAndIsDel == null){
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_ADD_USER_CODE,
                    ErrorResponseConstant.DEPARTMENT_ADD_USER_MSG);
        }
        Optional<Department> parentOptional = departmentRepository.findById(request.getParentId());
        if (!parentOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_PARENT_IS_NOT_EXIST_CODE,
                    ErrorResponseConstant.DEPARTMENT_PARENT_IS_NOT_EXIST_MSG);
        }
        Department parentDept = parentOptional.get();
        if (OperatorUtil.isAdministrator(userModel)) {
            boolean existed = (Objects.isNull(parentDept.getParent()) || Objects.isNull(parentDept.getParent().getParent())) &&
                    Objects.equals(request.getDeptType(), DepartmentType.OUTER);
            if (existed) {
                throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_IS_NOT_CREATE_OUT_DEPARTMENT_CODE,
                        ErrorResponseConstant.DEPARTMENT_IS_NOT_CREATE_OUT_DEPARTMENT_MSG);
            }
        }
        boolean deptNameExists = departmentRepository.exists(QDepartment.department.deptName.eq(request.getDeptName()));
        if (deptNameExists) {
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_NAME_IS_EXIST_CODE,
                    ErrorResponseConstant.DEPARTMENT_NAME_IS_EXIST_MSG);
        }

        DateTime tempDT = new DateTime();
        Department department = new Department();
        MyBeanUtils.copyProperties(request, department);
        department.setOperatorRealName(userModel.getRealName());
        department.setOperatorId(userModel.getUserId());
        department.setParent(parentDept);
        // 默认启用
        department.setDeptStatus(CommonState.ENABLED);
        department.setDeptCode(parentDept.getDeptCode().concat("_").concat(ShortUUID.generateShortUuid()));
        department.setCreatedAt(tempDT);
        department.setUpdatedAt(tempDT);
        department.setOperatorRealName(userModel.getRealName());
        department.setOperatorId(userModel.getUserId());
        department.setDeptOwnerUserName(request.getDeptOwnerUserName());
        department.setDeptOwnerRealName(CollectionUtils.isNotEmpty(users) ? users.get(0).getRealName() : "");
        departmentRepository.save(department);
        jacksonObjectRedisTemplate.delete(CollectionRedisKey.DepartmentInfo.REDIS_KEY);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "获取本级及以下机构", notes = "获取本级及以下机构")
    @GetMapping(value = "/querySubDepartment")
    public ResponseEntity<List<SubDepartmentResponse>> querySubDepartment(@ApiIgnore @CurrentOperator UserModel userModel) {
        Long deptId = userModel.getDeptId();
        List<Department> departments = new ArrayList<>();
        departments.addAll(departmentService.getParentIdBySubDepartments(deptId));
        Type listType = new TypeToken<List<SubDepartmentResponse>>() {
        }.getType();
        List<SubDepartmentResponse> list = modelMapper.map(departments, listType);
        return ResponseEntity.ok().body(list);
    }

    @ApiOperation(value = "获取本级及以下机构-数据权限", notes = "获取本级及以下机构-数据权限")
    @GetMapping(value = "/sub/department/get")
    public List<SubDepartmentResponse> getSubDepartment(@ApiIgnore @CurrentOperator UserModel userModel) {
        return departmentService.getSubDepartment(userModel);
    }

    @ApiOperation(value = "资料库查询组织机构", notes = "资料库查询组织机构")
    @GetMapping(value = "/getValueDatas")
    public ResponseEntity<QueryUserOrDeptResponse>  getValueDatas(String userId, String deptCode, String type,String companyCode) {
        QueryUserOrDeptResponse queryUserOrDeptResponse = new QueryUserOrDeptResponse();
        if("queryAllDepartments".equals(type)&& ObjectUtil.isEmpty(userId) &&ObjectUtil.isEmpty(deptCode)){//委外组织机构全量查询接口
            List<Department> departments = departmentRepository.queryDepartmentsByDeptType("OUTER");
            if(ObjectUtil.isNotEmpty(departments)){
                queryUserOrDeptResponse.getDeptList().addAll(departments);
                queryUserOrDeptResponse.setMessage("success");
                return ResponseEntity.ok().body(queryUserOrDeptResponse);
            }
        }
        if("queryUserInfoByDeptCode".equals(type)&& ObjectUtil.isEmpty(userId)){//根据委外组织机构编号查询该组织机构下所有的人员信息
            List<User> users =  userRepository.queryUserByDeptCode(deptCode);
            if(ObjectUtil.isNotEmpty(users)){
                queryUserOrDeptResponse.getUserList().addAll(users);
                queryUserOrDeptResponse.setMessage("success");
                return ResponseEntity.ok().body(queryUserOrDeptResponse);
            }
        }
        if("queryDepartmentsByUserId".equals(type)&&ObjectUtil.isEmpty(deptCode)){//根据委外userId查询当前用户的组织机构信息
            List<Department> departments = departmentRepository.queryDepartmentsByUserId(userId);
            if(ObjectUtil.isNotEmpty(departments)){
                queryUserOrDeptResponse.getDeptList().addAll(departments);
                queryUserOrDeptResponse.setMessage("success");
                return ResponseEntity.ok().body(queryUserOrDeptResponse);
            }
        }
        if("isThereCase".equals(type)&&ObjectUtil.isNotEmpty(companyCode)){
            List<CaseInfoRecord> caseInfoRecords = caseInfoRecordRepository.findAllByDeptCodes(companyCode);
            if(ObjectUtil.isNotEmpty(caseInfoRecords)){
                queryUserOrDeptResponse.setCaseCount(caseInfoRecords.size());
            }
            return ResponseEntity.ok().body(queryUserOrDeptResponse);
        }
        queryUserOrDeptResponse.setMessage("error:请检查入参");
        return ResponseEntity.ok().body(queryUserOrDeptResponse);
    }

    @ApiOperation(value = "获取同级及以上机构", notes = "获取同级及以上机构")
    @GetMapping(value = "/queryParentDepartment")
    public ResponseEntity<List<SubDepartmentResponse>> queryParentDepartment(@ApiIgnore @CurrentOperator Long id) {
        logger.debug("REST request to query subDepartment : {}", id);
        List<Department> subDepartments = departmentService.getParentIdBySubDepartments(id);
        List<Long> subIds = new ArrayList<>();
        subDepartments.forEach(e -> subIds.add(e.getId()));
        BooleanBuilder booleanBuilderUser = new BooleanBuilder();
        booleanBuilderUser.and(QDepartment.department.id.notIn(subIds));
        Iterable<Department> all = departmentRepository.findAll(booleanBuilderUser);
        List<Department> departmentsList = IterableUtils.toList(all);
        Type listType = new TypeToken<List<SubDepartmentResponse>>() {
        }.getType();
        List<SubDepartmentResponse> list = modelMapper.map(departmentsList, listType);
        return ResponseEntity.ok().body(list);
    }


    @ApiOperation(value = "获取所有机构(规则码配置催收资源使用)", notes = "获取所有机构(规则码配置催收资源使用)")
    @GetMapping(value = "/queryAllDepartment")
    public ResponseEntity<List<DepartmentVo>> queryAllDepartment(String deptType) {
        List<DepartmentVo> list = systemBasisFeignClient.queryAllDepartmentVos();
        if (StringUtils.isNotBlank(deptType)) {
            if (Objects.equals(deptType, "TEL")) {
                return ResponseEntity.ok().body(list.stream().filter(departmentVo -> departmentVo.getDeptType().equals(DepartmentType.TEL.name())).collect(Collectors.toList()));
            } else {
                return  ResponseEntity.ok().body(list.stream().filter(departmentVo -> departmentVo.getDeptType().equals(DepartmentType.OUTER.name())).collect(Collectors.toList()));
            }
        }
        return ResponseEntity.ok().body(list);
    }

    @ApiOperation(value = "获取所有机构以及用户(规则码配置催收资源使用)", notes = "获取所有机构以及用户(规则码配置催收资源使用)")
    @GetMapping(value = "/queryAllDepartmentAndUser")
    public ResponseEntity<List<SubDepartmentResponse>> queryAllDepartmentAndUser(@ApiIgnore @CurrentOperator UserModel userModel) {
        Iterable<Department> all = departmentRepository.findAll();
        List<Department> departments = IterableUtils.toList(all);
        Type listType = new TypeToken<List<SubDepartmentResponse>>() {
        }.getType();
        List<SubDepartmentResponse> list = modelMapper.map(departments, listType);
        for (SubDepartmentResponse subDepartmentResponse : list) {
            subDepartmentResponse.getUserList().addAll(IterableUtils.toList(userRepository.findAll(QUser.user.department.id.eq(subDepartmentResponse.getId()))));
        }
        return ResponseEntity.ok().body(list);
    }


    @ApiOperation(value = "根据用户获取用户所在机构集合（案件转派使用）", notes = "根据用户获取用户所在机构集合（案件转派使用）")
    @GetMapping(value = "/queryDepartmentByUserIds")
    public ResponseEntity<List<SubDepartmentResponse>> queryDepartmentByUserIds(@RequestParam List<Long> userIds, @ApiIgnore @CurrentOperator UserModel userModel) {
        Iterable<User> allUsers = userRepository.findAll(QUser.user.id.in(userIds));
        Map<Long, Department> map = new HashMap<>();
        if (!IterableUtils.isEmpty(allUsers)) {
            List<Long> departIds = IterableUtils.toList(allUsers).stream().map(a -> a.getDepartment().getId()).collect(Collectors.toList());
            Iterable<Department> all = departmentRepository.findAll(QDepartment.department.id.in(departIds));
            all.forEach(e -> {
                if (Objects.isNull(map.get(e.getId())) && Objects.nonNull(e.getParent())) {
                    map.put(e.getId(), e);
                }
                if (Objects.nonNull(e.getParent()) && Objects.isNull(map.get(e.getParent().getId())) && Objects.nonNull(e.getParent().getParent())) {
                    map.put(e.getParent().getId(), e.getParent());
                }
            });
            Type listType = new TypeToken<List<SubDepartmentResponse>>() {
            }.getType();
            List<SubDepartmentResponse> list = modelMapper.map(map.values(), listType);
            return ResponseEntity.ok().body(list);
        }
        return ResponseEntity.ok().body(null);
    }


    @ApiOperation(value = "修改机构", notes = "修改机构")
    @PutMapping(value = "/updateDepartment")
    public ResponseEntity<Void> updateDepartment(@Valid @RequestBody UpdateDepartmentRequest request, @ApiIgnore @CurrentOperator UserModel userModel) {
        List<User> users = userRepository.findByUserNameAndUserStatus(request.getDeptOwnerUserName(), ONTHEJOB);
        if (StringUtils.isNotBlank(request.getDeptOwnerUserName()) && CollectionUtils.isEmpty(users)) {
            throw new CjjClientException(ErrorResponseConstant.DEPT_OWNER_USERNAME_IS_NULL_CODE,
                    ErrorResponseConstant.DEPT_OWNER_USERNAME_IS_NULL_MSG);
        }
        // 检查重名
        boolean deptNameExists = departmentRepository.exists(QDepartment.department.deptName.eq(request.getDeptName()).and(QDepartment.department.id.ne(request.getId())));
        if (deptNameExists) {
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_NAME_IS_EXIST_CODE,
                    ErrorResponseConstant.DEPARTMENT_NAME_IS_EXIST_MSG);
        }
        // 检查当前机构
        Optional<Department> departmentOptional = departmentRepository.findById(request.getId());
        if (!departmentOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_CODE,
                    ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_MSG);
        }
        //查询填写机构负责人是否为管理员
        User byUserNameAndIsDel = userRepository.findByUserNameAndIsAdminAndIsDel(request.getDeptOwnerUserName(), 1,1);
        if(byUserNameAndIsDel == null){
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_ADD_USER_CODE,
                    ErrorResponseConstant.DEPARTMENT_ADD_USER_MSG);
        }
        Department department = departmentOptional.get();
        // 检查父机构
        Optional<Department> parentOptional;
        // 机构为空
        Department parentDept = null;
        if(null == request.getParentId()){
            parentOptional = departmentRepository.findIsNullByParents().stream().findAny();
        } else {
            parentOptional = departmentRepository.findById(request.getParentId());
            if (!parentOptional.isPresent()) {
                throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_PARENT_IS_NOT_EXIST_CODE,
                        ErrorResponseConstant.DEPARTMENT_PARENT_IS_NOT_EXIST_MSG);
            }
        }
        if (parentOptional.isPresent()) {
            parentDept = parentOptional.get();
            if(parentDept.getId()!=1L){
                //若父级机构不为定级机构，则父子机构的催收方式必须一致
                if(!parentDept.getDeptType().equals(department.getDeptType())){
                    throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_DEPT_TYPE_IS_NOT_SAME_CODE,
                            ErrorResponseConstant.DEPARTMENT_DEPT_TYPE_IS_NOT_SAME_MSG);
                }
            }
        }
        // 检查当前用户下的 用户 机构
        List<Department> allSubDeptList = new ArrayList<>();
        if (Objects.equals(department.getDeptStatus(), CommonState.ENABLED) && Objects.equals(request.getDeptStatus(), CommonState.DISABLED)) {
            boolean exists = userRepository.exists(QUser.user.department.deptCode.startsWith(department.getDeptCode()));
            if (exists) {
                throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_USER_IS_EXIST_CODE,
                        ErrorResponseConstant.DEPARTMENT_USER_IS_EXIST_MSG);
            }
            Iterable<Department> all = departmentRepository.findAll(QDepartment.department.deptCode.like(department.getDeptCode() + "%"));
            allSubDeptList.addAll(IterableUtils.toList(all));
            allSubDeptList.forEach(e -> e.setDeptStatus(CommonState.DISABLED));
        }
        if (Objects.isNull(request.getDeptStatus())) {
            request.setDeptStatus(department.getDeptStatus());
        }
        MyBeanUtils.copyPropertiesIgnoreNull(request, department, "id");
        if (null != request.getParentId()) {
            department.setParent(parentDept);
        }
        department.setDeptOwnerUserName(request.getDeptOwnerUserName());
        department.setDeptOwnerRealName(CollectionUtils.isNotEmpty(users) ? users.get(0).getRealName() : "");
        department.setUpdatedAt(new DateTime());
        allSubDeptList.add(department);
        departmentRepository.saveAll(allSubDeptList);
        jacksonObjectRedisTemplate.delete(CollectionRedisKey.DepartmentInfo.REDIS_KEY);
        return ResponseEntity.ok().body(null);
    }


    /**
     * 物理删除改逻辑删除
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "删除机构", notes = "删除机构")
    @DeleteMapping("{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Optional<Department> departmentOptional = departmentRepository.findById(id);
        if (!departmentOptional.isPresent()) {
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_CODE,
                    ErrorResponseConstant.DEPARTMENT_IS_NOT_EXIST_MSG);
        }
        Department department = departmentOptional.get();
        boolean childExists = departmentRepository.exists(QDepartment.department.parent.id.eq(id));
        if (childExists) {
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_CHILD_IS_EXIST_CODE,
                    ErrorResponseConstant.DEPARTMENT_CHILD_IS_EXIST_MSG);
        }
        boolean existUser = userRepository.exists(QUser.user.department.id.eq(department.getId()));
        if (existUser) {
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_USER_IS_EXIST_CODE,
                    ErrorResponseConstant.DEPARTMENT_USER_IS_EXIST_MSG);
        }
        boolean existCaseInfoRecord = domainClient.existCaseInfoByDeptId(id);
        if (existCaseInfoRecord) {
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_CASE_INFO_IS_EXIST_CODE,
                    ErrorResponseConstant.DEPARTMENT_CASE_INFO_IS_EXIST_MSG);
        }
        QOutSourceBatchRecordTemp batchRecordTemp = QOutSourceBatchRecordTemp.outSourceBatchRecordTemp;
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(batchRecordTemp.status.eq(ApplyStatus.PENDING));
        builder.and(batchRecordTemp.deptId.eq(department.getId()));
        boolean outExists = outSourceBatchRecordTempRepository.exists(builder);
        if(outExists){
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_APPLY_IS_EXIST_CODE,
                    department.getDeptName() + ErrorResponseConstant.DEPARTMENT_APPLY_IS_EXIST_MSG);
        }
        boolean exists = outSourceCompanyRepository.exists(QOutSourceCompany.outSourceCompany.departments.any().id.eq(department.getId()));
        if(exists){
            throw new CjjClientException(ErrorResponseConstant.DEPARTMENT_OUT_SOURCE_COMPANY_IS_EXIST_CODE,
                    ErrorResponseConstant.DEPARTMENT_OUT_SOURCE_COMPANY_IS_EXIST_MSG);
        }
        departmentRepository.delete(department);
        jacksonObjectRedisTemplate.delete(CollectionRedisKey.DepartmentInfo.REDIS_KEY);
        return ResponseEntity.ok().body(null);
    }

    @ApiOperation(value = "按部门类型查询部门和用户", notes = "按部门类型查询部门和用户")
    @GetMapping(value = "/current/sub/department/get")
    public ResponseEntity<List<DepartmentVo>> getCurrentAndSubDepartment(@RequestParam(value = "deptType") String deptType,
                                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        return departmentAndUserForManualAllot(deptType, userModel.getDataAuthDeptIds(), userModel);
    }

    @ApiOperation(value = "按部门类型查询部门和用户", notes = "按部门类型查询部门和用户")
    @GetMapping(value = "/telDepartment")
    public ResponseEntity<List<DepartmentVo>> departmentAndUserForManualAllot(@RequestParam(value = "deptType") String deptType,
                                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        return departmentAndUserForManualAllot(deptType, userModel.getDeptIds(), userModel);
    }

    @ApiOperation(value = "查询当前部门", notes = "查询当前部门")
    @GetMapping(value = "/current/department")
    public ResponseEntity<List<DepartmentVo>> getCurrentDepartment(@RequestParam(value = "deptType") String deptType,
                                                                   @RequestParam(value = "collectionType") String collectionType,
                                                                         @ApiIgnore @CurrentOperator UserModel userModel) {
        return departmentService.getCurrentDepartment(deptType,collectionType, userModel);
    }

    /**
     * 获取部门
     *
     * @param deptType   部门类型
     * @param allDeptIds allDeptIds
     * @param userModel  userModel
     * @return ResponseEntity<List < SubDepartmentResponse>>
     */
    private ResponseEntity<List<DepartmentVo>> departmentAndUserForManualAllot(String deptType, List<Long> allDeptIds, UserModel userModel) {
        log.info("按部门类型查询部门和用户查询开始时间:{},userId:{}", DateUtil.current(), userModel.getUserId());
        if (CollectionUtils.isEmpty(allDeptIds)) {
            logger.info("deptIds is null,userId:{}", userModel.getUserId());
            return ResponseEntity.ok().body(Collections.emptyList());
        }
        List<DepartmentVo> departmentVoList = systemBasisFeignClient.queryAllDepartmentVos();
        // 过滤
        List<DepartmentVo> departments = departmentVoList.stream().filter(departmentVo -> allDeptIds.contains(departmentVo.getId())).collect(Collectors.toList());

        List<DepartmentVo> depts=departments.stream().filter(x->x.getId().equals(userModel.getDeptId())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(depts)){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前未查询到您的组织结构！");
        }
        List<DepartmentVo> list = new ArrayList<>();
        if (Objects.equals(deptType, "TEL")) {
            list.addAll( list.stream().filter(dept -> !Objects.equals(dept.getDeptType(), DepartmentType.OUTER.name())).collect(Collectors.toList()));
        } else {
            list.addAll( list.stream().filter(dept -> !Objects.equals(dept.getDeptType(), DepartmentType.TEL.name())).collect(Collectors.toList()));
        }
        if(CollectionUtils.isEmpty(list)){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "当前未查询到您的组织结构！");
        }
        log.info("部门查询耗时:{},部门总数:{}",DateUtil.current(),list.size());
        return ResponseEntity.ok().body(list);
    }


    @ApiOperation(value = "按部门类型-查询部门信息(不包含用户信息)", notes = "按部门类型-查询部门信息(不包含用户信息)")
    @GetMapping(value = "/departmentByType")
    public ResponseEntity<List<SubDepartmentResponse>> departmentForOuter(@RequestParam(value = "deptType") String deptType,
                                                                          @ApiIgnore @CurrentOperator UserModel userModel) {
        return ResponseEntity.ok().body(departmentService.departmentForOuter(deptType, userModel));
    }

    @ApiOperation(value = "根据机构名模糊查询机构-返回前20条", notes = "根据机构名模糊查询机构-返回前20条")
    @GetMapping(value = "/queryDepartment")
    public ResponseEntity<List<SubDepartmentResponse>> queryDepartment(@RequestParam(value = "deptName") String deptName,
                                                                       @ApiIgnore @CurrentOperator UserModel userModel) {
        List<SubDepartmentResponse> SubDepartmentResponse = departmentService.queryDepartment(deptName);
        return ResponseEntity.ok().body(SubDepartmentResponse);
    }

    @ApiOperation(value = "获取机构信息", notes = "获取机构信息")
    @GetMapping(value = "/queryDepartmentByCode")
    public ResponseEntity<List<SubDepartmentResponse>> queryDepartmentByCode(String deptCode) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(QDepartment.department.deptCode.eq(deptCode));
        Iterable<Department> all = IterableUtils.toList(departmentRepository.findAll(builder));
        List<Department> departments = IterableUtils.toList(all);
        Type listType = new TypeToken<List<SubDepartmentResponse>>() {
        }.getType();
        List<SubDepartmentResponse> list = modelMapper.map(departments, listType);
        list.forEach(part -> {
            if(part.getParentId() != null){
                Department departmentById = departmentRepository.findDepartmentById(part.getParentId());
                if(departmentById != null){
                    part.setParentCode(departmentById.getDeptCode());
                }
            }
        });
        return ResponseEntity.ok().body(list);
    }

    @ApiOperation(value = "获取所有机构(规则码配置催收资源使用)", notes = "获取所有机构(规则码配置催收资源使用)")
    @GetMapping(value = "/queryAllDepartments")
    public ResponseEntity<List<SubDepartmentResponse>> queryAllDepartments() {
        List<Department> departments = departmentRepository.findAll();
        Type listType = new TypeToken<List<SubDepartmentResponse>>() {
        }.getType();
//        logger.info("结果{}",departments);
        List<SubDepartmentResponse> list = modelMapper.map(departments, listType);
        list.forEach(part -> {
            if(part.getParentId() != null){
                Department departmentById = departmentRepository.findDepartmentById(part.getParentId());
                if(departmentById != null){
                    part.setParentCode(departmentById.getDeptCode());
                }
            }
        });
        return ResponseEntity.ok().body(list);
    }

    @ApiOperation(value = "获取所有所属机构", notes = "获取所有所属机构")
    @GetMapping(value = "/queryDepartmentsByOwner")
    public ResponseEntity<List<SubDepartmentResponse>> queryDepartmentsByOwner(@ApiIgnore @CurrentOperator UserModel userModel) {
        List<SubDepartmentResponse> list = departmentService.queryDepartmentsByOwner(userModel);
        return ResponseEntity.ok().body(list);
    }

    @ApiOperation(value = "获取数据权限下的机构", notes = "获取数据权限下的机构")
    @PostMapping(value = "/dataAuth/tree")
    public ResultResponse<List<DepartmentTreeVo>> queryDepartmentTree(@Valid @RequestBody DepartmentReq req, @ApiIgnore @CurrentOperator UserModel userModel) {
        List<DepartmentTreeVo> departmentTreeVoList = systemBasisFeignClient.queryDepartmentTree(req, userModel.getToken());
        return ResultResponseUtil.success(departmentTreeVoList);
    }

}

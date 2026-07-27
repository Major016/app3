package cn.fintecher.fplms.service.service;

import cn.afterturn.easypoi.excel.ExcelImportUtil;
import cn.afterturn.easypoi.excel.entity.ImportParams;
import cn.afterturn.easypoi.excel.entity.result.ExcelImportResult;
import cn.caijiajia.callassist.common.req.CreateSessionReq;
import cn.caijiajia.callassist.common.resp.CreateSessionXunHuanResp;
import cn.caijiajia.callassist.common.resp.ResultDto;
import cn.caijiajia.callassist.feignclient.CallAssistFeignClient;
import cn.caijiajia.collectionbase.common.ConstantsConfig;
import cn.caijiajia.collectionbase.enums.AccountStatus;
import cn.caijiajia.collectionbase.enums.BusinessType;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.metricquery.common.req.MetricRecordQueryReq;
import cn.caijiajia.metricquery.common.resp.MetricRecordQueryResp;
import cn.caijiajia.metricquery.feignclient.MetricQueryFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.AresContstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.Md5;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.common.utils.SystemParamKey;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.common.vo.ResourceAuthVo;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.dto.RoleDTO;
import cn.fintecher.fplms.service.model.AllotRunningModel;
import cn.fintecher.fplms.service.model.UserExcelModel;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.QueryAllUsersResponse;
import cn.fintecher.fplms.service.model.response.RegionalConfigResponse;
import cn.fintecher.fplms.service.model.response.UserResponse;
import cn.fintecher.fplms.service.model.response.UserSimpleResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.enums.BatchImportUserUploadType;
import cn.fintecher.fplms.service.service.enums.LoginStatus;
import cn.fintecher.fplms.service.service.enums.RemarkTypeEnum;
import cn.fintecher.fplms.service.utils.UserExcelVerifyHandler;
import cn.fintecher.fplms.service.utils.UserExcelVerifyHandlerCover;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static cn.fintecher.fplms.common.enums.ProfessionalStatus.DIMISSION;
import static cn.fintecher.fplms.common.enums.ProfessionalStatus.ONTHEJOB;

/**
 * @Author: qijigui
 * @Date: 2018-09-07 16:18
 * @Description: 用户服务类
 */
@Slf4j
@Service("userService")
public class UserService {
    @Autowired
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;
    @Autowired
    private RegionalConfigRepository regionalConfigRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    SystemLoginLogRepository systemLoginLogRepository;
    @Autowired
    private ResourceService resourceService;
    @Autowired
    private UserFieldRepository userFieldRepository;
    @Autowired
    private UserChangeLogRepository userChangeLogRepository;
    @Autowired
    private InnerssoUserRepository innerssoUserRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private MetricQueryFeignClient metricQueryFeignClient;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    DepartmentRepository departmentRepository;
    @Autowired
    private Configs configs;
    @Autowired
    private CallAssistFeignClient callAssistFeignClient;
    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private UserRoleRepository userRoleRepository;
    @Autowired
    private RoleService roleService;
    @javax.annotation.Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private UserRoleDataAuthService userRoleDataAuthService;
    @Autowired
    private SystemParamService systemParamService;
    @Autowired
    private UserExcelVerifyHandler userExcelVerifyHandler;
    @Autowired
    private UserExcelVerifyHandlerCover userExcelVerifyHandlerCover;
    @Autowired
    private PlcUserAgentInfoService plcUserAgentInfoService;
    @Autowired
    private PlcUserHccService plcUserHccService;
    @Autowired
    private CloudMobileAccountService cloudMobileAccountService;
    @Autowired
    private MobileAccountService mobileAccountService;
    @javax.annotation.Resource
    private ConstantConfigService constantConfigService;
    @Value("${overdue.time}")
    private Integer overdueTime;

    /**
     * user 复制到 userModel
     *
     * @param user 用户实体类
     * @return 用户模型类
     */
    public UserModel copyUserToModel(User user) {
        UserModel userModel = new UserModel();
        MyBeanUtils.copyProperties(user, userModel);
        userModel.setUserId(user.getId());
        userModel.setHandCode(user.getEmployeeNumber());
        userModel.setIsAdmin(user.getIsAdmin());
        userModel.setDeptCode(user.getDepartment().getDeptCode());
        userModel.setDeptId(user.getDepartment().getId());
        userModel.setDeptName(user.getDepartment().getDeptName());
        userModel.setDepartmentType(user.getDepartment().getDeptType());
        //查询机构下面所有人
        List<Long> allUserId = userRepository.findIdByDeptId(user.getDepartment().getId());
        userModel.setDeptInAllUserId(allUserId);
        return userModel;
    }

    /**
     * String ipAddr = AddressUtils.getIpAddr(request)
     *
     * @param token 登录凭证
     * @param userModel 用户模型类
     * @param ipAddr ip地址
     */
    public void saveToken(String token, UserModel userModel, String ipAddr) {
        String oldUserToken = (String) jacksonObjectRedisTemplate.opsForValue().get(Constants.USER_TOKEN_REDIS + userModel.getUserId());
        if (StringUtils.isNotBlank(oldUserToken) && !token.equals(oldUserToken)) {
            jacksonObjectRedisTemplate.delete(Constants.USER_ID_REDIS + oldUserToken);
            this.saveSystemLoginLog(userModel, RemarkTypeEnum.AUTO_LOGIN_OUT.getDesc(), ipAddr, LoginStatus.SUC.getCode(), "您的账号已在其它设备登录");
        }
        jacksonObjectRedisTemplate.opsForValue().set(Constants.USER_TOKEN_REDIS + userModel.getUserId(), token, overdueTime, TimeUnit.MINUTES);
        jacksonObjectRedisTemplate.opsForValue().set(Constants.USER_ID_REDIS + token, String.valueOf(userModel.getUserId()), overdueTime, TimeUnit.MINUTES);
        jacksonObjectRedisTemplate.opsForValue().set(Constants.USER_ENTITY_REDIS + userModel.getUserId(), userModel, overdueTime, TimeUnit.MINUTES);
        jacksonObjectRedisTemplate.opsForSet().add(Constants.USER_LOGIN_SET, userModel.getUserId());
        jacksonObjectRedisTemplate.expireAt(Constants.USER_LOGIN_SET, cn.fintecher.fplms.service.utils.DateUtils.getTimeAtEndOfDay(new Date()));
        getUserResource(userModel, overdueTime);
    }

    /**
     * 更新用户缓存
     *
     * @param userModel 用户模型类
     */
    public void updateUserModelCache(UserModel userModel) {
        jacksonObjectRedisTemplate.opsForValue().set(Constants.USER_ENTITY_REDIS + userModel.getUserId(), userModel, overdueTime, TimeUnit.MINUTES);
    }

    /**
     * 获取用户资源权限
     *
     * @param userModel 用户模型类
     * @param ov 过期时间
     */
    private void getUserResource(UserModel userModel, int ov) {
        List<ResourceAuthVo> resourceAuthVoList = new ArrayList<>();
        List<Resource> lsitResource = resourceService.getAllByResource("Y", new ArrayList<>(userModel.getRoleIds()));
        List<Long> dependenciesList = new ArrayList<>();
        if (lsitResource != null && lsitResource.size() > 0) {
            HashSet hs;
            for (Resource res : lsitResource) {
                if (res.getDependencies() != null) {
                    // 比较依赖接口|依赖CODE|依赖ID “,“分隔 Join interface
                    String[] joinInterfaces = res.getDependencies().split(",");
                    if (joinInterfaces != null) {
                        for (String str : joinInterfaces) {
                            if (!"".equals(str)) {
                                dependenciesList.add(Long.parseLong(str));
                            }
                        }
                    }
                }
            }
            if (dependenciesList.size() > 0) {
                List<Resource> dependenciesResource = resourceService.getDependenciesByResource("Y", dependenciesList.size() == 0 ? null : dependenciesList);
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
        jacksonObjectRedisTemplate.opsForValue().set(Constants.USER_RESOURCE_REDIS + userModel.getUserId(), resourceAuthVoList != null ? resourceAuthVoList : null, ov, TimeUnit.MINUTES);
    }

    /**
     * 保存登录日志
     *
     * @param userModel 用户模型类
     */
    public void saveSystemLoginLog(UserModel userModel, String remark, String ip, String loginStatus, String failureReason) {
        SystemLoginLog systemLogs = new SystemLoginLog();
        if (Objects.equals(remark, RemarkTypeEnum.AUTO_LOGIN_OUT.getDesc())) {
            systemLogs.setOperator("system");
        } else {
            systemLogs.setOperator(userModel.getUserName());
        }
        systemLogs.setOperateTime(new Date());
        systemLogs.setRemark(remark);
        systemLogs.setClientIp(ip);
        systemLogs.setFailureReason(failureReason);
        systemLogs.setLoginStatus(loginStatus);
        systemLogs.setCreatedAt(new Date());
        systemLogs.setUpdatedAt(new Date());

        systemLoginLogRepository.save(systemLogs);
    }

    /**
     * 保存登录日志
     *
     * @param remark        类型
     * @param ip            ip
     * @param loginStatus   登录状态
     * @param failureReason 失败原因
     */
    public void saveSystemLoginLog(String remark, String ip, String loginStatus, String failureReason) {
        SystemLoginLog systemLogs = new SystemLoginLog();
        systemLogs.setOperator("system");
        systemLogs.setOperateTime(new Date());
        systemLogs.setRemark(remark);
        systemLogs.setClientIp(ip);
        systemLogs.setFailureReason(failureReason);
        systemLogs.setLoginStatus(loginStatus);
        systemLogs.setCreatedAt(new Date());
        systemLogs.setUpdatedAt(new Date());
        systemLoginLogRepository.save(systemLogs);
    }

    /**
     * 保存日志
     *
     * @param operator      操作人
     * @param remark        类型
     * @param ip            ip
     * @param loginStatus   登录状态
     * @param failureReason 失败原因
     */
    public void saveSystemLoginLog(String operator, String remark, String ip, String loginStatus, String failureReason) {
        Date now = new Date();
        SystemLoginLog systemLogs = new SystemLoginLog();
        systemLogs.setOperator(operator);
        systemLogs.setOperateTime(now);
        systemLogs.setRemark(remark);
        systemLogs.setClientIp(ip);
        systemLogs.setFailureReason(failureReason);
        systemLogs.setLoginStatus(loginStatus);
        systemLogs.setCreatedAt(now);
        systemLogs.setUpdatedAt(now);
        systemLoginLogRepository.save(systemLogs);
    }

    /**
     * 保存日志
     *
     * @param operator      操作人
     * @param remark        类型
     * @param ip            ip
     * @param loginStatus   登录状态
     * @param failureReason 失败原因
     * @param field         业务唯一Id
     */
    public void saveSystemLoginLog(String operator, String remark, String ip, String loginStatus, String failureReason, String field) {
        Date now = new Date();
        SystemLoginLog systemLogs = new SystemLoginLog();
        systemLogs.setOperator(operator);
        systemLogs.setOperateTime(now);
        systemLogs.setRemark(remark);
        systemLogs.setClientIp(ip);
        systemLogs.setFailureReason(failureReason);
        systemLogs.setLoginStatus(loginStatus);
        systemLogs.setField(field);
        systemLogs.setCreatedAt(now);
        systemLogs.setUpdatedAt(now);
        systemLoginLogRepository.save(systemLogs);
    }

    /**
     * 根据id查询地区配置
     *
     * @param id 地区配置id
     * @return RegionalConfigResponse
     */
    public RegionalConfigResponse getRegionalConfigById(Long id) {
        RegionalConfig caseQueueOptional =
                regionalConfigRepository.findById(id).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "地区配置不存在"));
        RegionalConfigResponse regionalConfigResponse = new RegionalConfigResponse();
        MyBeanUtils.copyProperties(caseQueueOptional, regionalConfigResponse);
        return regionalConfigResponse;
    }

    /**
     * 生成UUID
     *
     * @return UUID字符串
     */
    public String getUUID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString();
    }

    public List<User> userList(List<Long> userIds) {
        QUser qUser = QUser.user;
        BooleanBuilder builder = new BooleanBuilder().and(qUser.id.in(userIds))
                .and(qUser.userStatus.eq(ONTHEJOB));
        return IterableUtils.toList(userRepository.findAll(builder));
    }

    /**
     * 保存员工配置属性
     *
     * @param user          新建的用户
     * @param operatorUser  操作的用户
     * @param fieldCodeList 保存的数据
     */
    public void saveUserProfileField(User user, UserModel operatorUser, List<UserProfileFieldRequest> fieldCodeList) {
        Date now = new Date();
        List<UserField> userFieldList = fieldCodeList.stream().map(code -> {
            UserField userField = new UserField();
            userField.setUserId(user.getId());
            userField.setFieldCode(code.getFieldCode());
            userField.setFieldValue(code.getFieldValue());
            userField.setOperatorId(operatorUser.getUserId());
            userField.setOperatorRealName(operatorUser.getRealName());
            userField.setCreatedAt(now);
            userField.setUpdatedAt(now);
            return userField;
        }).collect(Collectors.toList());
        userFieldRepository.saveAll(userFieldList);

        UserChangeLog userChangeLog = new UserChangeLog();
        org.springframework.beans.BeanUtils.copyProperties(user, userChangeLog);
        userChangeLog.setUserId(user.getId());
        userChangeLog.setIsDelete(user.getIsDel());
        userChangeLog.setCreatedAt(now);
        userChangeLog.setUpdatedAt(now);
        if (!fieldCodeList.isEmpty()) {
            Map<String, String> collect = userFieldList.stream()
                    .collect(Collectors.toMap(UserField::getFieldCode, f -> Optional.ofNullable(f.getFieldValue()).orElse(""),
                            (key1, key2) -> key2));
            userChangeLog.setDataInfo(JSONObject.toJSONString(collect));
        }
        userChangeLogRepository.save(userChangeLog);
    }

    /**
     * 更新员工配置属性
     *
     * @param user          更新的用户
     * @param operatorUser  操作的用户
     * @param fieldCodeList 保存的数据
     */
    public void updateUserProfileField(User user, UserModel operatorUser, List<UserProfileFieldRequest> fieldCodeList) {
        fieldCodeList.forEach(code -> {
            List<UserField> userFieldList = userFieldRepository.findByUserIdAndFieldCode(user.getId(), code.getFieldCode());
            Date now = new Date();
            // 存在则更新
            if (CollectionUtils.isNotEmpty(userFieldList)) {
                userFieldList.forEach(userField -> {
                    userField.setFieldValue(code.getFieldValue());
                    userField.setOperatorId(operatorUser.getUserId());
                    userField.setOperatorRealName(operatorUser.getRealName());
                    userField.setUpdatedAt(now);
                });
                userFieldRepository.saveAll(userFieldList);
            } else {
                // 不存在则插入
                UserField userField = new UserField();
                userField.setUserId(user.getId());
                userField.setFieldCode(code.getFieldCode());
                userField.setFieldValue(code.getFieldValue());
                userField.setOperatorId(operatorUser.getUserId());
                userField.setOperatorRealName(operatorUser.getRealName());
                userField.setCreatedAt(now);
                userField.setUpdatedAt(now);
                userFieldRepository.save(userField);
            }
        });
    }

    /**
     * T-1入职人员
     *
     * @param pageable 分页参数
     * @param queryDate 查询日期
     * @return Page<UserResponse>
     */
    public Page<UserResponse> getEntryEmp(Pageable pageable,String queryDate) {
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        long current = System.currentTimeMillis();
        long dayZoneMillis = current - (current + TimeZone.getDefault().getRawOffset()) % (1000 * 3600 * 24);
        Date dayZone = new Date(dayZoneMillis);
        // 如果传入查询日期不为空,则解析传入的日期
        if (StringUtils.isNotBlank(queryDate)) {
            String date = queryDate.substring(0, 10);
            Date queryDay = cn.fintecher.fplms.service.utils.DateUtils.parseDateTime(date, cn.fintecher.fplms.service.utils.DateUtils.YMD2);
            if(Objects.nonNull(queryDay)){
                dayZone = queryDay;
            }
        }
        booleanBuilder.and(QInnerssoUser.innerssoUser.isDeleted.eq((byte) 0))
                .and(QInnerssoUser.innerssoUser.active.eq((byte) 1))
                .and(QInnerssoUser.innerssoUser.entryTime.gt(DateUtils.addDays(dayZone, -1)))
                .and(QInnerssoUser.innerssoUser.entryTime.loe(dayZone));
                //.and(QInnerssoUser.innerssoUser.entryTime.between(DateUtils.addDays(dayZone, -1), dayZone));
        Page<InnerssoUser> InnerssoUsers = innerssoUserRepository.findAll(booleanBuilder, pageable);
        List<InnerssoUser> content = InnerssoUsers.getContent();
        List<UserResponse> userResponses = new ArrayList<>();
        for (InnerssoUser innerssoUser : content) {
            UserResponse userResponse = new UserResponse();
            Optional<User> user = userRepository.findOne(QUser.user.userName.eq(innerssoUser.getUserName()));
            if (user.isPresent()) {
                User user1 = user.get();
                userResponse = modelMapper.map(user1, UserResponse.class);
                List<UserField> userFields = userFieldRepository.findByUserId(user1.getId());
                userResponse.setFieldCodeList(new HashSet<>(userFields));
                userResponse.setAgentId(user1.getId());
                userResponse.setDeptName(user1.getDepartment().getDeptName());
                if (Objects.nonNull(user1.getRoles())) {
                    List<String> collect = user1.getRoles().stream().map(Role::getRoleName).collect(Collectors.toList());
                    List<Long> roleIds = user1.getRoles().stream().map(Role::getId).collect(Collectors.toList());
                    String roleName = Joiner.on(",").join(collect);
                    userResponse.setRoleName(roleName);
                    userResponse.setRoleIds(roleIds);
                }
                if (CollectionUtils.isNotEmpty(userFields)) {
                    Optional<UserField> first = userFields.stream()
                            .filter(e -> "module".equals(e.getFieldCode()))
                            .findFirst();
                    if (first.isPresent()) {
                        userResponse.setModule(first.get().getFieldValue());
                    }
                }

            }
            userResponse.setEmployeeNumber(innerssoUser.getEmpNo());
            userResponse.setRealName(innerssoUser.getFullName());
            userResponse.setUserName(innerssoUser.getUserName());
            userResponse.setUserStatus(ONTHEJOB);
            userResponse.setEntryTime(innerssoUser.getEntryTime());
            userResponses.add(userResponse);
        }
        Page<UserResponse> userResponsePage = new PageImpl<>(userResponses, InnerssoUsers.getPageable(), InnerssoUsers.getTotalElements());
        return userResponsePage;
    }

    /**
     * 获取离职人员列表 北森离职
     *
     * @param pageable 分页参数
     * @return Page<UserResponse>
     */
    public Page<UserResponse> getLeaveEmp(Pageable pageable) {
        long current = System.currentTimeMillis();
        long dayZoneMillis = current - (current + TimeZone.getDefault().getRawOffset()) % (1000 * 3600 * 24);
        Date dayZone = new Date(dayZoneMillis);
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QInnerssoUser.innerssoUser.isDeleted.eq((byte) 0))
                .and(QInnerssoUser.innerssoUser.active.eq((byte) 0))
                .and(QInnerssoUser.innerssoUser.resignationTime.between(DateUtils.addDays(dayZone, -1), dayZone));
        Page<InnerssoUser> InnerssoUsers = innerssoUserRepository.findAll(booleanBuilder, pageable);
        List<InnerssoUser> content = InnerssoUsers.getContent();
        List<UserResponse> userResponses = new ArrayList<>();
        for (InnerssoUser innerssoUser : content) {
            UserResponse userResponse = new UserResponse();
            Optional<User> user = userRepository.findOne(QUser.user.userName.eq(innerssoUser.getUserName()));
            if (user.isPresent()) {
                User user1 = user.get();
                userResponse = modelMapper.map(user1, UserResponse.class);
                List<UserField> userFields = userFieldRepository.findByUserId(user1.getId());
                userResponse.setFieldCodeList(new HashSet<>(userFields));
                userResponse.setAgentId(user1.getId());
                userResponse.setDeptName(user1.getDepartment().getDeptName());
                if (Objects.nonNull(user1.getRoles())) {
                    List<String> collect = user1.getRoles().stream().map(Role::getRoleName).collect(Collectors.toList());
                    List<Long> roleIds = user1.getRoles().stream().map(Role::getId).collect(Collectors.toList());
                    String roleName = Joiner.on(",").join(collect);
                    userResponse.setRoleName(roleName);
                    userResponse.setRoleIds(roleIds);
                }
                if (Objects.nonNull(userFields)) {
                    Optional<UserField> first = userFields.stream()
                            .filter(e -> "module".equals(e.getFieldCode()))
                            .findFirst();
                    if (first.isPresent()) {
                        userResponse.setModule(first.get().getFieldValue());
                    }
                }
            }
            userResponse.setEmployeeNumber(innerssoUser.getEmpNo());
            userResponse.setRealName(innerssoUser.getFullName());
            userResponse.setUserName(innerssoUser.getUserName());
            userResponse.setUserStatus(DIMISSION);
            userResponse.setEntryTime(innerssoUser.getEntryTime());
            userResponses.add(userResponse);
        }
        Page<UserResponse> userResponsePage = new PageImpl<>(userResponses, InnerssoUsers.getPageable(), InnerssoUsers.getTotalElements());
        return userResponsePage;
    }

        /**
         * 权限关闭日期
         *
         * @param modifyUserRequestUser 修改用户请求类
         * @param user                  用户实体类
         */
    public void permissionClosingDate(ModifyUserRequestBase modifyUserRequestUser, User user) {
        log.info("modifyUserRequestUser:{}", JSONObject.toJSONString(modifyUserRequestUser));
        List<UserProfileFieldRequest> fieldCodeList1 = modifyUserRequestUser.getFieldCodeList();
        if (CollectionUtils.isNotEmpty(fieldCodeList1)) {
            Optional<UserProfileFieldRequest> permissionClosingDate1 = fieldCodeList1.stream().filter(u -> StringUtils.equals(u.getFieldCode(), "permissionClosingDate")).findFirst();
            if (permissionClosingDate1.isPresent()) {
                String fieldValue = permissionClosingDate1.get().getFieldValue();
                if (StringUtils.isNotEmpty(fieldValue)) {
                    DateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd");
                    try {
                        Date parse = simpleDateFormat.parse(fieldValue);
                        if (parse.before(new Date())) {
                            user.setProportion(new BigDecimal(0));
                            user.setCaseSwitch(SwitchState.CLOSE);
                        }
                    } catch (ParseException e) {
                        log.error("权限关闭日志转换失败,e={}", e);
                    }
                }
            }
        }
    }

    /**
     * 获取经办当日还款总额/每组最高还款
     *
     * @param userModel userModel
     * @return Map<String, String>
     */
    public Map<String, String> getSumTodayMoney(UserModel userModel) {
        Map<String, String> resMap = new HashMap<>();

        Map<String, String> mapOverdue = this.queryMetricRecords(Constant.CAL_COL_REPAY_OVERDUE_AMOUN_ID, "id", userModel.getUserId());
        if(!mapOverdue.isEmpty() && StringUtils.isNotEmpty(mapOverdue.get("id"))){
            resMap.put("sumOverdueRepay", mapOverdue.get("id"));
        }else{
            resMap.put("sumOverdueRepay", "0");
        }

        Map<String, String> map = this.queryMetricRecords(Constant.CAL_COL_REPAY_AMOUN_ID, "id", userModel.getUserId());
        if(!map.isEmpty() && StringUtils.isNotEmpty(map.get("id"))){
            resMap.put("sumRepay", map.get("id"));
        }else{
            resMap.put("sumRepay", "0");
        }

        Map<String, String> queryOverdueRecords = this.queryMetricRecords(Constant.CAL_COL_REPAY_OVERDUE_AMOUNT_DEPT, "current_dept_id", userModel.getDeptId());
        if(!queryOverdueRecords.isEmpty() && StringUtils.isNotEmpty(queryOverdueRecords.get("current_dept_id"))) {
            resMap.put("bigDecimalOverdueGroup", queryOverdueRecords.get("current_dept_id"));
        }else{
            resMap.put("bigDecimalOverdueGroup", "0");
        }


        Map<String, String> queryMetricRecords = this.queryMetricRecords(Constant.CAL_COL_REPAY_AMOUNT_DEPT, "current_dept_id", userModel.getDeptId());
        if(!queryMetricRecords.isEmpty() && StringUtils.isNotEmpty(queryMetricRecords.get("current_dept_id"))) {
            resMap.put("bigDecimalGroup", queryMetricRecords.get("current_dept_id"));
        }else{
            resMap.put("bigDecimalGroup", "0");
        }
        return resMap;
    }

    /**
     * 获取经办当日还款总额/每组最高还款
     *
     * @param metricName 指标名称
     * @param labelName  标签名称
     * @param labelValue 标签值
     * @return Map<String, String>
     */
    public Map<String, String> queryMetricRecords(String metricName, String labelName, Long labelValue) {
        if (StringUtils.isEmpty(metricName)) {
            return null;
        }
        Map<String, String> resMap = new HashMap<>();
        MetricRecordQueryReq metricRecordQueryReq = new MetricRecordQueryReq();

        List<MetricRecordQueryReq.Condition> conditionList = new ArrayList<>();
        MetricRecordQueryReq.Condition condition = new MetricRecordQueryReq.Condition();
        condition.setMetricName(metricName);

        Map<String, List<String>> labels = new HashMap<>();
        labels.put(labelName, Arrays.asList(String.valueOf(labelValue)));
        condition.setLabels(labels);
        conditionList.add(condition);

        metricRecordQueryReq.setConditions(conditionList);
        try {
            MetricRecordQueryResp metricRecordQueryResp = metricQueryFeignClient.queryMetricRecords(metricRecordQueryReq);
            if (Objects.nonNull(metricRecordQueryResp)) {
                Map<String, MetricRecordQueryResp.MetricData> respData = metricRecordQueryResp.getData();
                MetricRecordQueryResp.MetricData metricData = respData.get(metricName);
                metricData.getRecords().stream().forEach(record -> {
                    String s = record.getLabels().get(labelName);
                    if (s.equals(labelValue.toString())) {
                        resMap.put(labelName, record.getValue());
                    }
                });
                return resMap;
            }
        } catch (Exception e) {
            log.warn("调用adb查询标签异常e:{}", e.getMessage());
            resMap.put(labelName, "0");
            return resMap;
        }
        return null;
    }

    /**
     * 根据用户ID查询用户信息
     *
     * @param userId 用户ID
     * @return 用户实体类
     */
    public User findById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }

    /**
     * 根据部门编码查询部门下所有用户
     *
     * @param deptCode 部门编码
     * @return 用户实体类列表
     */
    public List<User> findUsersByDeptCode(String deptCode) {
        Department codeByDepartment = departmentRepository.getCodeByDepartment(deptCode);
        if(codeByDepartment != null){
            List<Department> parentIdBySubDepartments = departmentService.getParentIdBySubDepartments(codeByDepartment.getId());
            if(CollectionUtils.isNotEmpty(parentIdBySubDepartments)){
                List<Long> collect = parentIdBySubDepartments.stream().map(Department::getId).collect(Collectors.toList());
                List<User> byDeptIdAndUserStatusAndIsDel = userRepository.findUsersByDeptCode(collect, 1);
                return byDeptIdAndUserStatusAndIsDel;
            }
        }
        return null;

    }

        /**
         * 根据部门编码查询部门下所有用户（包含子部门）
         *
         * @param deptCode 部门编码
         * @return 用户实体类列表
         */
    public List<User> findUsersByDeptCodeV2(String deptCode) {
        Department codeByDepartment = departmentRepository.getCodeByDepartment(deptCode);
        if(codeByDepartment != null){
            List<Department> parentIdBySubDepartments = departmentService.getParentIdBySubDepartmentsV2(codeByDepartment.getId());
            if(CollectionUtils.isNotEmpty(parentIdBySubDepartments)){
                List<Long> collect = parentIdBySubDepartments.stream().map(Department::getId).collect(Collectors.toList());
                List<User> byDeptIdAndUserStatusAndIsDel = userRepository.findUsersByDeptCode(collect, 1);
                return byDeptIdAndUserStatusAndIsDel;
            }
        }
        return null;

    }

    /**
     * 查询所有用户
     *
     * @param req      查询所有用户请求类
     * @param pageable 分页信息
     * @return 用户实体类列表
     */
    public Page<QueryAllUsersResponse> queryAllUsers(QueryAllUsersRequest req, Pageable pageable) {
        BooleanBuilder booleanBuilder = req.generateQueryBuilder();
        Page<User> all = userRepository.findAll(booleanBuilder, pageable);
        List<User> content = all.getContent();
        Type type = new TypeToken<List<QueryAllUsersResponse>>() {
        }.getType();
        List<QueryAllUsersResponse> responses = modelMapper.map(content, type);
        Map<Long, Department> deptMap = content.stream().collect(Collectors.toMap(User::getId, User::getDepartment));
        responses.forEach(v -> v.setDeptName(deptMap.get(v.getId()).getDeptName()));
        return new PageImpl<>(responses, all.getPageable(), all.getTotalElements());
    }

    /**
     * 设置坐席辅助信息
     * @param userModel userModel
     */
    public void setCallAssistInfo(UserModel userModel){
        //获取用户坐席辅助类型
        CallAssistInfo callAssistInfo = new CallAssistInfo();
        callAssistInfo.setInitVisible(true);
        callAssistInfo.setStopVisible(true);
        callAssistInfo.setCacheLogin(false);

        if("close".equals(configs.getInitVisible())){
            callAssistInfo.setInitVisible(false);
        }
        if("close".equals(configs.getStopVisible())){
            callAssistInfo.setStopVisible(false);
        }
        if("open".equals(configs.getCacheLogin())){
            callAssistInfo.setCacheLogin(true);
        }

        callAssistInfo.setAssistToken("");
        callAssistInfo.setMessage("");
        callAssistInfo.setOnlyUseKnowledgebase(true);
        if(userModel.getCallAssistType()==null|| CallAssistType.NO_ASSIST.equals(userModel.getCallAssistType())){
            userModel.setCallAssistInfo(callAssistInfo);
            return ;
        }
        try{
            //获取token
            ResultDto resultDto= callAssistFeignClient.queryTokenByStaffId(userModel.getUserName());
            if(resultDto == null || resultDto.getCode().intValue()!=200){
                callAssistInfo.setMessage("获取循环token失败，请联系运营人员确认您在循环是否有账号！");
                userModel.setCallAssistInfo(callAssistInfo);
                return ;
            }
            JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(resultDto.getData()));
            callAssistInfo.setAssistToken(jsonArray.getString(0));
            if(CallAssistType.SYNC_ASSIST.equals(userModel.getCallAssistType())){
                callAssistInfo.setOnlyUseKnowledgebase(false);
            }
            userModel.setCallAssistInfo(callAssistInfo);
        }catch (Exception e){
            log.warn("setCallAssistInfo err:req:{}",userModel.getUid(),e);
            callAssistInfo.setMessage("获取循环token失败，请联系运营人员确认您在循环是否有账号！");
            userModel.setCallAssistInfo(callAssistInfo);
        }



    }

    /**
     * 创建呼叫辅助session
     * @param userModel userModel
     * @param assistCreateSessionRequest assistCreateSessionRequest
     * @return Map<String,Object> 呼叫辅助session信息
     */
    public Map<String,Object> createAssistSession(UserModel userModel, AssistCreateSessionRequest assistCreateSessionRequest){
        Map<String,Object> msg = new HashMap<>();
        if(StringUtils.isEmpty(assistCreateSessionRequest.getCallId())&&StringUtils.isEmpty(assistCreateSessionRequest.getConnId())){
            log.warn("参数为空:{}",assistCreateSessionRequest);
            throw new CjjClientException(1000110, "创建一对一会话失败，【connId和callId为空】");

        }
        //判断当前经办是否是实时辅助
        User user =userRepository.findOneByUserName(userModel.getUserName());
        if(user==null||!CallAssistType.SYNC_ASSIST.equals(user.getCallAssistType())){
            log.warn("没有实时辅助资格:{}",userModel);
            throw new CjjClientException(1000110, "创建一对一会话失败，【没有实时辅助资格】");
        }
        String callType="";
        String caseNumber="";
        if(StringUtils.isEmpty(assistCreateSessionRequest.getCallId())&&StringUtils.isNotEmpty(assistCreateSessionRequest.getConnId())){
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByConnId(assistCreateSessionRequest.getConnId());
            if(plcCallRecord!=null){
                assistCreateSessionRequest.setCallId(plcCallRecord.getCallId());
                callType=plcCallRecord.getCallType();
                caseNumber=plcCallRecord.getCaseNumber();
            }else{
                log.warn("根据connid没查到callid:{}",assistCreateSessionRequest);
                throw new CjjClientException(1000111, "创建一对一会话失败，【通话记录不存在】");
            }
        }
        if(StringUtils.isNotEmpty(assistCreateSessionRequest.getCallId())){
            PlcCallRecord plcCallRecord = plcCallRecordReposittory.findByCallId(assistCreateSessionRequest.getCallId());
            if(plcCallRecord==null){
                log.error("createAssistSession,通话记录不存在,callId:{}",assistCreateSessionRequest.getCallId());
                throw new CjjClientException(1000111, "创建一对一会话失败，【通话记录不存在】");
            }else{
                callType=plcCallRecord.getCallType();
                caseNumber=plcCallRecord.getCaseNumber();
            }
        }
        String uid = "";
        String customerName="";
        if(StringUtils.isNotEmpty(caseNumber)){

            CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
            if(caseInfo!=null){
                uid =caseInfo.getUid();
                customerName=caseInfo.getCustomerName();
            }
        }

        CreateSessionReq createSessionReq = new CreateSessionReq();
        createSessionReq.setCallId(assistCreateSessionRequest.getCallId());
        createSessionReq.setCallUuid(assistCreateSessionRequest.getCallUuid());
        createSessionReq.setUid(uid);
        createSessionReq.setStaffId(userModel.getUserName());
        createSessionReq.setCallType(callType);
        createSessionReq.setCustomerName(customerName);
        ResultDto resultDto = null;
        try{
            resultDto=callAssistFeignClient.createSession(createSessionReq);
            log.info("createAssistSession,req:{},resp:{}",assistCreateSessionRequest,resultDto);
        }catch (Exception e){
            log.warn("createAssistSession,创建session失败,callId:{}",assistCreateSessionRequest.getCallId(),e);
            throw new CjjClientException(1000112, "创建一对一会话失败，【"+e.getMessage()+"】");
        }

        if(resultDto.getCode().intValue()!=200){
            log.warn("createAssistSession,创建session失败,callId:{},resp:{}",assistCreateSessionRequest.getCallId(),resultDto);
            throw new CjjClientException(1000112, "创建一对一会话失败，"+resultDto.getMessage());
        }
        CreateSessionXunHuanResp createSessionXunHuanReq = JSON.parseObject(JSON.toJSONString(resultDto.getData()),CreateSessionXunHuanResp.class);

        msg.put("callAssistSessionId",createSessionXunHuanReq.getId());
        return msg;

    }

    /**
     * 获取用户会话超时时间
     *
     * @param userModel userModel
     * @return int 会话超时时间
     */
    public int getTimeLength(UserModel userModel){
        int timeLenth = overdueTime;
        try{
            Predicate<Long> p1 = roleId->configs.getSessionTimeLengthRoleList().stream().anyMatch(roleIda ->(roleId.equals(roleIda)));
            List<Long> newRoleList = userModel.getRoleIds().stream().filter(p1).collect(Collectors.toList());
            if(!org.springframework.util.CollectionUtils.isEmpty(newRoleList)){
                timeLenth=configs.getRoleSessionTimeLength();
            }
        }catch (Exception e){
            log.warn("getTimeLength error,userModel:{}",userModel,e);
        }
        return timeLenth;
    }

    /**
     * 批量操作用户的角色-删除
     *
     * @param request req
     * @return List<Long>
     */
    @Transactional(rollbackFor = Exception.class)
    public List<Long> batchAllotRoleWhenDel(BatchEditUserRequest request) {
        this.checkBeforeBatchDelUserRole(request);
        return this.batchDelUserRole(request);
    }

    /**
     * 批量操作用户的角色-删除
     *
     * @param request req
     * @return List<Long>
     */
    private List<Long> batchDelUserRole(BatchEditUserRequest request) {
        List<Long> userIdList = request.getUserIds();
        List<Long> roleIdList = request.getRoleIds();
        userIdList.forEach(userId -> userRoleRepository.deleteUserRole(userId, roleIdList));
        return userIdList;
    }

    /**
     * 更新用户角色权限缓存
     *
     * @param userIdList userIdList
     */
    public void updateUserRoleAuthCache(List<Long> userIdList) {
        threadPoolTaskExecutor.execute(() -> roleService.updateUserRoleAuthCacheByUserId(userIdList));
    }

    /**
     * 校验批量操作用户的角色-删除
     *
     * @param request req
     */
    private void checkBeforeBatchDelUserRole(BatchEditUserRequest request) {
        List<Long> userIdList = request.getUserIds();
        List<Long> roleIdList = request.getRoleIds();
        List<Long> errorUserIdList;
        List<UserRole> userRoleList = userRoleRepository.queryByUserId(userIdList);
        if (CollectionUtils.isEmpty(userRoleList)) {
            errorUserIdList = userIdList;
        } else {
            errorUserIdList = new ArrayList<>();
            Map<Long, List<Long>> userRoleMap = userRoleList.stream().collect(Collectors.groupingBy(UserRole::getUserId,
                    Collectors.mapping(UserRole::getRoleId, Collectors.toList())));
            userRoleMap.forEach((userId, roleIds) -> {
                roleIds.removeAll(roleIdList);
                if (roleIds.isEmpty()) {
                    errorUserIdList.add(userId);
                }
            });
        }
        if (CollectionUtils.isNotEmpty(errorUserIdList)) {
            List<String> errorUserNameList = userRepository.queryUserNameByUserId(errorUserIdList);
            throw new CjjClientException(ErrorResponseConstant.USER_ROLE_LIMIT_CODE,
                    String.join(AresContstant.COMMA_CHAR_CN, errorUserNameList).concat(ErrorResponseConstant.USER_ROLE_LIMIT_MSG));
        }
    }

    /**
     * 获取用户
     *
     * @param createUserRequest createUserRequest
     * @param userModel userModel
     * @param pageable pageable
     * @return Page<UserResponse>
     */
    public Page<UserResponse> getAllUsers(CreateUserRequestBase createUserRequest, UserModel userModel,
                                          Pageable pageable) {
        // 最大查询条数限制
        int pageSize = pageable.getPageSize();
        if (pageSize > 200) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PAGE_SIZE_LIMIT);
        }
        // 模糊查询处理
        createUserRequest.setUserName(StringUtils.isBlank(createUserRequest.getUserName()) ? null : "%" + createUserRequest.getUserName() + "%");
        createUserRequest.setEmployeeNumber(StringUtils.isBlank(createUserRequest.getEmployeeNumber()) ? null : "%" + createUserRequest.getEmployeeNumber() + "%");
        // 查询逻辑处理
        BooleanBuilder booleanBuilderUser = createUserRequest.generateAllQueryBuilder();
        // 机构查询条件处理
        if (Objects.nonNull(createUserRequest.getDeptCode())) {
            Department department = departmentRepository.getCodeByDepartment(createUserRequest.getDeptCode());
            if (null == department) {
                throw new CjjClientException(ErrorResponseConstant.CASE_EXIST_FOR_DEPARTMENT_CODE,
                        ErrorResponseConstant.CASE_EXIST_FOR_DEPARTMENT_MSG);
            }
            List<Long> deptIds = departmentService.getParentIdBySubDepartmentsId(department.getId());
            if (CollectionUtils.isEmpty(deptIds)) {
                throw new CjjClientException(ErrorResponseConstant.CASE_EXIST_FOR_DEPARTMENT_CODE,
                        ErrorResponseConstant.CASE_EXIST_FOR_DEPARTMENT_MSG);
            }
            // 与db数据权限取交集
            Optional.ofNullable(userRoleDataAuthService.getLimitDeptIdByDataAuthFromDb(userModel)).ifPresent(deptIds::retainAll);
            if (CollectionUtils.isEmpty(deptIds)) {
                return Page.empty();
            }
            booleanBuilderUser.and(QUser.user.department.id.in(deptIds));
        }
        List<Long> userIdByModuleList = null;
        // 模块单选【历史版本】
        if (StringUtils.isNotBlank(createUserRequest.getModule())) {
            userIdByModuleList = userFieldRepository.queryUserIdByFieldCodeAndFieldValue("module", createUserRequest.getModule());
            // 模块圈出的用户，与db数据权限取交集
            Optional.ofNullable(userRoleDataAuthService.getLimitUserIdByDataAuthFromDb(userModel)).ifPresent(userIdByModuleList::retainAll);
            if (CollectionUtils.isEmpty(userIdByModuleList)) {
                return Page.empty();
            }
            booleanBuilderUser.and(QUser.user.id.in(userIdByModuleList));
        }
        // 模块多选【新版本】
        if (CollectionUtils.isNotEmpty(createUserRequest.getModules())) {
            userIdByModuleList = userFieldRepository.queryUserIdByFieldCodeAndFieldValue("module", createUserRequest.getModules());
            // 模块圈出的用户，与db数据权限取交集
            Optional.ofNullable(userRoleDataAuthService.getLimitUserIdByDataAuthFromDb(userModel)).ifPresent(userIdByModuleList::retainAll);
            if (CollectionUtils.isEmpty(userIdByModuleList)) {
                return Page.empty();
            }
            booleanBuilderUser.and(QUser.user.id.in(userIdByModuleList));
        }
        if (CollectionUtils.isEmpty(userIdByModuleList)) {
            // db数据权限限制
            Optional.ofNullable(userRoleDataAuthService.getLimitUserIdByDataAuthFromDb(userModel)).ifPresent(userIdList -> booleanBuilderUser.and(QUser.user.id.in(userIdList)));
        }
        booleanBuilderUser.and(QUser.user.isDel.eq(CommonFlag.YES.getCode()));
        Page<User> userRepositoryAll = userRepository.findAll(booleanBuilderUser, pageable);
        return this.assembleUserResponse(userRepositoryAll);
    }

    /**
     * 组装用户信息
     *
     * @param userRepositoryAll userRepositoryAll
     * @return Page<UserResponse>
     */
    private Page<UserResponse> assembleUserResponse(Page<User> userRepositoryAll) {
        List<User> userList = userRepositoryAll.getContent();
        List<UserResponse> userResponses = new ArrayList<>();
        for (User u : userList) {
            UserResponse userResponse = modelMapper.map(u, UserResponse.class);
            userResponse.setAgentId(u.getId());
            userResponse.setDeptName(u.getDepartment().getDeptName());
            userResponse.setFieldCodeList(u.getField());
            if (Objects.nonNull(u.getRoles())) {
                List<String> collect = u.getRoles().stream().map(Role::getRoleName).collect(Collectors.toList());
                List<Long> roleIds = u.getRoles().stream().map(Role::getId).collect(Collectors.toList());
                String roleName = Joiner.on(",").join(collect);
                userResponse.setRoleName(roleName);
                userResponse.setRoleIds(roleIds);
            }
            if (Objects.nonNull(u.getField())) {
                Optional<UserField> first = u.getField().stream()
                        .filter(e -> "module".equals(e.getFieldCode()))
                        .findFirst();
                first.ifPresent(userField -> userResponse.setModule(userField.getFieldValue()));
            }
            userResponses.add(userResponse);
        }
        return new PageImpl<>(userResponses, userRepositoryAll.getPageable(), userRepositoryAll.getTotalElements());
    }

    /**
     * 校验数据权限
     *
     * @param userExcelModelList userExcelModelList
     * @param type               type
     * @param userModel          userModel
     */
    public void checkDataAuthBeforeUpload(List<UserExcelModel> userExcelModelList, String type, UserModel userModel) {
        Set<Long> deptIdList = userRoleDataAuthService.getLimitDeptIdByDataAuthFromDb(userModel);
        List<Long> userIdList = BatchImportUserUploadType.append.name().equals(type) ?
                Collections.emptyList() : userRoleDataAuthService.getLimitUserIdByDataAuthFromDb(userModel, deptIdList);
        if (CollectionUtils.isEmpty(deptIdList) && CollectionUtils.isEmpty(userIdList)) {
            return;
        }
        boolean isOneLimitDataAuth = userExcelModelList.stream().anyMatch(userExcelModel -> {
            Long deptId = userExcelModel.getDeptId();
            boolean isLimitDataAuth = CollectionUtils.isNotEmpty(deptIdList) && deptId != null && !deptIdList.contains(deptId);
            if (isLimitDataAuth) {
                return true;
            }
            Long userId = userExcelModel.getId();
            isLimitDataAuth = CollectionUtils.isNotEmpty(userIdList) && userId != null && !userIdList.contains(userId);
            return isLimitDataAuth;
        });
        if (isOneLimitDataAuth) {
            throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE,
                    ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
        }
    }

    /**
     * 获取错误提示
     *
     * @param result result
     * @return StringBuffer
     */
    public StringBuffer getErrorText(ExcelImportResult<UserExcelModel> result) {
        StringBuffer text = new StringBuffer();
        for (UserExcelModel entity : result.getFailList()) {
            int line = entity.getRowNum() + 1;
            text.append("第").append(line).append("行的错误是：").append(entity.getErrorMsg());
            text.append("￥");
        }
        return text;
    }

    /**
     * 获取Excel数据
     *
     * @param multipartFile multipartFile
     * @param type          type
     * @param userModel     userModel
     * @return ExcelImportResult<UserExcelModel>
     * @throws Exception Exception
     */
    public ExcelImportResult<UserExcelModel> getUserExcelModelExcelImportResult(MultipartFile multipartFile, String type, UserModel userModel) throws Exception {
        ExcelImportResult<UserExcelModel> result;
        ImportParams params = new ImportParams();
        params.setHeadRows(1);
        params.setTitleRows(1);
        params.setNeedVerify(true);
        if (BatchImportUserUploadType.cover.name().equals(type)) {
            params.setVerifyHandler(userExcelVerifyHandlerCover);
            result = ExcelImportUtil.importExcelMore(multipartFile.getInputStream(), UserExcelModel.class, params);
            UserExcelVerifyHandlerCover.threadLocal.remove();
            return result;
        }
        if (BatchImportUserUploadType.append.name().equals(type)) {
            if (userRoleDataAuthService.isDataAuthSelf(userModel)) {
                throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
            }
            params.setVerifyHandler(userExcelVerifyHandler);
            result = ExcelImportUtil.importExcelMore(multipartFile.getInputStream(), UserExcelModel.class, params);
            UserExcelVerifyHandler.threadLocal.remove();
            return result;
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.UN_SUPPORT_OPERATION_TYPE_MSG);
    }

    /**
     * 保存或者更新用户
     *
     * @param userExcelModel userExcelModel
     * @param fieldConfigList fieldConfigList
     * @param userModel userModel
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateUser(UserExcelModel userExcelModel, List<String> fieldConfigList, UserModel userModel) {
        User user = new User();
        // 判断用户是否存在
        User userExist = userRepository.queryByUserNameAndEmployeeNumber(userExcelModel.getEmployeeNumber(), userExcelModel.getUserName());
        if (null != userExist) {
            // DB现有字段复制
            MyBeanUtils.copyPropertiesIgnoreNull(userExist, user);
        }
        // 要修改的项复制
        MyBeanUtils.copyPropertiesIgnoreNull(userExcelModel, user);
        Department department = new Department();
        department.setId(userExcelModel.getDeptId());
        user.setProportion((new BigDecimal(userExcelModel.getProportion())).setScale(1, RoundingMode.DOWN));
        user.setIsAdmin(Integer.parseInt(userExcelModel.getIsAdmin()));
        user.setCaseSwitch(userExcelModel.getCaseSwitch());
        user.setDepartment(department);
        user.setOperatorId(userModel.getUserId());
        user.setOperatorRealName(userModel.getRealName());
        user.setIsDel(CommonFlag.YES.getCode());
        UserChangeLog userChangeLog = new UserChangeLog();
        BeanUtils.copyProperties(user, userChangeLog);
        userChangeLog.setId(null);
        Date date = new Date();
        if (null != userExist) {
            if (Objects.equals(user.getUserStatus(), DIMISSION)) {
                plcUserAgentInfoService.remove(userExist.getId(), userModel);
                plcUserHccService.delUserAgentRecordByUserId(userExist.getId(), userModel);
                cloudMobileAccountService.removeCloudMobileAccount(userExist.getUserName(), userModel.getUserName());

                // 新增：删除工作手机配置
                mobileAccountService.deleteMobileAccountsByUserName(userExist.getUserName(), userModel);
            }
            Set<Role> roles = userExcelModel.getRoles();
            user.setRoles(roles);
            user.setPassword(userExist.getPassword());
            user.setCreatedAt(userExist.getCreatedAt());
            user.setUpdatedAt(new Date());
            user.setId(userExist.getId());
            user.setEntryTime(cn.fintecher.fplms.service.utils.DateUtils.parseDateTime(userExcelModel.getEntryTime(), cn.fintecher.fplms.service.utils.DateUtils.YMD3));
            user.setDeptChangeDate(userExist.getDeptChangeDate());
            if (userExist.getDepartment() != null && !department.getId().equals(userExist.getDepartment().getId())) {
                user.setDeptChangeDate(date);
                userChangeLog.setPreDeptChangeDate(userExist.getDeptChangeDate());
                userChangeLog.setPreDeptId(userExist.getDepartment().getId());
            }
            userChangeLog.setIsDelete(user.getIsDel());
            userChangeLog.setCreatedAt(date);
            userChangeLog.setUpdatedAt(date);
            userChangeLog.setDeptChangeDate(user.getDeptChangeDate());
            userChangeLog.setPreDeptId(userExist.getDepartment().getId());
            userChangeLog.setPreDeptChangeDate(userExist.getDeptChangeDate());
            List<UserField> userFields = userFieldRepository.findByUserId(user.getId());
            if (CollectionUtils.isNotEmpty(userFields)) {
                Map<String, String> collect = userFields.stream()
                        .collect(Collectors.toMap(UserField::getFieldCode, f -> Optional.ofNullable(f.getFieldValue()).orElse(""),
                                (key1, key2) -> key2));
                userChangeLog.setDataInfo(JSONObject.toJSONString(collect));
                userFieldRepository.deleteInBatch(userFields);
            }
        } else {
            // 新增时默认业务类型：催收
            user.setBusinessType(BusinessType.COLLECTION.name());
            // 默认累计违规次数
            user.setViolationTimes(0);
            // 默认账号状态
            user.setAccountStatus(AccountStatus.NORMAL.name());
            Set<Role> roles = userExcelModel.getRoles();
            user.setRoles(roles);
            user.setEntryTime(cn.fintecher.fplms.service.utils.DateUtils.parseDateTime(userExcelModel.getEntryTime(), cn.fintecher.fplms.service.utils.DateUtils.YMD3));
            user.setDeptChangeDate(date);
            user.setCreatedAt(date);
            user.setUpdatedAt(user.getCreatedAt());
            user.setPassword(Md5.mD5Encode(Md5.mD5Encode(systemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, userModel.getCompanyCode()))));
            userChangeLog.setDeptChangeDate(user.getDeptChangeDate());
            userChangeLog.setUserId(user.getId());
            userChangeLog.setIsDelete(user.getIsDel());
            userChangeLog.setCreatedAt(date);
            userChangeLog.setUpdatedAt(date);
            userChangeLog.setDeptChangeDate(user.getDeptChangeDate());
        }
        user = userRepository.save(user);
        List<UserField> userFieldList = this.getUserFieldList(userExcelModel, fieldConfigList, user.getId(), userModel);
        userFieldRepository.saveAll(userFieldList);
        userChangeLog.setUserId(user.getId());
        userChangeLogRepository.save(userChangeLog);
    }

    /**
     * 获取用户属性
     *
     * @param userExcelModel userExcelModel
     * @param fields         fields
     * @param id             id
     * @param userModel      userModel
     * @return List<UserField>
     */
    private List<UserField> getUserFieldList(UserExcelModel userExcelModel,
                                                   List<String> fields,
                                                   Long id,
                                                   UserModel userModel) {
        Date date = new Date();
        List<UserField> userFields = new LinkedList<>();
        fields.forEach(f -> {
            try {
                Object fieldValue = UserExcelModel.class.getDeclaredMethod(getMethodName(f)).invoke(userExcelModel);
                if (Objects.nonNull(fieldValue)) {
                    UserField userField = new UserField();
                    userField.setUserId(id);
                    userField.setFieldCode(f);
                    userField.setFieldValue(fieldValue.toString());
                    userField.setOperatorId(userModel.getUserId());
                    userField.setCreatedAt(date);
                    userField.setUpdatedAt(date);
                    userField.setOperatorRealName(userModel.getRealName());
                    userFields.add(userField);
                }
            } catch (Exception e) {
                log.error("用户field赋值失败 userId:{}, 字段：{}", id, f, e);
            }
        });
        return userFields;
    }

    /**
     * 获取方法名称
     *
     * @param str str
     * @return String
     */
    private String getMethodName(String str) {
        char[] ch = str.toCharArray();
        if (ch[0] >= 'a' && ch[0] <= 'z') {
            ch[0] = (char) (ch[0] - 32);
        }
        return "get" + String.valueOf(ch);
    }

    /**
     * 获取当前登陆用户信息
     *
     * @param userModel userModel
     * @return UserSimpleResponse
     */
    public UserSimpleResponse getCurrentLoginUserInfo(UserModel userModel) {
        Optional<User> userOptional = userRepository.findById(userModel.getUserId());
        if (!userOptional.isPresent()) {
            return null;
        }
        User user = userOptional.get();
        UserSimpleResponse userSimpleResponse = new UserSimpleResponse();
        userSimpleResponse.setUserId(userModel.getUserId());
        userSimpleResponse.setUserName(userModel.getUserName());
        userSimpleResponse.setRealName(userModel.getRealName());
        userSimpleResponse.setJobMarket(user.getJobMarket());
        userSimpleResponse.setEmployeeNumber(userModel.getHandCode());
        userSimpleResponse.setDeptId(userModel.getDeptId());
        userSimpleResponse.setDeptName(userModel.getDeptName());
        Optional.ofNullable(user.getRoles())
                .ifPresent(roleSet -> {
                    List<RoleDTO> roleDTOList = roleSet.stream().map(role -> {
                        RoleDTO roleDTO = new RoleDTO();
                        roleDTO.setRoleId(role.getId());
                        roleDTO.setRoleName(role.getRoleName());
                        return roleDTO;
                    }).collect(Collectors.toList());
                    userSimpleResponse.setRoles(roleDTOList);
                });
        return userSimpleResponse;
    }

    /**
     * 获取当前规则码下经办信息
     *
     * @param distributedMode 分配运行模型列表，包含需要查询的用户ID信息。
     * @return 用户信息列表，根据提供的分配运行模型列表中的用户ID查询得到。
     */
    public List<UserModel> getAllUserInfo(List<AllotRunningModel> distributedMode) {
        List<Long> userIds = distributedMode.stream().map(AllotRunningModel::getHandleId).collect(Collectors.toList());
        return getAllUserModel(userIds);
    }

    /**
     * 获取当前规则码下经办信息
     *
     * @param userIds 分配运行模型列表，包含需要查询的用户ID信息。
     * @return 用户信息列表，根据提供的分配运行模型列表中的用户ID查询得到。
     */
    public List<UserModel> getAllUserModel(List<Long> userIds) {
        List<User> users = IterableUtils.toList(userRepository.findAll(new BooleanBuilder().and(QUser.user.id.in(userIds))));
        return users.stream().map(this::copyUserToModel).collect(Collectors.toList());
    }

    /**
     * 获取职场
     *
     * @param userId 用户Id
     * @return String
     */
    public String getJobMarket(Long userId) {
        // 获取职场
        String jobMarket = userRepository.selectJobMarketByUserId(userId);
        if (StringUtils.isBlank(jobMarket)) {
            return StringUtils.EMPTY;
        }
        // 根据Code、父Code，获取名称
        return constantConfigService.getNameByCodeAndParentCode(jobMarket, ConstantsConfig.WORK_PLACE);
    }

    /**
     * 获取部门下所有用户名称
     * @param userDeptId userDeptId
     * @return List<String>
     */
    public List<String> getDeptAllUserNames(Long userDeptId){
        List<DepartmentVo> departmentVoList = departmentService.queryAllDepartmentVos();
        //如果为空直接返回
        if(CollectionUtils.isEmpty(departmentVoList)){
            return null;
        }
        // 父级机构、子级机构Map
        Map<Long, List<Long>> parentIdAndChildrenMap = departmentService.getParentIdAndChildrenMap(departmentVoList);
        // 机构负责人的机构，获取所有子级机构
        Set<Long> ownCurrentDeptAndChildrenSet = new HashSet<>();
        Set<Long> ownDeptChildSet = departmentService.getCurrentAndChildDeptId(parentIdAndChildrenMap, userDeptId);
        ownCurrentDeptAndChildrenSet.addAll(ownDeptChildSet);
        //先判断ownCurrentDeptAndChildrenSet是否为空
        if (CollectionUtils.isEmpty(ownCurrentDeptAndChildrenSet)) {
            return null;
        }
        return userRepository.findUserNameByDeptIdsAndOnJobUser(ownCurrentDeptAndChildrenSet);
    }
}

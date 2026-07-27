package cn.fintecher.fplms.service.service;

import cn.caijiajia.callassist.common.resp.ResultDto;
import cn.caijiajia.callassist.feignclient.CallAssistFeignClient;
import cn.caijiajia.metricquery.feignclient.MetricQueryFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.vo.CallAssistInfo;
import cn.fintecher.fplms.entity.managentment.*;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.dto.RoleDTO;
import cn.fintecher.fplms.service.model.UserExcelModel;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.RegionalConfigResponse;
import cn.fintecher.fplms.service.model.response.UserResponse;
import cn.fintecher.fplms.service.model.response.UserSimpleResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.UserExcelVerifyHandler;
import cn.fintecher.fplms.service.utils.UserExcelVerifyHandlerCover;
import com.querydsl.core.BooleanBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceTest {
    @Mock
    private ValueOperations<String, Object> mockValueOps;
    @Mock
    private SetOperations<String, Object> mockSetValueOps;
    @Mock
    private RedisTemplate<String, Object> mockJacksonObjectRedisTemplate;
    @Mock
    private RegionalConfigRepository mockRegionalConfigRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private SystemLoginLogRepository mockSystemLoginLogRepository;
    @Mock
    private ResourceService mockResourceService;
    @Mock
    private UserFieldRepository mockUserFieldRepository;
    @Mock
    private UserChangeLogRepository mockUserChangeLogRepository;
    @Mock
    private InnerssoUserRepository mockInnerssoUserRepository;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private MetricQueryFeignClient mockMetricQueryFeignClient;
    @Mock
    private DepartmentService mockDepartmentService;
    @Mock
    private DepartmentRepository mockDepartmentRepository;
    @Mock
    private Configs mockConfigs;
    @Mock
    private CallAssistFeignClient mockCallAssistFeignClient;
    @Mock
    private PlcCallRecordReposittory mockPlcCallRecordReposittory;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private UserRoleRepository mockUserRoleRepository;
    @Mock
    private RoleService mockRoleService;
    @Mock
    private ThreadPoolTaskExecutor mockThreadPoolTaskExecutor;
    @Mock
    private UserRoleDataAuthService mockUserRoleDataAuthService;
    @Mock
    private SystemParamService mockSystemParamService;
    @Mock
    private ConstantConfigRepository mockConstantConfigRepository;
    @Mock
    private UserExcelVerifyHandler mockUserExcelVerifyHandler;
    @Mock
    private UserExcelVerifyHandlerCover mockUserExcelVerifyHandlerCover;
    @Mock
    private PlcUserAgentInfoService mockPlcUserAgentInfoService;

    @InjectMocks
    private UserService userServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        ReflectionTestUtils.setField(userServiceUnderTest, "overdueTime", 0);
        userServiceUnderTest.systemLoginLogRepository = mockSystemLoginLogRepository;
        userServiceUnderTest.departmentRepository = mockDepartmentRepository;
    }

    @Test
    public void testCopyUserToModel() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);

        final UserModel expectedResult = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockUserRepository.findIdByDeptId(0L)).thenReturn(Arrays.asList(0L));

        // Run the test
        userServiceUnderTest.copyUserToModel(user);
    }

    @Test
    public void testSaveSystemLoginLog1() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();

        // Run the test
        userServiceUnderTest.saveSystemLoginLog(userModel, "remark", "ip", "loginStatus", "failureReason");
    }

    @Test
    public void testSaveSystemLoginLog2() {
        // Setup
        // Run the test
        userServiceUnderTest.saveSystemLoginLog("remark", "ip", "loginStatus", "failureReason");
    }

    @Test
    public void testGetRegionalConfigById() {
        // Setup
        final RegionalConfigResponse expectedResult = new RegionalConfigResponse();
        expectedResult.setId(0L);
        expectedResult.setAreaName("areaName");
        expectedResult.setAreaCode("areaCode");
        expectedResult.setCityName("cityName");
        expectedResult.setUpdateName("updateName");

        // Configure RegionalConfigRepository.findById(...).
        final RegionalConfig regionalConfig1 = new RegionalConfig();
        regionalConfig1.setId(0L);
        regionalConfig1.setAreaName("areaName");
        regionalConfig1.setAreaCode("areaCode");
        regionalConfig1.setCityName("cityName");
        regionalConfig1.setUpdateName("updateName");
        final Optional<RegionalConfig> regionalConfig = Optional.of(regionalConfig1);
        when(mockRegionalConfigRepository.findById(0L)).thenReturn(regionalConfig);

        // Run the test
        final RegionalConfigResponse result = userServiceUnderTest.getRegionalConfigById(0L);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test(expected = CjjClientException.class)
    public void testGetRegionalConfigById_RegionalConfigRepositoryReturnsAbsent() {
        // Setup
        when(mockRegionalConfigRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        userServiceUnderTest.getRegionalConfigById(0L);
    }

    @Test
    public void testGetUUID() {
        userServiceUnderTest.getUUID();
    }

    @Test
    public void testUserList() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);
        final List<User> expectedResult = Arrays.asList(user);

        // Configure UserRepository.findAll(...).
//        final User user1 = new User();
//        user1.setId(0L);
//        user1.setOperatorId(0L);
//        user1.setOperatorRealName("realName");
//        user1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        user1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        user1.setRealName("fullName");
//        user1.setEmployeeNumber("empNo");
//        user1.setPassword("password");
//        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
//        user1.setCaseSwitch(SwitchState.OPEN);
//        user1.setJobMarket("city");
//        user1.setUserEmail("email");
//        final Department department1 = new Department();
//        department1.setId(0L);
//        department1.setDeptName("deptName");
//        department1.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
//        department1.setDeptCode("deptCode");
//        user1.setDepartment(department1);
//        final Role role1 = new Role();
//        role1.setId(0L);
//        role1.setRoleName("roleName");
//        user1.setRoles(new HashSet<>(Arrays.asList(role1)));
//        final UserField userField1 = new UserField();
//        userField1.setUserId(0L);
//        userField1.setFieldCode("fieldCode");
//        userField1.setFieldValue("fieldValue");
//        userField1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        userField1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        userField1.setOperatorId(0L);
//        userField1.setOperatorRealName("realName");
//        user1.setField(new HashSet<>(Arrays.asList(userField1)));
//        user1.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        user1.setIsAdmin(0);
//        user1.setProportion(new BigDecimal("0.00"));
//        user1.setIsDel(0);
//        user1.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        user1.setUserUid("userUid");
//        user1.setDept("dept");
//        user1.setCallAssistType(CallAssistType.SYNC_ASSIST);
//        final Iterable<User> users = Arrays.asList(user1);
//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(users);

        // Run the test
        userServiceUnderTest.userList(Arrays.asList(0L));
    }

    @Test
    public void testUserList_UserRepositoryReturnsNoItems() {
        // Setup
//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final List<User> result = userServiceUnderTest.userList(Arrays.asList(0L));

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testSaveUserProfileField() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);

        final UserModel operatorUser = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        final UserProfileFieldRequest userProfileFieldRequest = new UserProfileFieldRequest();
        userProfileFieldRequest.setFieldCode("fieldCode");
        userProfileFieldRequest.setFieldValue("fieldValue");
        final List<UserProfileFieldRequest> fieldCodeList = Arrays.asList(userProfileFieldRequest);

        // Run the test
        userServiceUnderTest.saveUserProfileField(user, operatorUser, fieldCodeList);
    }

    @Test
    public void testUpdateUserProfileField() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);

        final UserModel operatorUser = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        final UserProfileFieldRequest userProfileFieldRequest = new UserProfileFieldRequest();
        userProfileFieldRequest.setFieldCode("fieldCode");
        userProfileFieldRequest.setFieldValue("fieldValue");
        final List<UserProfileFieldRequest> fieldCodeList = Arrays.asList(userProfileFieldRequest);

        // Configure UserFieldRepository.findByUserIdAndFieldCode(...).
        final UserField userField1 = new UserField();
        userField1.setUserId(0L);
        userField1.setFieldCode("fieldCode");
        userField1.setFieldValue("fieldValue");
        userField1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField1.setOperatorId(0L);
        userField1.setOperatorRealName("realName");
        final List<UserField> userFields = Arrays.asList(userField1);
        when(mockUserFieldRepository.findByUserIdAndFieldCode(0L, "fieldCode")).thenReturn(userFields);

        // Run the test
        userServiceUnderTest.updateUserProfileField(user, operatorUser, fieldCodeList);
    }

    @Test
    public void testUpdateUserProfileField_UserFieldRepositoryFindByUserIdAndFieldCodeReturnsNoItems() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);

        final UserModel operatorUser = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        final UserProfileFieldRequest userProfileFieldRequest = new UserProfileFieldRequest();
        userProfileFieldRequest.setFieldCode("fieldCode");
        userProfileFieldRequest.setFieldValue("fieldValue");
        final List<UserProfileFieldRequest> fieldCodeList = Arrays.asList(userProfileFieldRequest);
        when(mockUserFieldRepository.findByUserIdAndFieldCode(0L, "fieldCode")).thenReturn(Collections.emptyList());

        // Run the test
        userServiceUnderTest.updateUserProfileField(user, operatorUser, fieldCodeList);
    }

    @Test
    public void testPermissionClosingDate() {
        // Setup
        final ModifyUserRequestBase modifyUserRequestUser = new ModifyUserRequestBase();
        modifyUserRequestUser.setUserName("userName");
        modifyUserRequestUser.setEmployeeNumber("employeeNumber");
        modifyUserRequestUser.setDeptCode("deptCode");
        modifyUserRequestUser.setModule("module");
        final UserProfileFieldRequest userProfileFieldRequest = new UserProfileFieldRequest();
        userProfileFieldRequest.setFieldCode("fieldCode");
        userProfileFieldRequest.setFieldValue("fieldValue");
        modifyUserRequestUser.setFieldCodeList(Arrays.asList(userProfileFieldRequest));

        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);

        // Run the test
        userServiceUnderTest.permissionClosingDate(modifyUserRequestUser, user);

        // Verify the results
    }

    @Test
    public void testQueryMetricRecords() {
        // Setup

        // Configure MetricQueryFeignClient.queryMetricRecords(...).
//        final MetricRecordQueryResp metricRecordQueryResp = new MetricRecordQueryResp(0L, new HashMap<>());
//        when(mockMetricQueryFeignClient.queryMetricRecords(new MetricRecordQueryReq(
//                Arrays.asList(new MetricRecordQueryReq.Condition("metricName", new HashMap<>())))))
//                .thenReturn(metricRecordQueryResp);

        // Run the test
        userServiceUnderTest.queryMetricRecords("metricName", "labelName", 0L);
    }

    @Test
    public void testFindById() {
        // Setup
        final User expectedResult = new User();
        expectedResult.setId(0L);
        expectedResult.setOperatorId(0L);
        expectedResult.setOperatorRealName("realName");
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setRealName("fullName");
        expectedResult.setEmployeeNumber("empNo");
        expectedResult.setPassword("password");
        expectedResult.setUserStatus(ProfessionalStatus.ONTHEJOB);
        expectedResult.setCaseSwitch(SwitchState.OPEN);
        expectedResult.setJobMarket("city");
        expectedResult.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        expectedResult.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        expectedResult.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        expectedResult.setField(new HashSet<>(Arrays.asList(userField)));
        expectedResult.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setIsAdmin(0);
        expectedResult.setProportion(new BigDecimal("0.00"));
        expectedResult.setIsDel(0);
        expectedResult.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUserUid("userUid");
        expectedResult.setDept("dept");
        expectedResult.setCallAssistType(CallAssistType.SYNC_ASSIST);

        // Configure UserRepository.findById(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setOperatorId(0L);
        user1.setOperatorRealName("realName");
        user1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setRealName("fullName");
        user1.setEmployeeNumber("empNo");
        user1.setPassword("password");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        user1.setJobMarket("city");
        user1.setUserEmail("email");
        final Department department1 = new Department();
        department1.setId(0L);
        department1.setDeptName("deptName");
        department1.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department1.setDeptCode("deptCode");
        user1.setDepartment(department1);
        final Role role1 = new Role();
        role1.setId(0L);
        role1.setRoleName("roleName");
        user1.setRoles(new HashSet<>(Arrays.asList(role1)));
        final UserField userField1 = new UserField();
        userField1.setUserId(0L);
        userField1.setFieldCode("fieldCode");
        userField1.setFieldValue("fieldValue");
        userField1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField1.setOperatorId(0L);
        userField1.setOperatorRealName("realName");
        user1.setField(new HashSet<>(Arrays.asList(userField1)));
        user1.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setIsAdmin(0);
        user1.setProportion(new BigDecimal("0.00"));
        user1.setIsDel(0);
        user1.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setUserUid("userUid");
        user1.setDept("dept");
        user1.setCallAssistType(CallAssistType.SYNC_ASSIST);
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findById(0L)).thenReturn(user);

        // Run the test
        final User result = userServiceUnderTest.findById(0L);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testFindById_UserRepositoryReturnsAbsent() {
        // Setup
        when(mockUserRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final User result = userServiceUnderTest.findById(0L);

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testFindUsersByDeptCode() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);
        final List<User> expectedResult = Arrays.asList(user);

        // Configure DepartmentRepository.getCodeByDepartment(...).
        final Department department1 = new Department();
        department1.setId(0L);
        department1.setDeptName("deptName");
        department1.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department1.setDeptCode("deptCode");
        department1.setDeptStatus(CommonState.ENABLED);
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(department1);

        // Configure DepartmentService.getParentIdBySubDepartments(...).
        final Department department2 = new Department();
        department2.setId(0L);
        department2.setDeptName("deptName");
        department2.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department2.setDeptCode("deptCode");
        department2.setDeptStatus(CommonState.ENABLED);
        final List<Department> departments = Arrays.asList(department2);
        when(mockDepartmentService.getParentIdBySubDepartments(0L)).thenReturn(departments);

        // Configure UserRepository.findUsersByDeptCode(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setOperatorId(0L);
        user1.setOperatorRealName("realName");
        user1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setRealName("fullName");
        user1.setEmployeeNumber("empNo");
        user1.setPassword("password");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        user1.setJobMarket("city");
        user1.setUserEmail("email");
        final Department department3 = new Department();
        department3.setId(0L);
        department3.setDeptName("deptName");
        department3.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department3.setDeptCode("deptCode");
        user1.setDepartment(department3);
        final Role role1 = new Role();
        role1.setId(0L);
        role1.setRoleName("roleName");
        user1.setRoles(new HashSet<>(Arrays.asList(role1)));
        final UserField userField1 = new UserField();
        userField1.setUserId(0L);
        userField1.setFieldCode("fieldCode");
        userField1.setFieldValue("fieldValue");
        userField1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField1.setOperatorId(0L);
        userField1.setOperatorRealName("realName");
        user1.setField(new HashSet<>(Arrays.asList(userField1)));
        user1.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setIsAdmin(0);
        user1.setProportion(new BigDecimal("0.00"));
        user1.setIsDel(0);
        user1.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setUserUid("userUid");
        user1.setDept("dept");
        user1.setCallAssistType(CallAssistType.SYNC_ASSIST);
        final List<User> users = Arrays.asList(user1);
        when(mockUserRepository.findUsersByDeptCode(Arrays.asList(0L), 1)).thenReturn(users);

        // Run the test
        final List<User> result = userServiceUnderTest.findUsersByDeptCode("deptCode");

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testFindUsersByDeptCode_DepartmentRepositoryReturnsNull() {
        // Setup
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(null);

        // Run the test
        final List<User> result = userServiceUnderTest.findUsersByDeptCode("deptCode");

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testFindUsersByDeptCode_DepartmentServiceReturnsNoItems() {
        // Setup
        // Configure DepartmentRepository.getCodeByDepartment(...).
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        department.setDeptStatus(CommonState.ENABLED);
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(department);

        when(mockDepartmentService.getParentIdBySubDepartments(0L)).thenReturn(Collections.emptyList());

        // Run the test
        final List<User> result = userServiceUnderTest.findUsersByDeptCode("deptCode");

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testFindUsersByDeptCode_UserRepositoryReturnsNoItems() {
        // Setup
        // Configure DepartmentRepository.getCodeByDepartment(...).
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        department.setDeptStatus(CommonState.ENABLED);
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(department);

        // Configure DepartmentService.getParentIdBySubDepartments(...).
        final Department department1 = new Department();
        department1.setId(0L);
        department1.setDeptName("deptName");
        department1.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department1.setDeptCode("deptCode");
        department1.setDeptStatus(CommonState.ENABLED);
        final List<Department> departments = Arrays.asList(department1);
        when(mockDepartmentService.getParentIdBySubDepartments(0L)).thenReturn(departments);

        when(mockUserRepository.findUsersByDeptCode(Arrays.asList(0L), 1)).thenReturn(Collections.emptyList());

        // Run the test
        final List<User> result = userServiceUnderTest.findUsersByDeptCode("deptCode");

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testFindUsersByDeptCodeV2() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);
        final List<User> expectedResult = Arrays.asList(user);

        // Configure DepartmentRepository.getCodeByDepartment(...).
        final Department department1 = new Department();
        department1.setId(0L);
        department1.setDeptName("deptName");
        department1.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department1.setDeptCode("deptCode");
        department1.setDeptStatus(CommonState.ENABLED);
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(department1);

        // Configure DepartmentService.getParentIdBySubDepartmentsV2(...).
        final Department department2 = new Department();
        department2.setId(0L);
        department2.setDeptName("deptName");
        department2.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department2.setDeptCode("deptCode");
        department2.setDeptStatus(CommonState.ENABLED);
        final List<Department> departments = Arrays.asList(department2);
        when(mockDepartmentService.getParentIdBySubDepartmentsV2(0L)).thenReturn(departments);

        // Configure UserRepository.findUsersByDeptCode(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setOperatorId(0L);
        user1.setOperatorRealName("realName");
        user1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setRealName("fullName");
        user1.setEmployeeNumber("empNo");
        user1.setPassword("password");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        user1.setJobMarket("city");
        user1.setUserEmail("email");
        final Department department3 = new Department();
        department3.setId(0L);
        department3.setDeptName("deptName");
        department3.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department3.setDeptCode("deptCode");
        user1.setDepartment(department3);
        final Role role1 = new Role();
        role1.setId(0L);
        role1.setRoleName("roleName");
        user1.setRoles(new HashSet<>(Arrays.asList(role1)));
        final UserField userField1 = new UserField();
        userField1.setUserId(0L);
        userField1.setFieldCode("fieldCode");
        userField1.setFieldValue("fieldValue");
        userField1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField1.setOperatorId(0L);
        userField1.setOperatorRealName("realName");
        user1.setField(new HashSet<>(Arrays.asList(userField1)));
        user1.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setIsAdmin(0);
        user1.setProportion(new BigDecimal("0.00"));
        user1.setIsDel(0);
        user1.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setUserUid("userUid");
        user1.setDept("dept");
        user1.setCallAssistType(CallAssistType.SYNC_ASSIST);
        final List<User> users = Arrays.asList(user1);
        when(mockUserRepository.findUsersByDeptCode(Arrays.asList(0L), 1)).thenReturn(users);

        // Run the test
        final List<User> result = userServiceUnderTest.findUsersByDeptCodeV2("deptCode");

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testFindUsersByDeptCodeV2_DepartmentRepositoryReturnsNull() {
        // Setup
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(null);

        // Run the test
        final List<User> result = userServiceUnderTest.findUsersByDeptCodeV2("deptCode");

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testFindUsersByDeptCodeV2_DepartmentServiceReturnsNoItems() {
        // Setup
        // Configure DepartmentRepository.getCodeByDepartment(...).
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        department.setDeptStatus(CommonState.ENABLED);
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(department);

        when(mockDepartmentService.getParentIdBySubDepartmentsV2(0L)).thenReturn(Collections.emptyList());

        // Run the test
        final List<User> result = userServiceUnderTest.findUsersByDeptCodeV2("deptCode");

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testFindUsersByDeptCodeV2_UserRepositoryReturnsNoItems() {
        // Setup
        // Configure DepartmentRepository.getCodeByDepartment(...).
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        department.setDeptStatus(CommonState.ENABLED);
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(department);

        // Configure DepartmentService.getParentIdBySubDepartmentsV2(...).
        final Department department1 = new Department();
        department1.setId(0L);
        department1.setDeptName("deptName");
        department1.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department1.setDeptCode("deptCode");
        department1.setDeptStatus(CommonState.ENABLED);
        final List<Department> departments = Arrays.asList(department1);
        when(mockDepartmentService.getParentIdBySubDepartmentsV2(0L)).thenReturn(departments);

        when(mockUserRepository.findUsersByDeptCode(Arrays.asList(0L), 1)).thenReturn(Collections.emptyList());

        // Run the test
        final List<User> result = userServiceUnderTest.findUsersByDeptCodeV2("deptCode");

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testSetCallAssistInfo() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockConfigs.getInitVisible()).thenReturn("result");
        when(mockConfigs.getStopVisible()).thenReturn("result");
        when(mockConfigs.getCacheLogin()).thenReturn("result");
        when(mockCallAssistFeignClient.queryTokenByStaffId("userName")).thenReturn(new ResultDto(0, "message", "data"));

        // Run the test
        userServiceUnderTest.setCallAssistInfo(userModel);

        // Verify the results
    }

    @Test
    public void testSetCallAssistInfo_CallAssistFeignClientReturnsFailure() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockConfigs.getInitVisible()).thenReturn("result");
        when(mockConfigs.getStopVisible()).thenReturn("result");
        when(mockConfigs.getCacheLogin()).thenReturn("result");
        when(mockCallAssistFeignClient.queryTokenByStaffId("userName")).thenReturn(ResultDto.fail());

        // Run the test
        userServiceUnderTest.setCallAssistInfo(userModel);

        // Verify the results
    }

    @Test(expected = CjjClientException.class)
    public void testCreateAssistSession_UserRepositoryReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        final AssistCreateSessionRequest assistCreateSessionRequest = new AssistCreateSessionRequest();
        assistCreateSessionRequest.setCallId("callId");
        assistCreateSessionRequest.setCallUuid("callUuid");
        assistCreateSessionRequest.setConnId("connId");

        when(mockUserRepository.findOneByUserName("userName")).thenReturn(null);

        // Run the test
        userServiceUnderTest.createAssistSession(userModel, assistCreateSessionRequest);
    }

    @Test(expected = CjjClientException.class)
    public void testCreateAssistSession_PlcCallRecordReposittoryFindByConnIdReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        final AssistCreateSessionRequest assistCreateSessionRequest = new AssistCreateSessionRequest();
        assistCreateSessionRequest.setCallId("callId");
        assistCreateSessionRequest.setCallUuid("callUuid");
        assistCreateSessionRequest.setConnId("connId");

        // Configure UserRepository.findOneByUserName(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);
        when(mockUserRepository.findOneByUserName("userName")).thenReturn(user);

//        when(mockPlcCallRecordReposittory.findByConnId("connId")).thenReturn(null);

        // Run the test
        userServiceUnderTest.createAssistSession(userModel, assistCreateSessionRequest);
    }

    @Test(expected = CjjClientException.class)
    public void testCreateAssistSession_PlcCallRecordReposittoryFindByCallIdReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        final AssistCreateSessionRequest assistCreateSessionRequest = new AssistCreateSessionRequest();
        assistCreateSessionRequest.setCallId("callId");
        assistCreateSessionRequest.setCallUuid("callUuid");
        assistCreateSessionRequest.setConnId("connId");

        // Configure UserRepository.findOneByUserName(...).
        final User user = new User();
        user.setId(0L);
        user.setOperatorId(0L);
        user.setOperatorRealName("realName");
        user.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setRealName("fullName");
        user.setEmployeeNumber("empNo");
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        user.setJobMarket("city");
        user.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user.setField(new HashSet<>(Arrays.asList(userField)));
        user.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setIsAdmin(0);
        user.setProportion(new BigDecimal("0.00"));
        user.setIsDel(0);
        user.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user.setUserUid("userUid");
        user.setDept("dept");
        user.setCallAssistType(CallAssistType.SYNC_ASSIST);
        when(mockUserRepository.findOneByUserName("userName")).thenReturn(user);

        // Configure PlcCallRecordReposittory.findByConnId(...).
//        final PlcCallRecord plcCallRecord = new PlcCallRecord();
//        plcCallRecord.setId(0L);
//        plcCallRecord.setCallId("callId");
//        plcCallRecord.setCallUuid("callUuid");
//        plcCallRecord.setCaseNumber("");
//        plcCallRecord.setCallType("");
//        when(mockPlcCallRecordReposittory.findByConnId("connId")).thenReturn(plcCallRecord);

        when(mockPlcCallRecordReposittory.findByCallId("callId")).thenReturn(null);

        // Run the test
        userServiceUnderTest.createAssistSession(userModel, assistCreateSessionRequest);
    }

    @Test
    public void testGetTimeLength() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockConfigs.getSessionTimeLengthRoleList()).thenReturn(Arrays.asList(0L));
        when(mockConfigs.getRoleSessionTimeLength()).thenReturn(0);

        // Run the test
        final int result = userServiceUnderTest.getTimeLength(userModel);

        // Verify the results
        assertEquals(0, result);
    }

    @Test
    public void testGetTimeLength_ConfigsGetSessionTimeLengthRoleListReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockConfigs.getSessionTimeLengthRoleList()).thenReturn(Collections.emptyList());

        // Run the test
        final int result = userServiceUnderTest.getTimeLength(userModel);

        // Verify the results
        assertEquals(0, result);
    }

    @Test(expected = CjjClientException.class)
    public void testBatchAllotRoleWhenDel_UserRepositoryReturnsNoItems() {
        // Setup
        final BatchEditUserRequest request = new BatchEditUserRequest();
        request.setUserIds(Arrays.asList(0L));
        request.setRoleIds(Arrays.asList(0L));
        request.setUserId(0L);
        request.setCaseSwitch(SwitchState.OPEN);
        request.setUserLevel(UserLevel.A);

        // Configure UserRoleRepository.queryByUserId(...).
        final UserRole userRole = new UserRole();
        userRole.setUserId(0L);
        userRole.setRoleId(0L);
        final List<UserRole> userRoles = Arrays.asList(userRole);
        when(mockUserRoleRepository.queryByUserId(Arrays.asList(0L))).thenReturn(userRoles);

        when(mockUserRepository.queryUserNameByUserId(Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Run the test
        userServiceUnderTest.batchAllotRoleWhenDel(request);
    }

    @Test
    public void testUpdateUserRoleAuthCache() {
        // Setup
        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockThreadPoolTaskExecutor).execute(any(Runnable.class));

        // Run the test
        userServiceUnderTest.updateUserRoleAuthCache(Arrays.asList(0L));

        // Verify the results
        verify(mockThreadPoolTaskExecutor).execute(any(Runnable.class));
        verify(mockRoleService).updateUserRoleAuthCacheByUserId(Arrays.asList(0L));
    }

    @Test(expected = TaskRejectedException.class)
    public void testUpdateUserRoleAuthCache_ThreadPoolTaskExecutorThrowsTaskRejectedException() {
        // Setup
        doThrow(TaskRejectedException.class).when(mockThreadPoolTaskExecutor).execute(any(Runnable.class));

        // Run the test
        userServiceUnderTest.updateUserRoleAuthCache(Arrays.asList(0L));
    }

    @Test(expected = CjjClientException.class)
    public void testGetAllUsers_DepartmentRepositoryReturnsNull() {
        // Setup
        final CreateUserRequestBase createUserRequest = new CreateUserRequestBase();
        createUserRequest.setUserName("userName");
        createUserRequest.setEmployeeNumber("employeeNumber");
        createUserRequest.setDeptCode("deptCode");
        createUserRequest.setModule("module");
        final UserProfileFieldRequest userProfileFieldRequest = new UserProfileFieldRequest();
        userProfileFieldRequest.setFieldCode("fieldCode");
        userProfileFieldRequest.setFieldValue("fieldValue");
        createUserRequest.setFieldCodeList(Arrays.asList(userProfileFieldRequest));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(null);

        // Run the test
        userServiceUnderTest.getAllUsers(createUserRequest, userModel, PageRequest.of(0, 1));
    }

    @Test(expected = CjjClientException.class)
    public void testGetAllUsers_DepartmentServiceReturnsNoItems() {
        // Setup
        final CreateUserRequestBase createUserRequest = new CreateUserRequestBase();
        createUserRequest.setUserName("userName");
        createUserRequest.setEmployeeNumber("employeeNumber");
        createUserRequest.setDeptCode("deptCode");
        createUserRequest.setModule("module");
        final UserProfileFieldRequest userProfileFieldRequest = new UserProfileFieldRequest();
        userProfileFieldRequest.setFieldCode("fieldCode");
        userProfileFieldRequest.setFieldValue("fieldValue");
        createUserRequest.setFieldCodeList(Arrays.asList(userProfileFieldRequest));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();

        // Configure DepartmentRepository.getCodeByDepartment(...).
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        department.setDeptStatus(CommonState.ENABLED);
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(department);

        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L)).thenReturn(Collections.emptyList());

        // Run the test
        userServiceUnderTest.getAllUsers(createUserRequest, userModel, PageRequest.of(0, 1));
    }

    @Test
    public void testGetAllUsers_UserFieldRepositoryReturnsNoItems() {
        // Setup
        final CreateUserRequestBase createUserRequest = new CreateUserRequestBase();
        createUserRequest.setUserName("userName");
        createUserRequest.setEmployeeNumber("employeeNumber");
        createUserRequest.setDeptCode("deptCode");
        createUserRequest.setModule("module");
        final UserProfileFieldRequest userProfileFieldRequest = new UserProfileFieldRequest();
        userProfileFieldRequest.setFieldCode("fieldCode");
        userProfileFieldRequest.setFieldValue("fieldValue");
        createUserRequest.setFieldCodeList(Arrays.asList(userProfileFieldRequest));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();

        // Configure DepartmentRepository.getCodeByDepartment(...).
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        department.setDeptStatus(CommonState.ENABLED);
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(department);

        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuthFromDb(UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build())).thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockUserFieldRepository.queryUserIdByFieldCodeAndFieldValue("module", "module"))
                .thenReturn(Collections.emptyList());
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuthFromDb(UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build())).thenReturn(Arrays.asList(0L));

        // Run the test
        final Page<UserResponse> result = userServiceUnderTest.getAllUsers(createUserRequest, userModel,
                PageRequest.of(0, 1));

        // Verify the results
    }

    @Test
    public void testGetAllUsers() {
        // Setup
        final CreateUserRequestBase createUserRequest = new CreateUserRequestBase();
        createUserRequest.setUserName("userName");
        createUserRequest.setEmployeeNumber("employeeNumber");
        createUserRequest.setDeptCode("deptCode");
        createUserRequest.setModules(Arrays.asList("module"));
        final UserProfileFieldRequest userProfileFieldRequest = new UserProfileFieldRequest();
        userProfileFieldRequest.setFieldCode("fieldCode");
        userProfileFieldRequest.setFieldValue("fieldValue");
        createUserRequest.setFieldCodeList(Arrays.asList(userProfileFieldRequest));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();

        // Configure DepartmentRepository.getCodeByDepartment(...).
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        department.setDeptStatus(CommonState.ENABLED);
        when(mockDepartmentRepository.getCodeByDepartment("deptCode")).thenReturn(department);

        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuthFromDb(UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build())).thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockUserFieldRepository.queryUserIdByFieldCodeAndFieldValue("module", Arrays.asList("module")))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuthFromDb(UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build())).thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QUser.user.userName.like("%userName%"));
        booleanBuilder.and(QUser.user.employeeNumber.like("%employeeNumber%"));
        booleanBuilder.and(QUser.user.department.id.in(Arrays.asList(0L)));
        booleanBuilder.and(QUser.user.id.in(Arrays.asList(0L)));
        booleanBuilder.and(QUser.user.isDel.eq(CommonFlag.YES.getCode()));
        Pageable pageable = PageRequest.of(0, 1);
        when(mockUserRepository.findAll(booleanBuilder, pageable)).thenReturn(Page.empty());

//        when(mockUserRepository.findAll(spec, pageable)).thenReturn(mock(Page.class));

        // Run the test
        final Page<UserResponse> result = userServiceUnderTest.getAllUsers(createUserRequest, userModel,
                pageable);

        // Verify the results
    }

    @Test
    public void testCheckDataAuthBeforeUpload() {
        // Setup
        final UserExcelModel userExcelModel = new UserExcelModel();
        userExcelModel.setRowNum(0);
        userExcelModel.setErrorMsg("errorMsg");
        userExcelModel.setId(0L);
        userExcelModel.setDeptId(0L);
        userExcelModel.setUserName("userName");
        userExcelModel.setEmployeeNumber("employeeNumber");
        userExcelModel.setCaseSwitch(SwitchState.OPEN);
        userExcelModel.setEntryTime("entryTime");
        userExcelModel.setIsAdmin("isAdmin");
        userExcelModel.setProportion("proportion");
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        userExcelModel.setRoles(new HashSet<>(Arrays.asList(role)));
        final List<UserExcelModel> userExcelModelList = Arrays.asList(userExcelModel);
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuthFromDb(UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build())).thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuthFromDb(UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build(), new HashSet<>(Arrays.asList(0L)))).thenReturn(Arrays.asList(0L));

        // Run the test
        userServiceUnderTest.checkDataAuthBeforeUpload(userExcelModelList, "type", userModel);

        // Verify the results
    }

    @Test
    public void testCheckDataAuthBeforeUpload_UserRoleDataAuthServiceGetLimitDeptIdByDataAuthFromDbReturnsNoItems() {
        // Setup
        final UserExcelModel userExcelModel = new UserExcelModel();
        userExcelModel.setRowNum(0);
        userExcelModel.setErrorMsg("errorMsg");
        userExcelModel.setId(0L);
        userExcelModel.setDeptId(0L);
        userExcelModel.setUserName("userName");
        userExcelModel.setEmployeeNumber("employeeNumber");
        userExcelModel.setCaseSwitch(SwitchState.OPEN);
        userExcelModel.setEntryTime("entryTime");
        userExcelModel.setIsAdmin("isAdmin");
        userExcelModel.setProportion("proportion");
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        userExcelModel.setRoles(new HashSet<>(Arrays.asList(role)));
        final List<UserExcelModel> userExcelModelList = Arrays.asList(userExcelModel);
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuthFromDb(UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build())).thenReturn(Collections.emptySet());
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuthFromDb(UserModel.builder()
//                .userName("userName")
//                .realName("realName")
//                .userId(0L)
//                .companyCode("companyCode")
//                .roleIds(new HashSet<>(Arrays.asList(0L)))
//                .deptId(0L)
//                .deptName("deptName")
//                .deptCode("deptCode")
//                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
//                .handCode("empNo")
//                .isAdmin(0)
//                .uid("uid")
//                .deptInAllUserId(Arrays.asList(0L))
//                .callAssistInfo(CallAssistInfo.builder()
//                        .assistToken("assistToken")
//                        .initVisible(false)
//                        .stopVisible(false)
//                        .cacheLogin(false)
//                        .onlyUseKnowledgebase(false)
//                        .message("message")
//                        .build())
//                .callAssistType(CallAssistType.SYNC_ASSIST)
//                .build(), new HashSet<>(Arrays.asList(0L)))).thenReturn(Arrays.asList(0L));

        // Run the test
        userServiceUnderTest.checkDataAuthBeforeUpload(userExcelModelList, "type", userModel);

        // Verify the results
    }

    @Test
    public void testCheckDataAuthBeforeUpload_UserRoleDataAuthServiceGetLimitUserIdByDataAuthFromDbReturnsNoItems() {
        // Setup
        final UserExcelModel userExcelModel = new UserExcelModel();
        userExcelModel.setRowNum(0);
        userExcelModel.setErrorMsg("errorMsg");
        userExcelModel.setId(0L);
        userExcelModel.setDeptId(0L);
        userExcelModel.setUserName("userName");
        userExcelModel.setEmployeeNumber("employeeNumber");
        userExcelModel.setCaseSwitch(SwitchState.OPEN);
        userExcelModel.setEntryTime("entryTime");
        userExcelModel.setIsAdmin("isAdmin");
        userExcelModel.setProportion("proportion");
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        userExcelModel.setRoles(new HashSet<>(Arrays.asList(role)));
        final List<UserExcelModel> userExcelModelList = Arrays.asList(userExcelModel);
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuthFromDb(UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build())).thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuthFromDb(UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build(), new HashSet<>(Arrays.asList(0L)))).thenReturn(Collections.emptyList());

        // Run the test
        userServiceUnderTest.checkDataAuthBeforeUpload(userExcelModelList, "type", userModel);

        // Verify the results
    }

    @Test(expected = CjjClientException.class)
    public void testGetUserExcelModelExcelImportResult_UserRoleDataAuthServiceReturnsTrue() throws Exception {
        // Setup
        final MultipartFile multipartFile = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
//        when(mockUserRoleDataAuthService.isDataAuthSelf(UserModel.builder()
//                .userName("userName")
//                .realName("realName")
//                .userId(0L)
//                .companyCode("companyCode")
//                .roleIds(new HashSet<>(Arrays.asList(0L)))
//                .deptId(0L)
//                .deptName("deptName")
//                .deptCode("deptCode")
//                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
//                .handCode("empNo")
//                .isAdmin(0)
//                .uid("uid")
//                .deptInAllUserId(Arrays.asList(0L))
//                .callAssistInfo(CallAssistInfo.builder()
//                        .assistToken("assistToken")
//                        .initVisible(false)
//                        .stopVisible(false)
//                        .cacheLogin(false)
//                        .onlyUseKnowledgebase(false)
//                        .message("message")
//                        .build())
//                .callAssistType(CallAssistType.SYNC_ASSIST)
//                .build())).thenReturn(true);

        // Run the test
        userServiceUnderTest.getUserExcelModelExcelImportResult(multipartFile, "type", userModel);
    }

    @Test
    public void testGetCurrentLoginUserInfo() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        final UserSimpleResponse expectedResult = new UserSimpleResponse();
        expectedResult.setUserId(0L);
        expectedResult.setUserName("userName");
        expectedResult.setRealName("realName");
        expectedResult.setJobMarket("city");
        final RoleDTO roleDTO = new RoleDTO();
        roleDTO.setRoleId(0L);
        roleDTO.setRoleName("roleName");
        expectedResult.setRoles(Arrays.asList(roleDTO));
        expectedResult.setDeptId(0L);
        expectedResult.setDeptName("deptName");
        expectedResult.setEmployeeNumber("empNo");

        // Configure UserRepository.findById(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setOperatorId(0L);
        user1.setOperatorRealName("realName");
        user1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setRealName("fullName");
        user1.setEmployeeNumber("empNo");
        user1.setPassword("password");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user1.setCaseSwitch(SwitchState.OPEN);
        user1.setJobMarket("city");
        user1.setUserEmail("email");
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department.setDeptCode("deptCode");
        user1.setDepartment(department);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleName("roleName");
        user1.setRoles(new HashSet<>(Arrays.asList(role)));
        final UserField userField = new UserField();
        userField.setUserId(0L);
        userField.setFieldCode("fieldCode");
        userField.setFieldValue("fieldValue");
        userField.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userField.setOperatorId(0L);
        userField.setOperatorRealName("realName");
        user1.setField(new HashSet<>(Arrays.asList(userField)));
        user1.setEntryTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setIsAdmin(0);
        user1.setProportion(new BigDecimal("0.00"));
        user1.setIsDel(0);
        user1.setDeptChangeDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        user1.setUserUid("userUid");
        user1.setDept("dept");
        user1.setCallAssistType(CallAssistType.SYNC_ASSIST);
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findById(0L)).thenReturn(user);

        // Run the test
        final UserSimpleResponse result = userServiceUnderTest.getCurrentLoginUserInfo(userModel);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetCurrentLoginUserInfo_UserRepositoryReturnsAbsent() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .realName("realName")
                .userId(0L)
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .deptName("deptName")
                .deptCode("deptCode")
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .handCode("empNo")
                .isAdmin(0)
                .uid("uid")
                .deptInAllUserId(Arrays.asList(0L))
                .callAssistInfo(CallAssistInfo.builder()
                        .assistToken("assistToken")
                        .initVisible(false)
                        .stopVisible(false)
                        .cacheLogin(false)
                        .onlyUseKnowledgebase(false)
                        .message("message")
                        .build())
                .callAssistType(CallAssistType.SYNC_ASSIST)
                .build();
        when(mockUserRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final UserSimpleResponse result = userServiceUnderTest.getCurrentLoginUserInfo(userModel);

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testSaveSystemLoginLog() {
        userServiceUnderTest.saveSystemLoginLog("", "", "", "", "帐号或密码错误");
        userServiceUnderTest.saveSystemLoginLog("", "", "", "", "", "");
    }

    @Test
    public void testSaveToken() {
        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);
        when(mockJacksonObjectRedisTemplate.opsForSet()).thenReturn(mockSetValueOps);

        UserModel userModel = new UserModel();
        userModel.setRoleIds(new HashSet<>());
        userServiceUnderTest.saveToken("token", userModel, "ipAddr");
    }

}

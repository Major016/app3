package cn.fintecher.fplms.service.service.user;

import cn.caijiajia.aresplus.dto.req.exam.ExamCheckAndGetReq;
import cn.caijiajia.aresplus.dto.req.face.FaceRecognizeResultReq;
import cn.caijiajia.aresplus.dto.req.login.PasswdAttemptValidReq;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.caijiajia.aresplus.dto.resp.exam.ExamCheckAndGetResp;
import cn.caijiajia.aresplus.dto.resp.face.FaceRecognizeResultResp;
import cn.caijiajia.aresplus.dto.resp.login.SysLoginValidResp;
import cn.caijiajia.aresplus.dto.resp.valid.ValidCodeGenerateResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.AresUserFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.callinfrastructure.common.dto.ResultDto;
import cn.caijiajia.callinfrastructure.common.enums.ResponseCodeEnum;
import cn.caijiajia.callinfrastructure.feignclient.DuyanFeignClient;
import cn.caijiajia.collectionbase.enums.CommonTaskResult;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.agentInfo.AgentInfo;
import cn.fintecher.fplms.common.model.agentInfo.DuYanInfo;
import cn.fintecher.fplms.common.utils.SystemParamKey;
import cn.fintecher.fplms.entity.domain.PlcUserAgentInfo;
import cn.fintecher.fplms.entity.domain.PlcUserAgentRecord;
import cn.fintecher.fplms.entity.domain.QPlcUserAgentInfo;
import cn.fintecher.fplms.entity.domain.QPlcUserAgentRecord;
import cn.fintecher.fplms.entity.managentment.QUser;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.LoginRequest;
import cn.fintecher.fplms.service.model.request.SysFaceLoginReq;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import cn.fintecher.fplms.entity.managentment.MobileAccount;

@RunWith(MockitoJUnitRunner.class)
public class LoginServiceTest {
    @Mock
    private AresPlusFeignClient mockAresPlusFeignClient;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private UserPasswordLogRepository mockUserPasswordLogRepository;
    @Mock
    private UserService mockUserService;
    @Mock
    private SystemParamService mockSystemParamService;
    @Mock
    private RedisTemplate<String, Object> mockJacksonObjectRedisTemplate;
    @Mock
    private PlcUserAgentRecordRepository mockPlcUserAgentRecordRepository;
    @Mock
    private Configs mockConfigs;
    @Mock
    private DepartmentService mockDepartmentService;
    @Mock
    private TenantService mockTenantService;
    @Mock
    private UserRoleDataAuthService mockUserRoleDataAuthService;
    @Mock
    private MobileAccountRepository mockMobileAccountRepository;
    @Mock
    private PlcUserAgentInfoRepository mockPlcUserAgentInfoRepository;
    @Mock
    private DepartmentRepository mockDepartmentRepository;
    @Mock
    private DuyanFeignClient mockDuyanFeignClient;
    @Mock
    private ValueOperations<String, Object> mockValueOps;
    @Mock
    private SystemBasisFeignClient mockSystemBasisFeignClient;
    @Mock
    private SystemParamRepository mockSystemParamRepository;
    @Mock
    private AresUserFeignClient mockAresUserFeignClient;

    @InjectMocks
    private LoginService loginServiceUnderTest;

    @Test
    public void testLogin() {
        // Setup
        final LoginRequest req = new LoginRequest();
        req.setUserName("userName");
        req.setPassword("password");
        req.setDeviceType("deviceType");
        req.setCodeId("codeId");
        req.setCode("code");

        // Configure UserRepository.findOne(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setPassword("5f4dcc3b5aa765d61d8327deb882cf99");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleStatus(CommonState.ENABLED);
        user1.setRoles(new HashSet<>(Arrays.asList(role)));
        user1.setUserUid("uid");
        user1.setLoginWay(LoginWay.FACE_OR_PASSWORD.getCode());
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findOne(QUser.user.userName.eq("userName"))).thenReturn(user);

        // Configure UserService.copyUserToModel(...).
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();
        when(mockUserService.copyUserToModel(user1)).thenReturn(userModel);

        when(mockConfigs.getIsOpenPaste()).thenReturn(0);
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, "companyCode"))
                .thenReturn("1");

        // Configure UserPasswordLogRepository.getMaxDateByUserId(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockUserPasswordLogRepository.getMaxDateByUserId(0L)).thenReturn(date);

        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_OVERDUE_MONTH, null))
                .thenReturn("1");

        // Configure PlcUserAgentInfoRepository.findOne(...).
        final PlcUserAgentInfo plcUserAgentInfo1 = new PlcUserAgentInfo();
        plcUserAgentInfo1.setId(0L);
        plcUserAgentInfo1.setUserId(0L);
        plcUserAgentInfo1.setAccountId("accountId");
        plcUserAgentInfo1.setAgentExt("agentExt");
        plcUserAgentInfo1.setCallService(CallServiceType.DUYAN);
        final Optional<PlcUserAgentInfo> plcUserAgentInfo = Optional.of(plcUserAgentInfo1);
        when(mockPlcUserAgentInfoRepository.findOne(QPlcUserAgentInfo.plcUserAgentInfo.userId.eq(user1.getId())
                .and(QPlcUserAgentInfo.plcUserAgentInfo.deleteStatus.eq(CommonFlag.NO.getCode())))).thenReturn(plcUserAgentInfo);

        // Configure PlcUserAgentRecordRepository.findOne(...).
        final PlcUserAgentRecord plcUserAgentRecord1 = new PlcUserAgentRecord();
        plcUserAgentRecord1.setId(0L);
        plcUserAgentRecord1.setUserId(0L);
        plcUserAgentRecord1.setEmployeeNumber("employeeNumber");
        plcUserAgentRecord1.setAgentId("agentId");
        plcUserAgentRecord1.setAgentExt("agentExt");

        when(mockConfigs.getAresDuyanApiKey()).thenReturn("aresDuyanApiKey");
        when(mockConfigs.getAresDuyanConfigs()).thenReturn(new HashMap<>());

        // Configure DuyanFeignClient.queryTokenByAccountId(...).
        final ResultDto resultDto = new ResultDto<>(ResponseCodeEnum.RESPONSE_CODE_SUCCESS.getCode(), "message", "data");
        when(mockDuyanFeignClient.queryTokenByAccountId("accountId", "aresDuyanApiKey")).thenReturn(resultDto);

                final MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("workPhoneNumber");
        mobileAccount.setMobileNumber2("");
        mobileAccount.setCurrentSimSlot(1);
        when(mockMobileAccountRepository.findmobileAccountByStaffUserName("userName")).thenReturn(mobileAccount);

        // Configure DepartmentService.queryAllDepartmentVos(...).
        final List<DepartmentVo> departmentVos = Arrays.asList(DepartmentVo.builder().build());
        when(mockDepartmentService.queryAllDepartmentVos()).thenReturn(departmentVos);

        when(mockDepartmentService.getParentIdAndChildrenMap(Arrays.asList(DepartmentVo.builder().build())))
                .thenReturn(new HashMap<>());
        when(mockDepartmentService.getCurrentAndChildDeptId(new HashMap<>(), 0L))
                .thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockDepartmentService.getOwnerDepartment(Arrays.asList(DepartmentVo.builder().build()),
                "userName")).thenReturn(Arrays.asList(0L));
        when(mockUserRepository.findAllUsers(new HashSet<>(Arrays.asList(0L)))).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getDataAuth(new HashSet<>(Arrays.asList(0L)))).thenReturn("dataAuth");
        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        // Run the test
        loginServiceUnderTest.login(req, "ipAddr");
    }

    @Test
    public void testLoginExam() {
        // Setup
        final LoginRequest req = new LoginRequest();
        req.setUserName("userName");
        req.setPassword("password");
        req.setDeviceType("deviceType");
        req.setCodeId("codeId");
        req.setCode("code");

        // Configure UserRepository.findOne(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setPassword("5f4dcc3b5aa765d61d8327deb882cf99");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleStatus(CommonState.ENABLED);
        user1.setRoles(new HashSet<>(Arrays.asList(role)));
        user1.setUserUid("uid");
        user1.setLoginWay(LoginWay.FACE_OR_PASSWORD.getCode());
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findOne(QUser.user.userName.eq("userName"))).thenReturn(user);

        // Configure UserService.copyUserToModel(...).
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();
        when(mockUserService.copyUserToModel(user1)).thenReturn(userModel);

        when(mockConfigs.getIsOpenPaste()).thenReturn(0);
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, "companyCode"))
                .thenReturn("1");

        // Configure UserPasswordLogRepository.getMaxDateByUserId(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockUserPasswordLogRepository.getMaxDateByUserId(0L)).thenReturn(date);

        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_OVERDUE_MONTH, null))
                .thenReturn("1");

        // Configure PlcUserAgentInfoRepository.findOne(...).
        final PlcUserAgentInfo plcUserAgentInfo1 = new PlcUserAgentInfo();
        plcUserAgentInfo1.setId(0L);
        plcUserAgentInfo1.setUserId(0L);
        plcUserAgentInfo1.setAccountId("accountId");
        plcUserAgentInfo1.setAgentExt("agentExt");
        plcUserAgentInfo1.setCallService(CallServiceType.DUYAN);
        final Optional<PlcUserAgentInfo> plcUserAgentInfo = Optional.of(plcUserAgentInfo1);
        when(mockPlcUserAgentInfoRepository.findOne(QPlcUserAgentInfo.plcUserAgentInfo.userId.eq(user1.getId())
                .and(QPlcUserAgentInfo.plcUserAgentInfo.deleteStatus.eq(CommonFlag.NO.getCode())))).thenReturn(plcUserAgentInfo);

        // Configure PlcUserAgentRecordRepository.findOne(...).
        final PlcUserAgentRecord plcUserAgentRecord1 = new PlcUserAgentRecord();
        plcUserAgentRecord1.setId(0L);
        plcUserAgentRecord1.setUserId(0L);
        plcUserAgentRecord1.setEmployeeNumber("employeeNumber");
        plcUserAgentRecord1.setAgentId("agentId");
        plcUserAgentRecord1.setAgentExt("agentExt");

        when(mockConfigs.getAresDuyanApiKey()).thenReturn("aresDuyanApiKey");
        when(mockConfigs.getAresDuyanConfigs()).thenReturn(new HashMap<>());

        // Configure DuyanFeignClient.queryTokenByAccountId(...).
        final ResultDto resultDto = new ResultDto<>(ResponseCodeEnum.RESPONSE_CODE_SUCCESS.getCode(), "message", "data");
        when(mockDuyanFeignClient.queryTokenByAccountId("accountId", "aresDuyanApiKey")).thenReturn(resultDto);

                final MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("workPhoneNumber");
        mobileAccount.setMobileNumber2("");
        mobileAccount.setCurrentSimSlot(1);
        when(mockMobileAccountRepository.findmobileAccountByStaffUserName("userName")).thenReturn(mobileAccount);

        // Configure DepartmentService.queryAllDepartmentVos(...).
        final List<DepartmentVo> departmentVos = Arrays.asList(DepartmentVo.builder().build());
        when(mockDepartmentService.queryAllDepartmentVos()).thenReturn(departmentVos);

        when(mockDepartmentService.getParentIdAndChildrenMap(Arrays.asList(DepartmentVo.builder().build())))
                .thenReturn(new HashMap<>());
        when(mockDepartmentService.getCurrentAndChildDeptId(new HashMap<>(), 0L))
                .thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockDepartmentService.getOwnerDepartment(Arrays.asList(DepartmentVo.builder().build()),
                "userName")).thenReturn(Arrays.asList(0L));
        when(mockUserRepository.findAllUsers(new HashSet<>(Arrays.asList(0L)))).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getDataAuth(new HashSet<>(Arrays.asList(0L)))).thenReturn("dataAuth");
        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        ExamCheckAndGetResp examCheckAndGetResp = new ExamCheckAndGetResp();
        examCheckAndGetResp.setExamToken("1");
        examCheckAndGetResp.setExamName("1");
        when(mockAresUserFeignClient.checkAndGetExam(any(ExamCheckAndGetReq.class))).thenReturn(CommonResultUtil.success(examCheckAndGetResp));

        when(mockSystemParamRepository.getSystemParamByParamCode(cn.caijiajia.collectionbase.common.SystemParamKey.ACCOUNT_LOCK_FORCE_FACE_LOGIN)).thenReturn("YES");

        // Run the test
        loginServiceUnderTest.login(req, "ipAddr");
    }

    @Test
    public void testLoginFace() {
        // Setup
        final LoginRequest req = new LoginRequest();
        SysFaceLoginReq sysFaceLoginReq = new SysFaceLoginReq();
        sysFaceLoginReq.setOrderNo("132");
        req.setLoginWay(LoginWay.FACE.getCode());
        req.setFaceLogin(sysFaceLoginReq);

        // Configure UserRepository.findOne(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setPassword("5f4dcc3b5aa765d61d8327deb882cf99");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleStatus(CommonState.ENABLED);
        user1.setRoles(new HashSet<>(Arrays.asList(role)));
        user1.setUserUid("uid");
        user1.setLoginWay(LoginWay.FACE.getCode());
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findOne(QUser.user.id.eq(0L))).thenReturn(user);

        // Configure UserService.copyUserToModel(...).
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();
        when(mockUserService.copyUserToModel(user1)).thenReturn(userModel);

        when(mockConfigs.getIsOpenPaste()).thenReturn(0);
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, "companyCode"))
                .thenReturn("1");

        // Configure UserPasswordLogRepository.getMaxDateByUserId(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockUserPasswordLogRepository.getMaxDateByUserId(0L)).thenReturn(date);

        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_OVERDUE_MONTH, null))
                .thenReturn("1");

        // Configure PlcUserAgentInfoRepository.findOne(...).
        final PlcUserAgentInfo plcUserAgentInfo1 = new PlcUserAgentInfo();
        plcUserAgentInfo1.setId(0L);
        plcUserAgentInfo1.setUserId(0L);
        plcUserAgentInfo1.setAccountId("accountId");
        plcUserAgentInfo1.setAgentExt("agentExt");
        plcUserAgentInfo1.setCallService(CallServiceType.DUYAN);
        final Optional<PlcUserAgentInfo> plcUserAgentInfo = Optional.of(plcUserAgentInfo1);
        when(mockPlcUserAgentInfoRepository.findOne(QPlcUserAgentInfo.plcUserAgentInfo.userId.eq(user1.getId())
                .and(QPlcUserAgentInfo.plcUserAgentInfo.deleteStatus.eq(CommonFlag.NO.getCode())))).thenReturn(plcUserAgentInfo);

        // Configure PlcUserAgentRecordRepository.findOne(...).
        final PlcUserAgentRecord plcUserAgentRecord1 = new PlcUserAgentRecord();
        plcUserAgentRecord1.setId(0L);
        plcUserAgentRecord1.setUserId(0L);
        plcUserAgentRecord1.setEmployeeNumber("employeeNumber");
        plcUserAgentRecord1.setAgentId("agentId");
        plcUserAgentRecord1.setAgentExt("agentExt");

        when(mockConfigs.getAresDuyanApiKey()).thenReturn("aresDuyanApiKey");
        when(mockConfigs.getAresDuyanConfigs()).thenReturn(new HashMap<>());

        // Configure DuyanFeignClient.queryTokenByAccountId(...).
        final ResultDto resultDto = new ResultDto<>(ResponseCodeEnum.RESPONSE_CODE_SUCCESS.getCode(), "message", "data");
        when(mockDuyanFeignClient.queryTokenByAccountId("accountId", "aresDuyanApiKey")).thenReturn(resultDto);

                final MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("workPhoneNumber");
        mobileAccount.setMobileNumber2("");
        mobileAccount.setCurrentSimSlot(1);
        when(mockMobileAccountRepository.findmobileAccountByStaffUserName("userName")).thenReturn(mobileAccount);

        // Configure DepartmentService.queryAllDepartmentVos(...).
        final List<DepartmentVo> departmentVos = Arrays.asList(DepartmentVo.builder().build());
        when(mockDepartmentService.queryAllDepartmentVos()).thenReturn(departmentVos);

        when(mockDepartmentService.getParentIdAndChildrenMap(Arrays.asList(DepartmentVo.builder().build())))
                .thenReturn(new HashMap<>());
        when(mockDepartmentService.getCurrentAndChildDeptId(new HashMap<>(), 0L))
                .thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockDepartmentService.getOwnerDepartment(Arrays.asList(DepartmentVo.builder().build()),
                "userName")).thenReturn(Arrays.asList(0L));
        when(mockUserRepository.findAllUsers(new HashSet<>(Arrays.asList(0L)))).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getDataAuth(new HashSet<>(Arrays.asList(0L)))).thenReturn("dataAuth");
        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        FaceRecognizeResultResp faceRecognizeResultResp = new FaceRecognizeResultResp();
        faceRecognizeResultResp.setResult(CommonTaskResult.SUCCESS.getCode());
        faceRecognizeResultResp.setId(0L);
        faceRecognizeResultResp.setUserId(0L);
        faceRecognizeResultResp.setUserName("");
        when(mockSystemBasisFeignClient.getFaceRecognizeResult(any(FaceRecognizeResultReq.class))).thenReturn(faceRecognizeResultResp);

        // Run the test
        loginServiceUnderTest.login(req, "ipAddr");
    }

    @Test
    public void testLogin_YiXun() {
        // Setup
        final LoginRequest req = new LoginRequest();
        req.setUserName("userName");
        req.setPassword("password");
        req.setDeviceType("deviceType");
        req.setCodeId("codeId");
        req.setCode("code");

        // Configure UserRepository.findOne(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setPassword("5f4dcc3b5aa765d61d8327deb882cf99");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleStatus(CommonState.ENABLED);
        user1.setRoles(new HashSet<>(Arrays.asList(role)));
        user1.setUserUid("uid");
        user1.setLoginWay(LoginWay.FACE_OR_PASSWORD.getCode());
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findOne(QUser.user.userName.eq("userName"))).thenReturn(user);

        // Configure UserService.copyUserToModel(...).
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();
        when(mockUserService.copyUserToModel(user1)).thenReturn(userModel);

        when(mockConfigs.getIsOpenPaste()).thenReturn(0);
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, "companyCode"))
                .thenReturn("1");

        // Configure UserPasswordLogRepository.getMaxDateByUserId(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockUserPasswordLogRepository.getMaxDateByUserId(0L)).thenReturn(date);

        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_OVERDUE_MONTH, null))
                .thenReturn("1");

        // Configure PlcUserAgentInfoRepository.findOne(...).
        when(mockPlcUserAgentInfoRepository.findOne(QPlcUserAgentInfo.plcUserAgentInfo.userId.eq(user1.getId())
                .and(QPlcUserAgentInfo.plcUserAgentInfo.deleteStatus.eq(CommonFlag.NO.getCode())))).thenReturn(Optional.empty());

        // Configure PlcUserAgentRecordRepository.findOne(...).
        final PlcUserAgentRecord plcUserAgentRecord1 = new PlcUserAgentRecord();
        plcUserAgentRecord1.setId(0L);
        plcUserAgentRecord1.setUserId(0L);
        plcUserAgentRecord1.setEmployeeNumber("employeeNumber");
        plcUserAgentRecord1.setAgentId("agentId");
        plcUserAgentRecord1.setAgentExt("agentExt");
        final Optional<PlcUserAgentRecord> plcUserAgentRecord = Optional.of(plcUserAgentRecord1);
        when(mockPlcUserAgentRecordRepository.findOne(QPlcUserAgentRecord.plcUserAgentRecord.userId.eq(user1.getId())
                .and(QPlcUserAgentRecord.plcUserAgentRecord.deleteStatus.eq(String.valueOf(CommonFlag.NO.getCode())))))
                .thenReturn(plcUserAgentRecord);

                final MobileAccount mobileAccount = new MobileAccount();
        mobileAccount.setMobileNumber("workPhoneNumber");
        mobileAccount.setMobileNumber2("");
        mobileAccount.setCurrentSimSlot(1);
        when(mockMobileAccountRepository.findmobileAccountByStaffUserName("userName")).thenReturn(mobileAccount);

        // Configure DepartmentService.queryAllDepartmentVos(...).
        final List<DepartmentVo> departmentVos = Arrays.asList(DepartmentVo.builder().build());
        when(mockDepartmentService.queryAllDepartmentVos()).thenReturn(departmentVos);

        when(mockDepartmentService.getParentIdAndChildrenMap(Arrays.asList(DepartmentVo.builder().build())))
                .thenReturn(new HashMap<>());
        when(mockDepartmentService.getCurrentAndChildDeptId(new HashMap<>(), 0L))
                .thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockDepartmentService.getOwnerDepartment(Arrays.asList(DepartmentVo.builder().build()),
                "userName")).thenReturn(Arrays.asList(0L));
        when(mockUserRepository.findAllUsers(new HashSet<>(Arrays.asList(0L)))).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getDataAuth(new HashSet<>(Arrays.asList(0L)))).thenReturn("dataAuth");
        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        // Run the test
        loginServiceUnderTest.login(req, "ipAddr");
    }

    @Test(expected = CjjClientException.class)
    public void testLoginWrongPassword() {
        // Setup
        final LoginRequest req = new LoginRequest();
        req.setUserName("userName");
        req.setPassword("password_error");
        req.setDeviceType("deviceType");
        req.setCodeId("codeId");
        req.setCode("code");

        when(mockAresPlusFeignClient.validPasswdAttemptCount(new PasswdAttemptValidReq("userName")))
                .thenReturn(new SysLoginValidResp(false));
        // Configure UserRepository.findOne(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setPassword("5f4dcc3b5aa765d61d8327deb882cf99");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleStatus(CommonState.ENABLED);
        user1.setRoles(new HashSet<>(Arrays.asList(role)));
        user1.setUserUid("uid");
        user1.setLoginWay(LoginWay.FACE_OR_PASSWORD.getCode());
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findOne(QUser.user.userName.eq("userName"))).thenReturn(user);

        // Run the test
        loginServiceUnderTest.login(req, "ipAddr");
    }

    @Test(expected = CjjClientException.class)
    public void testLoginNoUser() {
        // Setup
        final LoginRequest req = new LoginRequest();
        req.setUserName("userName");
        req.setPassword("password_error");
        req.setDeviceType("deviceType");
        req.setCodeId("codeId");
        req.setCode("code");

        // Configure UserRepository.findOne(...).
        when(mockUserRepository.findOne(QUser.user.userName.eq("userName"))).thenReturn(Optional.empty());

        // Run the test
        loginServiceUnderTest.login(req, "ipAddr");
    }

    @Test
    public void testLogin_PlcUserAgentInfoRepositoryThrowsIncorrectResultSizeDataAccessException() {
        // Setup
        final LoginRequest req = new LoginRequest();
        req.setUserName("userName");
        req.setPassword("password");
        req.setDeviceType("deviceType");
        req.setCodeId("codeId");
        req.setCode("code");

        // Configure UserRepository.findOne(...).
        final User user1 = new User();
        user1.setId(0L);
        user1.setPassword("5f4dcc3b5aa765d61d8327deb882cf99");
        user1.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleStatus(CommonState.ENABLED);
        user1.setRoles(new HashSet<>(Arrays.asList(role)));
        user1.setUserUid("uid");
        user1.setLoginWay(LoginWay.FACE_OR_PASSWORD.getCode());
        final Optional<User> user = Optional.of(user1);
        when(mockUserRepository.findOne(QUser.user.userName.eq(req.getUserName()))).thenReturn(user);

        // Configure UserService.copyUserToModel(...).
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();

        when(mockUserService.copyUserToModel(user1)).thenReturn(userModel);

        when(mockConfigs.getIsOpenPaste()).thenReturn(0);

        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, "companyCode"))
                .thenReturn("66666");

        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_OVERDUE_MONTH, null))
                .thenReturn("1");

        // Configure UserPasswordLogRepository.getMaxDateByUserId(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockUserPasswordLogRepository.getMaxDateByUserId(0L)).thenReturn(date);

        // Run the test
        loginServiceUnderTest.login(req, "ipAddr");
    }

    @Test
    public void testGetPasswordOverdueDay() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleStatus(CommonState.ENABLED);
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        user.setUserUid("uid");

        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_OVERDUE_MONTH, null))
                .thenReturn("1");
        when(mockSystemParamService.getSystemParamByCode(SystemParamKey.DEFAULT_PASSWORD, "companyCode"))
                .thenReturn("66666");

        // Configure UserPasswordLogRepository.getMaxDateByUserId(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockUserPasswordLogRepository.getMaxDateByUserId(0L)).thenReturn(date);

        // Run the test
        final String result = loginServiceUnderTest.getPasswordOverdueDay(user, "companyCode");

        // Verify the results
        assertEquals("0", result);
    }

    @Test
    public void testGetPasswordOverdueDay_UserPasswordLogRepositoryReturnsNull() {
        // Setup
        final User user = new User();
        user.setId(0L);
        user.setPassword("password");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Role role = new Role();
        role.setId(0L);
        role.setRoleStatus(CommonState.ENABLED);
        user.setRoles(new HashSet<>(Arrays.asList(role)));
        user.setUserUid("uid");

        when(mockSystemParamService.getSystemParamByCode("sysParam.defaultPassword", "companyCode"))
                .thenReturn("result");
        when(mockUserPasswordLogRepository.getMaxDateByUserId(0L)).thenReturn(null);

        // Run the test
        final String result = loginServiceUnderTest.getPasswordOverdueDay(user, "companyCode");

        // Verify the results
        assertEquals("0", result);
    }

    @Test
    public void testGetDeptAndUserIntoModel() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();

        // Configure DepartmentService.queryAllDepartmentVos(...).
        final List<DepartmentVo> departmentVos = Arrays.asList(DepartmentVo.builder().build());
        when(mockDepartmentService.queryAllDepartmentVos()).thenReturn(departmentVos);

        when(mockDepartmentService.getParentIdAndChildrenMap(Arrays.asList(DepartmentVo.builder().build())))
                .thenReturn(new HashMap<>());
        when(mockDepartmentService.getCurrentAndChildDeptId(new HashMap<>(), 0L))
                .thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockDepartmentService.getOwnerDepartment(Arrays.asList(DepartmentVo.builder().build()),
                "userName")).thenReturn(Arrays.asList(0L));
        when(mockUserRepository.findAllUsers(new HashSet<>(Arrays.asList(0L)))).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getDataAuth(new HashSet<>(Arrays.asList(0L)))).thenReturn("dataAuth");

        // Run the test
        loginServiceUnderTest.getDeptAndUserIntoModel(userModel);

        // Verify the results
    }

    @Test(expected = CjjClientException.class)
    public void testGetDeptAndUserIntoModel_DepartmentServiceQueryAllDepartmentVosReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();
        when(mockDepartmentService.queryAllDepartmentVos()).thenReturn(Collections.emptyList());

        // Run the test
        loginServiceUnderTest.getDeptAndUserIntoModel(userModel);
    }

    @Test
    public void testGetDeptAndUserIntoModel_DepartmentServiceGetCurrentAndChildDeptIdReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();

        // Configure DepartmentService.queryAllDepartmentVos(...).
        final List<DepartmentVo> departmentVos = Arrays.asList(DepartmentVo.builder().build());
        when(mockDepartmentService.queryAllDepartmentVos()).thenReturn(departmentVos);

        when(mockDepartmentService.getParentIdAndChildrenMap(Arrays.asList(DepartmentVo.builder().build())))
                .thenReturn(new HashMap<>());
        when(mockDepartmentService.getCurrentAndChildDeptId(new HashMap<>(), 0L)).thenReturn(Collections.emptySet());
        when(mockDepartmentService.getOwnerDepartment(Arrays.asList(DepartmentVo.builder().build()),
                "userName")).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getDataAuth(new HashSet<>(Arrays.asList(0L)))).thenReturn("dataAuth");

        // Run the test
        loginServiceUnderTest.getDeptAndUserIntoModel(userModel);

        // Verify the results
    }

    @Test
    public void testGetDeptAndUserIntoModel_DepartmentServiceGetOwnerDepartmentReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();

        // Configure DepartmentService.queryAllDepartmentVos(...).
        final List<DepartmentVo> departmentVos = Arrays.asList(DepartmentVo.builder().build());
        when(mockDepartmentService.queryAllDepartmentVos()).thenReturn(departmentVos);

        when(mockDepartmentService.getParentIdAndChildrenMap(Arrays.asList(DepartmentVo.builder().build())))
                .thenReturn(new HashMap<>());
        when(mockDepartmentService.getCurrentAndChildDeptId(new HashMap<>(), 0L))
                .thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockDepartmentService.getOwnerDepartment(Arrays.asList(DepartmentVo.builder().build()),
                "userName")).thenReturn(Collections.emptyList());

        // Run the test
        loginServiceUnderTest.getDeptAndUserIntoModel(userModel);

        // Verify the results
    }

    @Test
    public void testGetDeptAndUserIntoModel_UserRepositoryReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .token("3feb3dfb-c3d7-4def-a4b7-70c736328d0e")
                .companyCode("companyCode")
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .isAdmin(0)
                .agentId("agentId")
                .agentExt("agentExt")
                .passwordOverdueDay("passwordOverdueDay")
                .isOpenPaste(0)
                .uid("uid")
                .deptIds(Arrays.asList(0L))
                .dataAuthDeptIds(Arrays.asList(0L))
                .deptAllUserId(Arrays.asList(0L))
                .dataAuth("dataAuth")
                .workPhoneNumber("workPhoneNumber")
                .agentType("agentType")
                .agentInfo(new AgentInfo(new DuYanInfo("accountId", "token", new HashMap<>())))
                .build();

        // Configure DepartmentService.queryAllDepartmentVos(...).
        final List<DepartmentVo> departmentVos = Arrays.asList(DepartmentVo.builder().build());
        when(mockDepartmentService.queryAllDepartmentVos()).thenReturn(departmentVos);

        when(mockDepartmentService.getParentIdAndChildrenMap(Arrays.asList(DepartmentVo.builder().build())))
                .thenReturn(new HashMap<>());
        when(mockDepartmentService.getCurrentAndChildDeptId(new HashMap<>(), 0L))
                .thenReturn(new HashSet<>(Arrays.asList(0L)));
        when(mockDepartmentService.getOwnerDepartment(Arrays.asList(DepartmentVo.builder().build()),
                "userName")).thenReturn(Arrays.asList(0L));
        when(mockUserRepository.findAllUsers(new HashSet<>(Arrays.asList(0L)))).thenReturn(Collections.emptyList());
        when(mockUserRoleDataAuthService.getDataAuth(new HashSet<>(Arrays.asList(0L)))).thenReturn("dataAuth");

        // Run the test
        loginServiceUnderTest.getDeptAndUserIntoModel(userModel);

        // Verify the results
    }

    @Test
    public void testGenerateValidCode() {
        // Setup
        final ValidCodeGenerateResp expectedResult = new ValidCodeGenerateResp();
        expectedResult.setCodeId("codeId");
        expectedResult.setImgBase64("imgBase64");

        // Configure AresPlusFeignClient.generateValidCode(...).
        final ValidCodeGenerateResp validCodeGenerateResp = new ValidCodeGenerateResp();
        validCodeGenerateResp.setCodeId("codeId");
        validCodeGenerateResp.setImgBase64("imgBase64");
        when(mockAresPlusFeignClient.generateValidCode()).thenReturn(validCodeGenerateResp);

        // Run the test
        final ValidCodeGenerateResp result = loginServiceUnderTest.generateValidCode();

        // Verify the results
        assertEquals(expectedResult, result);
    }
}

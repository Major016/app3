package cn.fintecher.fplms.service.service;

import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.entity.managentment.UserScheduling;
import cn.fintecher.fplms.service.listener.UserSchedulingListener;
import cn.fintecher.fplms.service.model.UserSchedulingExcelModel;
import cn.fintecher.fplms.service.model.request.SaveSchedulingRequest;
import cn.fintecher.fplms.service.model.request.SchedulingRequest;
import cn.fintecher.fplms.service.model.response.UserSchedulingEntity;
import cn.fintecher.fplms.service.model.response.UserSchedulingExportModel;
import cn.fintecher.fplms.service.model.response.UserSchedulingResponse;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.repository.UserSchedulingRepository;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserSchedulingServiceTest {

    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private UserSchedulingRepository mockUserSchedulingRepository;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private UserSchedulingListener mockUserSchedulingListener;
    @Mock
    private RedisTemplate<String, Object> mockJacksonObjectRedisTemplate;
    @Mock
    private DepartmentService mockDepartmentService;
    @Mock
    private UserRoleDataAuthService mockUserRoleDataAuthService;
    @Mock
    private DistributedLock distributedLock;

    @InjectMocks
    private UserSchedulingService userSchedulingServiceUnderTest;

    @Test
    public void testFindScheduling() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(10);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(deptId);
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(deptId);
//        when(mockUserRepository.count(any(Predicate.class))).thenReturn(0L);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Page<User> users = new PageImpl<>(Arrays.asList(user));
        when(mockUserRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(users);

        // Configure ModelMapper.map(...).
        final UserSchedulingResponse userSchedulingResponse = new UserSchedulingResponse();
        userSchedulingResponse.setAgentId(0L);
        userSchedulingResponse.setSchedulingDays("schedulingDays");
        userSchedulingResponse.setRestDays("restDays");
        userSchedulingResponse.setDeptName("deptName");
        final UserSchedulingEntity userSchedulingEntity = new UserSchedulingEntity();
        userSchedulingEntity.setSchedulingDate("");
        userSchedulingEntity.setPartScheduling("");
        userSchedulingEntity.setScheduling("");
        userSchedulingEntity.setSchedulingRest("");
        userSchedulingEntity.setAnnualLeave("");
        userSchedulingEntity.setCompassionateLeave("");
        userSchedulingEntity.setSickLeave("");
        userSchedulingEntity.setSchedulingOther("");
        userSchedulingEntity.setRemake("");
        userSchedulingResponse.setUserSchedulingSet(new HashSet<>(Arrays.asList(userSchedulingEntity)));
        final User source = new User();
        source.setId(0L);
        source.setUserName("userName");
        source.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        source.setDepartment(department1);
        when(mockModelMapper.map(source, UserSchedulingResponse.class)).thenReturn(userSchedulingResponse);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final ResponseEntity<Page<UserSchedulingResponse>> result = userSchedulingServiceUnderTest.findScheduling(
                request, userModel);

    }

    @Test
    public void testFindScheduling_DepartmentServiceReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(1);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE))
                .thenReturn(Collections.emptyList());
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.count(new BooleanBuilder(null))).thenReturn(0L);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Page<User> users = new PageImpl<>(Arrays.asList(user));
        when(mockUserRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(users);

        // Configure ModelMapper.map(...).
        final UserSchedulingResponse userSchedulingResponse = new UserSchedulingResponse();
        userSchedulingResponse.setAgentId(0L);
        userSchedulingResponse.setSchedulingDays("schedulingDays");
        userSchedulingResponse.setRestDays("restDays");
        userSchedulingResponse.setDeptName("deptName");
        final UserSchedulingEntity userSchedulingEntity = new UserSchedulingEntity();
        userSchedulingEntity.setSchedulingDate("");
        userSchedulingEntity.setPartScheduling("");
        userSchedulingEntity.setScheduling("");
        userSchedulingEntity.setSchedulingRest("");
        userSchedulingEntity.setAnnualLeave("");
        userSchedulingEntity.setCompassionateLeave("");
        userSchedulingEntity.setSickLeave("");
        userSchedulingEntity.setSchedulingOther("");
        userSchedulingEntity.setRemake("");
        userSchedulingResponse.setUserSchedulingSet(new HashSet<>(Arrays.asList(userSchedulingEntity)));
        final User source = new User();
        source.setId(0L);
        source.setUserName("userName");
        source.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        source.setDepartment(department1);
        when(mockModelMapper.map(source, UserSchedulingResponse.class)).thenReturn(userSchedulingResponse);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final ResponseEntity<Page<UserSchedulingResponse>> result = userSchedulingServiceUnderTest.findScheduling(
                request, userModel);

    }

    @Test
    public void testFindScheduling_UserRoleDataAuthServiceGetLimitDeptIdByDataAuthReturnsNull() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(1);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build())).thenReturn(null);
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.count(new BooleanBuilder(null))).thenReturn(0L);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Page<User> users = new PageImpl<>(Arrays.asList(user));
        when(mockUserRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(users);

        // Configure ModelMapper.map(...).
        final UserSchedulingResponse userSchedulingResponse = new UserSchedulingResponse();
        userSchedulingResponse.setAgentId(0L);
        userSchedulingResponse.setSchedulingDays("schedulingDays");
        userSchedulingResponse.setRestDays("restDays");
        userSchedulingResponse.setDeptName("deptName");
        final UserSchedulingEntity userSchedulingEntity = new UserSchedulingEntity();
        userSchedulingEntity.setSchedulingDate("");
        userSchedulingEntity.setPartScheduling("");
        userSchedulingEntity.setScheduling("");
        userSchedulingEntity.setSchedulingRest("");
        userSchedulingEntity.setAnnualLeave("");
        userSchedulingEntity.setCompassionateLeave("");
        userSchedulingEntity.setSickLeave("");
        userSchedulingEntity.setSchedulingOther("");
        userSchedulingEntity.setRemake("");
        userSchedulingResponse.setUserSchedulingSet(new HashSet<>(Arrays.asList(userSchedulingEntity)));
        final User source = new User();
        source.setId(0L);
        source.setUserName("userName");
        source.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        source.setDepartment(department1);
        when(mockModelMapper.map(source, UserSchedulingResponse.class)).thenReturn(userSchedulingResponse);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final ResponseEntity<Page<UserSchedulingResponse>> result = userSchedulingServiceUnderTest.findScheduling(
                request, userModel);

    }

    @Test
    public void testFindScheduling_UserRoleDataAuthServiceGetLimitDeptIdByDataAuthReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");

        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);

        request.setCurrentMonth("current-Month");
        request.setPage(0);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Collections.emptyList());
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.count(any(Predicate.class))).thenReturn(0L);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Page<User> users = new PageImpl<>(Arrays.asList(user));
        when(mockUserRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(users);

        // Configure ModelMapper.map(...).
        final UserSchedulingResponse userSchedulingResponse = new UserSchedulingResponse();
        userSchedulingResponse.setAgentId(0L);
        userSchedulingResponse.setSchedulingDays("schedulingDays");
        userSchedulingResponse.setRestDays("restDays");
        userSchedulingResponse.setDeptName("deptName");
        final UserSchedulingEntity userSchedulingEntity = new UserSchedulingEntity();
        userSchedulingEntity.setSchedulingDate("");
        userSchedulingEntity.setPartScheduling("");
        userSchedulingEntity.setScheduling("");
        userSchedulingEntity.setSchedulingRest("");
        userSchedulingEntity.setAnnualLeave("");
        userSchedulingEntity.setCompassionateLeave("");
        userSchedulingEntity.setSickLeave("");
        userSchedulingEntity.setSchedulingOther("");
        userSchedulingEntity.setRemake("");
        userSchedulingResponse.setUserSchedulingSet(new HashSet<>(Arrays.asList(userSchedulingEntity)));
        final User source = new User();
        source.setId(0L);
        source.setUserName("userName");
        source.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        source.setDepartment(department1);
        when(mockModelMapper.map(source, UserSchedulingResponse.class)).thenReturn(userSchedulingResponse);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final ResponseEntity<Page<UserSchedulingResponse>> result = userSchedulingServiceUnderTest.findScheduling(
                request, userModel);

    }

    @Test
    public void testFindScheduling_UserRoleDataAuthServiceGetLimitUserIdByDataAuthReturnsNull() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(1);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build())).thenReturn(null);
//        when(mockUserRepository.count(any(Predicate.class))).thenReturn(0L);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Page<User> users = new PageImpl<>(Arrays.asList(user));
        when(mockUserRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(users);

        // Configure ModelMapper.map(...).
        final UserSchedulingResponse userSchedulingResponse = new UserSchedulingResponse();
        userSchedulingResponse.setAgentId(0L);
        userSchedulingResponse.setSchedulingDays("schedulingDays");
        userSchedulingResponse.setRestDays("restDays");
        userSchedulingResponse.setDeptName("deptName");
        final UserSchedulingEntity userSchedulingEntity = new UserSchedulingEntity();
        userSchedulingEntity.setSchedulingDate("");
        userSchedulingEntity.setPartScheduling("");
        userSchedulingEntity.setScheduling("");
        userSchedulingEntity.setSchedulingRest("");
        userSchedulingEntity.setAnnualLeave("");
        userSchedulingEntity.setCompassionateLeave("");
        userSchedulingEntity.setSickLeave("");
        userSchedulingEntity.setSchedulingOther("");
        userSchedulingEntity.setRemake("");
        userSchedulingResponse.setUserSchedulingSet(new HashSet<>(Arrays.asList(userSchedulingEntity)));
        final User source = new User();
        source.setId(0L);
        source.setUserName("userName");
        source.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        source.setDepartment(department1);
        when(mockModelMapper.map(source, UserSchedulingResponse.class)).thenReturn(userSchedulingResponse);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final ResponseEntity<Page<UserSchedulingResponse>> result = userSchedulingServiceUnderTest.findScheduling(
                request, userModel);

    }

    @Test
    public void testFindScheduling_UserRoleDataAuthServiceGetLimitUserIdByDataAuthReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(1);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Collections.emptyList());
//        when(mockUserRepository.count(any(Predicate.class))).thenReturn(0L);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Page<User> users = new PageImpl<>(Arrays.asList(user));
        when(mockUserRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(users);

        // Configure ModelMapper.map(...).
        final UserSchedulingResponse userSchedulingResponse = new UserSchedulingResponse();
        userSchedulingResponse.setAgentId(0L);
        userSchedulingResponse.setSchedulingDays("2024-04-11");
        userSchedulingResponse.setRestDays("restDays");
        userSchedulingResponse.setDeptName("deptName");
        final UserSchedulingEntity userSchedulingEntity = new UserSchedulingEntity();
        userSchedulingEntity.setSchedulingDate("");
        userSchedulingEntity.setPartScheduling("");
        userSchedulingEntity.setScheduling("");
        userSchedulingEntity.setSchedulingRest("");
        userSchedulingEntity.setAnnualLeave("");
        userSchedulingEntity.setCompassionateLeave("");
        userSchedulingEntity.setSickLeave("");
        userSchedulingEntity.setSchedulingOther("");
        userSchedulingEntity.setRemake("");
        userSchedulingResponse.setUserSchedulingSet(new HashSet<>(Arrays.asList(userSchedulingEntity)));
        final User source = new User();
        source.setId(0L);
        source.setUserName("userName");
        source.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        source.setDepartment(department1);
        when(mockModelMapper.map(source, UserSchedulingResponse.class)).thenReturn(userSchedulingResponse);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final ResponseEntity<Page<UserSchedulingResponse>> result = userSchedulingServiceUnderTest.findScheduling(
                request, userModel);

    }

    @Test
    public void testFindScheduling_UserRepositoryFindAllReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(1);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.count(any(Predicate.class))).thenReturn(0L);
        when(mockUserRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final ResponseEntity<Page<UserSchedulingResponse>> result = userSchedulingServiceUnderTest.findScheduling(
                request, userModel);

    }

    @Test
    public void testFindScheduling_UserSchedulingRepositoryReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(1);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.count(new BooleanBuilder(null))).thenReturn(0L);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Page<User> users = new PageImpl<>(Arrays.asList(user));
        when(mockUserRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(users);

        // Configure ModelMapper.map(...).
        final UserSchedulingResponse userSchedulingResponse = new UserSchedulingResponse();
        userSchedulingResponse.setAgentId(0L);
        userSchedulingResponse.setSchedulingDays("schedulingDays");
        userSchedulingResponse.setRestDays("restDays");
        userSchedulingResponse.setDeptName("deptName");
        final UserSchedulingEntity userSchedulingEntity = new UserSchedulingEntity();
        userSchedulingEntity.setSchedulingDate("2024-04-11");
        userSchedulingEntity.setPartScheduling("");
        userSchedulingEntity.setScheduling("");
        userSchedulingEntity.setSchedulingRest("");
        userSchedulingEntity.setAnnualLeave("");
        userSchedulingEntity.setCompassionateLeave("");
        userSchedulingEntity.setSickLeave("");
        userSchedulingEntity.setSchedulingOther("");
        userSchedulingEntity.setRemake("");
        userSchedulingResponse.setUserSchedulingSet(new HashSet<>(Arrays.asList(userSchedulingEntity)));
        final User source = new User();
        source.setId(0L);
        source.setUserName("userName");
        source.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department1 = new Department();
        department1.setDeptName("deptName");
        source.setDepartment(department1);
        when(mockModelMapper.map(source, UserSchedulingResponse.class)).thenReturn(userSchedulingResponse);

//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(Collections.emptyList());

        // Run the test
        final ResponseEntity<Page<UserSchedulingResponse>> result = userSchedulingServiceUnderTest.findScheduling(
                request, userModel);

    }

    @Test
    public void testSaveScheduling() {
        // Setup
        final SaveSchedulingRequest request = new SaveSchedulingRequest();
        request.setUserId(Arrays.asList(0L));
        request.setSchedulingBeginDate(DateUtils.convert2Str(DateUtils.addMonths(new Date(), 1), "yyyy-M-d"));
        request.setSchedulingEndDate(DateUtils.convert2Str(DateUtils.addMonths(new Date(), 1), "yyyy-M-d"));
        request.setPartScheduling("partScheduling");
        request.setScheduling("scheduling");
        request.setSchedulingRest("schedulingRest");
        request.setAnnualLeave("annualLeave");
        request.setCompassionateLeave("compassionateLeave");
        request.setSickLeave("sickLeave");
        request.setSchedulingOther("2024-04-11");

//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(0L);

        // Run the test
        final ResponseEntity<Void> result = userSchedulingServiceUnderTest.saveScheduling(request);


    }

    @Test
    public void testAddOneDay() {

        userSchedulingServiceUnderTest.addOneDay(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                        0);
    }

    @Test
    public void testUserSchedulingExcel() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder().build();
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
//                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.queryUserNameByUserId(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));
//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(false);
//        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(null);

        // Configure UserRepository.findByUserName(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final List<User> users = Arrays.asList(user);
//        when(mockUserRepository.findByUserName("userName")).thenReturn(users);

//        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(0L);

        // Run the test
        final ResponseEntity<Map<String, Object>> result = userSchedulingServiceUnderTest.userSchedulingExcel(file,
                userModel);


    }

    @Test
    public void testUserSchedulingExcelLock() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder().build();

        // Configure UserRepository.findByUserName(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);

        when(distributedLock.tryLockV1(anyString(), anyLong(), anyLong())).thenReturn(true);
        // Run the test
        final ResponseEntity<Map<String, Object>> result = userSchedulingServiceUnderTest.tryUserSchedulingExcel(file,
                userModel);
        assert result != null;
    }

    @Test
    public void testUserSchedulingExcel_UserRoleDataAuthServiceReturnsNull() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder().build();
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build())).thenReturn(null);
//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(false);
//        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(null);

        // Configure UserRepository.findByUserName(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final List<User> users = Arrays.asList(user);
//        when(mockUserRepository.findByUserName("userName")).thenReturn(users);

//        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(0L);

        // Run the test
        final ResponseEntity<Map<String, Object>> result = userSchedulingServiceUnderTest.userSchedulingExcel(file,
                userModel);


    }

    @Test
    public void testUserSchedulingExcel_UserRoleDataAuthServiceReturnsNoItems() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder().build();
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
//                .thenReturn(Collections.emptyList());
//        when(mockUserRepository.queryUserNameByUserId(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));
//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(false);
//        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(null);

        // Configure UserRepository.findByUserName(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final List<User> users = Arrays.asList(user);
//        when(mockUserRepository.findByUserName("userName")).thenReturn(users);

//        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(0L);

        // Run the test
        final ResponseEntity<Map<String, Object>> result = userSchedulingServiceUnderTest.userSchedulingExcel(file,
                userModel);


    }

    @Test
    public void testUserSchedulingExcel_UserRepositoryQueryUserNameByUserIdReturnsNoItems() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder().build();
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
//                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.queryUserNameByUserId(Arrays.asList(0L))).thenReturn(Collections.emptyList());
//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(false);
//        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(null);

        // Configure UserRepository.findByUserName(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final List<User> users = Arrays.asList(user);
//        when(mockUserRepository.findByUserName("userName")).thenReturn(users);

//        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(0L);

        // Run the test
        final ResponseEntity<Map<String, Object>> result = userSchedulingServiceUnderTest.userSchedulingExcel(file,
                userModel);


    }

    @Test
    public void testUserSchedulingExcel_RedisTemplateHasKeyReturnsNull() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder().build();
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
//                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.queryUserNameByUserId(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));
//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(null);
//        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(null);

        // Configure UserRepository.findByUserName(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final List<User> users = Arrays.asList(user);
//        when(mockUserRepository.findByUserName("userName")).thenReturn(users);

//        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(0L);

        // Run the test
        final ResponseEntity<Map<String, Object>> result = userSchedulingServiceUnderTest.userSchedulingExcel(file,
                userModel);


    }

    @Test
    public void testUserSchedulingExcel_UserRepositoryFindByUserNameReturnsNoItems() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder().build();
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
//                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.queryUserNameByUserId(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));
//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(false);
//        when(mockUserRepository.findByUserName("userName")).thenReturn(Collections.emptyList());
//        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(null);
//        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(0L);

        // Run the test
        final ResponseEntity<Map<String, Object>> result = userSchedulingServiceUnderTest.userSchedulingExcel(file,
                userModel);


    }

    @Test
    public void testUserSchedulingExcel_UserSchedulingRepositoryFindBySchedulingDateAndUserIdReturnsNull() throws Exception {
        // Setup
        final MultipartFile file = new MockMultipartFile("name", "content".getBytes());
        final UserModel userModel = UserModel.builder().build();
//        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
//                .thenReturn(Arrays.asList(0L));
//        when(mockUserRepository.queryUserNameByUserId(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));
//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(false);
//        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(null);
//        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(null);

        // Run the test
        final ResponseEntity<Map<String, Object>> result = userSchedulingServiceUnderTest.userSchedulingExcel(file,
                userModel);


    }

    @Test
    public void testProcessUserSchedulingList2() {
        // Setup
        final UserSchedulingExcelModel userSchedulingExcelModel = new UserSchedulingExcelModel();
        userSchedulingExcelModel.setRowNum(0);
        userSchedulingExcelModel.setErrorMsg("errorMsg");
        userSchedulingExcelModel.setId(0L);
        userSchedulingExcelModel.setUserName("userName");
        userSchedulingExcelModel.setSchedulingDate("schedulingDate");
        final List<UserSchedulingExcelModel> excelModelList = Arrays.asList(userSchedulingExcelModel);
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> expectedResult = Arrays.asList(userScheduling);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(false);
        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(0L);

        // Run the test
        final List<UserScheduling> result = userSchedulingServiceUnderTest.processUserSchedulingList("userName",
                excelModelList);


    }

    @Test
    public void testProcessUserSchedulingList2_RedisTemplateHasKeyReturnsNull() {
        // Setup
        final UserSchedulingExcelModel userSchedulingExcelModel = new UserSchedulingExcelModel();
        userSchedulingExcelModel.setRowNum(0);
        userSchedulingExcelModel.setErrorMsg("errorMsg");
        userSchedulingExcelModel.setId(0L);
        userSchedulingExcelModel.setUserName("userName");
        userSchedulingExcelModel.setSchedulingDate("schedulingDate");
        final List<UserSchedulingExcelModel> excelModelList = Arrays.asList(userSchedulingExcelModel);
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> expectedResult = Arrays.asList(userScheduling);
//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(null);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(0L);

        // Run the test
        final List<UserScheduling> result = userSchedulingServiceUnderTest.processUserSchedulingList("userName",
                excelModelList);


    }

    @Test
    public void testProcessUserSchedulingList2_UserSchedulingRepositoryFindBySchedulingDateAndUserIdReturnsNull() {
        // Setup
        final UserSchedulingExcelModel userSchedulingExcelModel = new UserSchedulingExcelModel();
        userSchedulingExcelModel.setRowNum(0);
        userSchedulingExcelModel.setErrorMsg("errorMsg");
        userSchedulingExcelModel.setId(0L);
        userSchedulingExcelModel.setUserName("userName");
        userSchedulingExcelModel.setSchedulingDate("schedulingDate");
        final List<UserSchedulingExcelModel> excelModelList = Arrays.asList(userSchedulingExcelModel);
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> expectedResult = Arrays.asList(userScheduling);
//        when(mockJacksonObjectRedisTemplate.hasKey("key")).thenReturn(false);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockUserRepository.findUserIdByUserName("userName")).thenReturn(0L);
//        when(mockUserSchedulingRepository.findBySchedulingDateAndUserId(
//                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0L)).thenReturn(null);

        // Run the test
        final List<UserScheduling> result = userSchedulingServiceUnderTest.processUserSchedulingList("userName",
                excelModelList);


    }

    @Test
    public void testGetSchedulingDatas() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder().build();
        final UserSchedulingExportModel userSchedulingExportModel = new UserSchedulingExportModel();
        userSchedulingExportModel.setUserName("userName");
        userSchedulingExportModel.setSchedulingDate("schedulingDate");
        userSchedulingExportModel.setPartScheduling("partScheduling");
        userSchedulingExportModel.setScheduling("scheduling");
        userSchedulingExportModel.setSchedulingRest("schedulingRest");
        final List<UserSchedulingExportModel> expectedResult = Arrays.asList(userSchedulingExportModel);
        when(mockDepartmentService.getParentIdBySubDepartmentsId(anyLong(), anyBoolean())).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(deptId);
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(deptId);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
        when(mockUserSchedulingRepository.findByUserId(anyLong(), anyString(), anyString())).thenReturn(userSchedulings);

        // Run the test
        final List<UserSchedulingExportModel> result = userSchedulingServiceUnderTest.getSchedulingDatas(request,
                userModel);

    }

    @Test
    public void testGetSchedulingDatas_DepartmentServiceReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        request.setDeptId(Arrays.asList(0L));
        request.setCurrentMonth("currentMonth");
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder().build();
        final UserSchedulingExportModel userSchedulingExportModel = new UserSchedulingExportModel();
        userSchedulingExportModel.setUserName("userName");
        userSchedulingExportModel.setSchedulingDate("schedulingDate");
        userSchedulingExportModel.setPartScheduling("partScheduling");
        userSchedulingExportModel.setScheduling("scheduling");
        userSchedulingExportModel.setSchedulingRest("schedulingRest");
        final List<UserSchedulingExportModel> expectedResult = Arrays.asList(userSchedulingExportModel);
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE))
                .thenReturn(Collections.emptyList());
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final List<UserSchedulingExportModel> result = userSchedulingServiceUnderTest.getSchedulingDatas(request,
                userModel);

    }

    @Test
    public void testGetSchedulingDatas_UserRoleDataAuthServiceGetLimitDeptIdByDataAuthReturnsNull() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(1);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        final UserSchedulingExportModel userSchedulingExportModel = new UserSchedulingExportModel();
        userSchedulingExportModel.setUserName("userName");
        userSchedulingExportModel.setSchedulingDate("schedulingDate");
        userSchedulingExportModel.setPartScheduling("partScheduling");
        userSchedulingExportModel.setScheduling("scheduling");
        userSchedulingExportModel.setSchedulingRest("schedulingRest");
        final List<UserSchedulingExportModel> expectedResult = Arrays.asList(userSchedulingExportModel);
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build())).thenReturn(null);
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final List<UserSchedulingExportModel> result = userSchedulingServiceUnderTest.getSchedulingDatas(request,
                userModel);

    }

    @Test
    public void testGetSchedulingDatas_UserRoleDataAuthServiceGetLimitDeptIdByDataAuthReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        request.setDeptId(Arrays.asList(0L));
        request.setCurrentMonth("currentMonth");
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder().build();
        final UserSchedulingExportModel userSchedulingExportModel = new UserSchedulingExportModel();
        userSchedulingExportModel.setUserName("userName");
        userSchedulingExportModel.setSchedulingDate("schedulingDate");
        userSchedulingExportModel.setPartScheduling("partScheduling");
        userSchedulingExportModel.setScheduling("scheduling");
        userSchedulingExportModel.setSchedulingRest("schedulingRest");
        final List<UserSchedulingExportModel> expectedResult = Arrays.asList(userSchedulingExportModel);
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Collections.emptyList());
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final List<UserSchedulingExportModel> result = userSchedulingServiceUnderTest.getSchedulingDatas(request,
                userModel);

    }

    @Test
    public void testGetSchedulingDatas_UserRoleDataAuthServiceGetLimitUserIdByDataAuthReturnsNull() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder().build();
        final UserSchedulingExportModel userSchedulingExportModel = new UserSchedulingExportModel();
        userSchedulingExportModel.setUserName("userName");
        userSchedulingExportModel.setSchedulingDate("schedulingDate");
        userSchedulingExportModel.setPartScheduling("partScheduling");
        userSchedulingExportModel.setScheduling("scheduling");
        userSchedulingExportModel.setSchedulingRest("schedulingRest");
        final List<UserSchedulingExportModel> expectedResult = Arrays.asList(userSchedulingExportModel);
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build())).thenReturn(null);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final List<UserSchedulingExportModel> result = userSchedulingServiceUnderTest.getSchedulingDatas(request,
                userModel);

    }

    @Test
    public void testGetSchedulingDatas_UserRoleDataAuthServiceGetLimitUserIdByDataAuthReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(0);
        request.setSize(0);

        final UserModel userModel = UserModel.builder().build();
        final UserSchedulingExportModel userSchedulingExportModel = new UserSchedulingExportModel();
        userSchedulingExportModel.setUserName("userName");
        userSchedulingExportModel.setSchedulingDate("schedulingDate");
        userSchedulingExportModel.setPartScheduling("partScheduling");
        userSchedulingExportModel.setScheduling("scheduling");
        userSchedulingExportModel.setSchedulingRest("schedulingRest");
        final List<UserSchedulingExportModel> expectedResult = Arrays.asList(userSchedulingExportModel);
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Collections.emptyList());

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        final List<UserSchedulingExportModel> result = userSchedulingServiceUnderTest.getSchedulingDatas(request,
                userModel);

    }

    @Test
    public void testGetSchedulingDatas_UserRepositoryReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(1);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        final UserSchedulingExportModel userSchedulingExportModel = new UserSchedulingExportModel();
        userSchedulingExportModel.setUserName("userName");
        userSchedulingExportModel.setSchedulingDate("schedulingDate");
        userSchedulingExportModel.setPartScheduling("partScheduling");
        userSchedulingExportModel.setScheduling("scheduling");
        userSchedulingExportModel.setSchedulingRest("schedulingRest");
        final List<UserSchedulingExportModel> expectedResult = Arrays.asList(userSchedulingExportModel);
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final List<UserSchedulingExportModel> result = userSchedulingServiceUnderTest.getSchedulingDatas(request,
                userModel);

    }

    @Test
    public void testGetSchedulingDatas_UserSchedulingRepositoryReturnsNoItems() {
        // Setup
        final SchedulingRequest request = new SchedulingRequest();
        request.setRealName("realName");
        request.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        request.setDeptId(deptId);
        request.setCurrentMonth("current-Month");
        request.setPage(1);
        request.setSize(10);

        final UserModel userModel = UserModel.builder().build();
        final UserSchedulingExportModel userSchedulingExportModel = new UserSchedulingExportModel();
        userSchedulingExportModel.setUserName("userName");
        userSchedulingExportModel.setSchedulingDate("schedulingDate");
        userSchedulingExportModel.setPartScheduling("partScheduling");
        userSchedulingExportModel.setScheduling("scheduling");
        userSchedulingExportModel.setSchedulingRest("schedulingRest");
        final List<UserSchedulingExportModel> expectedResult = Arrays.asList(userSchedulingExportModel);
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(users);

//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(Collections.emptyList());

        // Run the test
        final List<UserSchedulingExportModel> result = userSchedulingServiceUnderTest.getSchedulingDatas(request,
                userModel);

    }

    @Test
    public void testExportScheduLingDown() {
        // Setup
        final SchedulingRequest schedRequest = new SchedulingRequest();
        schedRequest.setRealName("realName");
        schedRequest.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        schedRequest.setDeptId(deptId);
        schedRequest.setCurrentMonth("current-Month");
        schedRequest.setPage(0);
        schedRequest.setSize(0);

        final MockHttpServletResponse response = new MockHttpServletResponse();
        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        userSchedulingServiceUnderTest.exportScheduLingDown(schedRequest, response, userModel);

    }

    @Test
    public void testExportScheduLingDown_DepartmentServiceReturnsNoItems() {
        // Setup
        final SchedulingRequest schedRequest = new SchedulingRequest();
        schedRequest.setRealName("realName");
        schedRequest.setUserName("userName");
        schedRequest.setDeptId(Arrays.asList(0L));
        schedRequest.setCurrentMonth("currentMonth");
        schedRequest.setPage(0);
        schedRequest.setSize(0);

        final MockHttpServletResponse response = new MockHttpServletResponse();
        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE))
                .thenReturn(Collections.emptyList());
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        userSchedulingServiceUnderTest.exportScheduLingDown(schedRequest, response, userModel);

    }

    @Test
    public void testExportScheduLingDown_UserRoleDataAuthServiceGetLimitDeptIdByDataAuthReturnsNull() {
        // Setup
        final SchedulingRequest schedRequest = new SchedulingRequest();
        schedRequest.setRealName("realName");
        schedRequest.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        schedRequest.setDeptId(deptId);
        schedRequest.setCurrentMonth("current-Month");
        schedRequest.setPage(0);
        schedRequest.setSize(0);

        final MockHttpServletResponse response = new MockHttpServletResponse();
        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build())).thenReturn(null);
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        userSchedulingServiceUnderTest.exportScheduLingDown(schedRequest, response, userModel);

    }

    @Test
    public void testExportScheduLingDown_UserRoleDataAuthServiceGetLimitDeptIdByDataAuthReturnsNoItems() {
        // Setup
        final SchedulingRequest schedRequest = new SchedulingRequest();
        schedRequest.setRealName("realName");
        schedRequest.setUserName("userName");
        schedRequest.setDeptId(Arrays.asList(0L));
        schedRequest.setCurrentMonth("currentMonth");
        schedRequest.setPage(0);
        schedRequest.setSize(0);

        final MockHttpServletResponse response = new MockHttpServletResponse();
        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Collections.emptyList());
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
//        when(mockUserRepository.findAll(new BooleanBuilder(null))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        userSchedulingServiceUnderTest.exportScheduLingDown(schedRequest, response, userModel);

    }

    @Test
    public void testExportScheduLingDown_UserRoleDataAuthServiceGetLimitUserIdByDataAuthReturnsNull() {
        // Setup
        final SchedulingRequest schedRequest = new SchedulingRequest();
        schedRequest.setRealName("realName");
        schedRequest.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        schedRequest.setDeptId(deptId);
        schedRequest.setCurrentMonth("current-Month");
        schedRequest.setPage(0);
        schedRequest.setSize(0);

        final MockHttpServletResponse response = new MockHttpServletResponse();
        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build())).thenReturn(null);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        userSchedulingServiceUnderTest.exportScheduLingDown(schedRequest, response, userModel);

    }

    @Test
    public void testExportScheduLingDown_UserRoleDataAuthServiceGetLimitUserIdByDataAuthReturnsNoItems() {
        // Setup
        final SchedulingRequest schedRequest = new SchedulingRequest();
        schedRequest.setRealName("realName");
        schedRequest.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        schedRequest.setDeptId(deptId);
        schedRequest.setCurrentMonth("current-Month");
        schedRequest.setPage(0);
        schedRequest.setSize(0);

        final MockHttpServletResponse response = new MockHttpServletResponse();
        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Collections.emptyList());

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(users);

        // Configure UserSchedulingRepository.findByUserId(...).
        final UserScheduling userScheduling = new UserScheduling();
        userScheduling.setId(0L);
        userScheduling.setUserId(0L);
        userScheduling.setSchedulingDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setScheduling("scheduling");
        userScheduling.setSchedulingRest("schedulingRest");
        userScheduling.setAnnualLeave("annualLeave");
        userScheduling.setCompassionateLeave("compassionateLeave");
        userScheduling.setSickLeave("sickLeave");
        userScheduling.setSchedulingOther("schedulingOther");
        userScheduling.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        userScheduling.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<UserScheduling> userSchedulings = Arrays.asList(userScheduling);
//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(userSchedulings);

        // Run the test
        userSchedulingServiceUnderTest.exportScheduLingDown(schedRequest, response, userModel);

    }

    @Test
    public void testExportScheduLingDown_UserRepositoryReturnsNoItems() {
        // Setup
        final SchedulingRequest schedRequest = new SchedulingRequest();
        schedRequest.setRealName("realName");
        schedRequest.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        schedRequest.setDeptId(deptId);
        schedRequest.setCurrentMonth("current-Month");
        schedRequest.setPage(0);
        schedRequest.setSize(0);

        final MockHttpServletResponse response = new MockHttpServletResponse();
        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        userSchedulingServiceUnderTest.exportScheduLingDown(schedRequest, response, userModel);

    }

    @Test
    public void testExportScheduLingDown_UserSchedulingRepositoryReturnsNoItems() {
        // Setup
        final SchedulingRequest schedRequest = new SchedulingRequest();
        schedRequest.setRealName("realName");
        schedRequest.setUserName("userName");
        List<Long> deptId = new ArrayList<>();
        deptId.add(0L);
        schedRequest.setDeptId(deptId);
        schedRequest.setCurrentMonth("current-Month");
        schedRequest.setPage(0);
        schedRequest.setSize(0);

        final MockHttpServletResponse response = new MockHttpServletResponse();
        final UserModel userModel = UserModel.builder().build();
        when(mockDepartmentService.getParentIdBySubDepartmentsId(0L, Boolean.FALSE)).thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitDeptIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));
        when(mockUserRoleDataAuthService.getLimitUserIdByDataAuth(UserModel.builder().build()))
                .thenReturn(Arrays.asList(0L));

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setId(0L);
        user.setUserName("userName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        final Iterable<User> users = Arrays.asList(user);
        when(mockUserRepository.findAll(any(Predicate.class))).thenReturn(users);

//        when(mockUserSchedulingRepository.findByUserId(0L, "year", "month")).thenReturn(Collections.emptyList());

        // Run the test
        userSchedulingServiceUnderTest.exportScheduLingDown(schedRequest, response, userModel);

    }
}

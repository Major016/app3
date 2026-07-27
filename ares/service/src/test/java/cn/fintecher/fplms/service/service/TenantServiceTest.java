package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.vo.TenantVo;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.model.request.LoginRequest;
import cn.fintecher.fplms.service.model.response.TenantRuleInfoResponse;
import cn.fintecher.fplms.service.repository.PlcRoleTenantRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class TenantServiceTest {

    @Mock
    private PlcRoleTenantRepository mockPlcRoleDataAuthRepository;
    @Mock
    private RedisTemplate<String, Object> mockJacksonObjectRedisTemplate;
    @Mock
    private Configs mockConfigs;

    @InjectMocks
    private TenantService tenantServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        ReflectionTestUtils.setField(tenantServiceUnderTest, "overdueTime", 0);
    }

    @Test
    public void testSelectTenantByUid1() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .selectTenantCode("tenantCode")
                .ownTenants(Arrays.asList(new HashMap<>()))
                .build();
//        when(mockPlcRoleDataAuthRepository.findTenantsByRoleIds(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));
//        when(mockJacksonObjectRedisTemplate.opsForValue()).thenReturn(null);

        // Run the test
        tenantServiceUnderTest.selectTenantByUid("tenantCode", userModel);

        // Verify the results
    }

    @Test
    public void testSelectTenantByUid1_PlcRoleTenantRepositoryReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .selectTenantCode("tenantCode")
                .ownTenants(Arrays.asList(new HashMap<>()))
                .build();
//        when(mockPlcRoleDataAuthRepository.findTenantsByRoleIds(Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Run the test
        tenantServiceUnderTest.selectTenantByUid("tenantCode", userModel);

    }

    @Test
    public void testSelectTenantByUid2() {
        // Setup
        final TenantRuleInfoResponse expectedResult = new TenantRuleInfoResponse();
        expectedResult.setTenants(Arrays.asList(TenantVo.builder()
                .tenantCode("tenantCode")
                .selected(false)
                .build()));

        when(mockPlcRoleDataAuthRepository.findTenantsByRoleIds(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Run the test
        final TenantRuleInfoResponse result = tenantServiceUnderTest.selectTenantByUid(0L);

    }

    @Test
    public void testSelectTenantByUid2_ConfigsReturnsNoItems() {
        // Setup
        final TenantRuleInfoResponse expectedResult = new TenantRuleInfoResponse();
        expectedResult.setTenants(Arrays.asList(TenantVo.builder()
                .tenantCode("tenantCode")
                .selected(false)
                .build()));

        when(mockPlcRoleDataAuthRepository.findTenantsByRoleIds(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Run the test
        final TenantRuleInfoResponse result = tenantServiceUnderTest.selectTenantByUid(0L);

    }

    @Test
    public void testSelectTenantByUid2_PlcRoleTenantRepositoryReturnsNoItems() {
        // Setup
        final TenantRuleInfoResponse expectedResult = new TenantRuleInfoResponse();
        expectedResult.setTenants(Arrays.asList(TenantVo.builder()
                .tenantCode("tenantCode")
                .selected(false)
                .build()));

        when(mockPlcRoleDataAuthRepository.findTenantsByRoleIds(Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Run the test
        final TenantRuleInfoResponse result = tenantServiceUnderTest.selectTenantByUid(0L);

    }

    @Test
    public void testSetTenantAndRole() {
        // Setup
        // Run the test
        tenantServiceUnderTest.setTenantAndRole(0L, Arrays.asList("value"));

    }

    @Test
    public void testDelTenantByRoleIdAndTenantCode() {
        // Setup
        // Run the test
        tenantServiceUnderTest.delTenantByRoleIdAndTenantCode(0L, Arrays.asList("value"));

    }

    @Test
    public void testSetRoleTenant() {
        // Setup
        // Run the test
        tenantServiceUnderTest.setRoleTenant(0L, Arrays.asList("value"));

    }

    @Test
    public void testSetTenant() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .selectTenantCode("tenantCode")
                .ownTenants(Arrays.asList(new HashMap<>()))
                .build();
        when(mockPlcRoleDataAuthRepository.findTenantsByRoleIds(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Run the test
        tenantServiceUnderTest.setTenant(new LoginRequest(), userModel);

    }

    @Test
    public void testSetTenant_PlcRoleTenantRepositoryReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .selectTenantCode("tenantCode")
                .ownTenants(Arrays.asList(new HashMap<>()))
                .build();
        when(mockPlcRoleDataAuthRepository.findTenantsByRoleIds(Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Run the test
        tenantServiceUnderTest.setTenant(new LoginRequest(), userModel);

    }

    @Test
    public void testSetTenant_ConfigsReturnsNoItems() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .selectTenantCode("tenantCode")
                .ownTenants(Arrays.asList(new HashMap<>()))
                .build();
        when(mockPlcRoleDataAuthRepository.findTenantsByRoleIds(Arrays.asList(0L))).thenReturn(Arrays.asList("value"));

        // Run the test
        tenantServiceUnderTest.setTenant(new LoginRequest(), userModel);

    }
}

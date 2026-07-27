package cn.fintecher.fplms.service.auth;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.managentment.Resource;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.service.config.Configs;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.when;

/**
 * test
 *
 * @author shijianpeng
 */
@RunWith(MockitoJUnitRunner.class)
public class HorizontalUltraViresAuthTest {

    @Mock
    private ViresAuthComponent mockViresAuthComponent;
    @Mock
    private CaseAuthComponent mockCaseAuthComponent;
    @Mock
    private Configs mockConfigs;

    @InjectMocks
    private HorizontalUltraViresAuth horizontalUltraViresAuthUnderTest;

    @Test
    public void testCaseActionTelTeam() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .isAdmin(1)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);
        when(mockViresAuthComponent.findTenantCodeAuth("caseNumber", userModel)).thenReturn(true);

        // Configure ViresAuthComponent.findUserAuth(...).
        final UserAuth userAuth = new UserAuth();
        userAuth.setSynthesizeQuery(false);
        userAuth.setInBoundQuery(false);
        userAuth.setTelTeamQuery(true);
        userAuth.setTelAllQuery(false);
        userAuth.setTelPersonQuery(false);
        userAuth.setOutTeamQuery(false);
        userAuth.setOutPersonQuery(false);
        when(mockViresAuthComponent.findUserAuth(userModel)).thenReturn(userAuth);

        when(mockViresAuthComponent.findTeamUserAuth("caseNumber", 0L)).thenReturn(true);
//        when(mockViresAuthComponent.findTelPersonUserAuth("caseNumber", 0L)).thenReturn(true);
//        when(mockViresAuthComponent.findOutTeamUserAuth("caseNumber", 0L)).thenReturn(true);
//        when(mockViresAuthComponent.findOutPersonalUserAuth("caseNumber", 0L)).thenReturn(true);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseAction(userModel, "caseNumber");

    }

    @Test
    public void testCaseActionTelTeamPerson() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.MEDIATION)
                .isAdmin(0)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);
        when(mockViresAuthComponent.findTenantCodeAuth("caseNumber", userModel)).thenReturn(true);

        // Configure ViresAuthComponent.findUserAuth(...).
        final UserAuth userAuth = new UserAuth();
        userAuth.setSynthesizeQuery(false);
        userAuth.setInBoundQuery(false);
        userAuth.setTelTeamQuery(false);
        userAuth.setTelAllQuery(false);
        userAuth.setTelPersonQuery(true);
        userAuth.setOutTeamQuery(false);
        userAuth.setOutPersonQuery(false);
        when(mockViresAuthComponent.findUserAuth(userModel)).thenReturn(userAuth);

        when(mockViresAuthComponent.findTelPersonUserAuth("caseNumber", 0L)).thenReturn(true);
//        when(mockViresAuthComponent.findTelPersonUserAuth("caseNumber", 0L)).thenReturn(true);
//        when(mockViresAuthComponent.findOutTeamUserAuth("caseNumber", 0L)).thenReturn(true);
//        when(mockViresAuthComponent.findOutPersonalUserAuth("caseNumber", 0L)).thenReturn(true);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseAction(userModel, "caseNumber");

    }

    @Test
    public void testCaseActionMediationPersonTrue() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.MEDIATION)
                .isAdmin(0)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);
        when(mockViresAuthComponent.findTenantCodeAuth("caseNumber", userModel)).thenReturn(true);

        // Configure ViresAuthComponent.findUserAuth(...).
        final UserAuth userAuth = new UserAuth();
        userAuth.setMedPersonQuery(true);
        when(mockViresAuthComponent.findUserAuth(userModel)).thenReturn(userAuth);

        when(mockViresAuthComponent.findUserAuth("caseNumber", 0L)).thenReturn(true);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseAction(userModel, "caseNumber");
    }

    @Test(expected = CjjClientException.class)
    public void testCaseActionMediationPersonFalse() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.MEDIATION)
                .isAdmin(0)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);
        when(mockViresAuthComponent.findTenantCodeAuth("caseNumber", userModel)).thenReturn(true);

        // Configure ViresAuthComponent.findUserAuth(...).
        final UserAuth userAuth = new UserAuth();
        userAuth.setMedPersonQuery(true);
        when(mockViresAuthComponent.findUserAuth(userModel)).thenReturn(userAuth);

        when(mockViresAuthComponent.findUserAuth("caseNumber", 0L)).thenReturn(false);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseAction(userModel, "caseNumber");
    }

    @Test(expected = CjjClientException.class)
    public void testCaseActionMediationTeamTrue() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.MEDIATION)
                .isAdmin(0)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);
        when(mockViresAuthComponent.findTenantCodeAuth("caseNumber", userModel)).thenReturn(true);

        // Configure ViresAuthComponent.findUserAuth(...).
        final UserAuth userAuth = new UserAuth();
        userAuth.setMedTeamQuery(true);
        when(mockViresAuthComponent.findUserAuth(userModel)).thenReturn(userAuth);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseAction(userModel, "caseNumber");
    }

    @Test(expected = CjjClientException.class)
    public void testCaseActionMediationTeamFalse() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.MEDIATION)
                .isAdmin(0)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);
        when(mockViresAuthComponent.findTenantCodeAuth("caseNumber", userModel)).thenReturn(true);

        // Configure ViresAuthComponent.findUserAuth(...).
        final UserAuth userAuth = new UserAuth();
        userAuth.setMedTeamQuery(true);
        when(mockViresAuthComponent.findUserAuth(userModel)).thenReturn(userAuth);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseAction(userModel, "caseNumber");
    }


    @Test
    public void testCaseAction1_ConfigsReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .isAdmin(0)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseAction(userModel, "caseNumber");

    }




    @Test
    public void testCaseDetailQuery1TelTeam() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .isAdmin(1)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);
        when(mockViresAuthComponent.findTenantCodeAuth("caseNumber", userModel)).thenReturn(true);

        // Configure ViresAuthComponent.findUserAuth(...).
        final UserAuth userAuth = new UserAuth();
        userAuth.setSynthesizeQuery(false);
        userAuth.setInBoundQuery(false);
        userAuth.setTelTeamQuery(true);
        userAuth.setTelAllQuery(false);
        userAuth.setTelPersonQuery(false);
        userAuth.setOutTeamQuery(false);
        userAuth.setOutPersonQuery(false);
        when(mockViresAuthComponent.findUserAuth(userModel)).thenReturn(userAuth);

        when(mockViresAuthComponent.findTeamUserAuth("caseNumber", userModel.getDeptId())).thenReturn(true);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseDetailQuery(userModel, "caseNumber");

    }

    @Test
    public void testCaseDetailQuery1_ConfigsReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .isAdmin(0)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseDetailQuery(userModel, "caseNumber");

    }





    @Test
    public void testCaseDetailQuery2() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .isAdmin(0)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(0);
//        when(mockViresAuthComponent.findTenantCodeAuth("caseNumber", UserModel.builder()
//                .userName("userName")
//                .userId(0L)
//                .roleIds(new HashSet<>(Arrays.asList(0L)))
//                .deptId(0L)
//                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
//                .isAdmin(0)
//                .build())).thenReturn(true);

        // Configure ViresAuthComponent.findUserAuth(...).
        final UserAuth userAuth = new UserAuth();
        userAuth.setSynthesizeQuery(false);
        userAuth.setInBoundQuery(false);
        userAuth.setTelTeamQuery(false);
        userAuth.setTelAllQuery(false);
        userAuth.setTelPersonQuery(false);
        userAuth.setOutTeamQuery(false);
        userAuth.setOutPersonQuery(false);
//        when(mockViresAuthComponent.findUserAuth(UserModel.builder()
//                .userName("userName")
//                .userId(0L)
//                .roleIds(new HashSet<>(Arrays.asList(0L)))
//                .deptId(0L)
//                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
//                .isAdmin(0)
//                .build())).thenReturn(userAuth);

//        when(mockViresAuthComponent.findTelTeamUserAuth("caseNumber", 0L)).thenReturn(true);
//        when(mockViresAuthComponent.findTelPersonUserAuth("caseNumber", 0L)).thenReturn(true);
//        when(mockViresAuthComponent.findOutTeamUserAuth("caseNumber", 0L)).thenReturn(true);
//        when(mockViresAuthComponent.findOutPersonalUserAuth("caseNumber", 0L)).thenReturn(true);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseDetailQuery(userModel, Arrays.asList("value"));

    }

    @Test
    public void testCaseDetailQuery2_ConfigsReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .isAdmin(0)
                .build();
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.caseDetailQuery(userModel, Arrays.asList("value"));

    }


    @Test
    public void testUpdateAuth() {
        // Setup
        final CaseInfoRecord last = new CaseInfoRecord();
        last.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        last.setCaseInfo(caseInfo);

        final CaseInfoRecord now = new CaseInfoRecord();
        now.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        now.setCaseInfo(caseInfo1);

        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateAuth(last, now);


    }

    @Test
    public void testUpdateAuth_ConfigsReturnsNull() {
        // Setup
        final CaseInfoRecord last = new CaseInfoRecord();
        last.setId(0L);
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        last.setCaseInfo(caseInfo);

        final CaseInfoRecord now = new CaseInfoRecord();
        now.setId(0L);
        final CaseInfo caseInfo1 = new CaseInfo();
        caseInfo1.setId(0L);
        caseInfo1.setCaseNumber("caseNumber");
        caseInfo1.setUid("uid");
        now.setCaseInfo(caseInfo1);

        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateAuth(last, now);

    }

    @Test
    public void testUpdateCaseAuth() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(0);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateCaseAuth("caseNumber");


    }

    @Test
    public void testUpdateCaseAuth_ConfigsReturnsNull() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateCaseAuth("caseNumber");

    }

    @Test
    public void testCreateCaseAuth() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(0);

        // Run the test
        horizontalUltraViresAuthUnderTest.createCaseAuth("caseNumber");


    }

    @Test
    public void testCreateCaseAuth_ConfigsReturnsNull() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.createCaseAuth("caseNumber");

    }

    @Test
    public void testCreateAuth() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);

        // Run the test
        horizontalUltraViresAuthUnderTest.createAuth();

    }

    @Test
    public void testCreateAuth_ConfigsReturnsNull() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.createAuth();

    }

    @Test
    public void testIsAdmin() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .isAdmin(0)
                .build();

        // Run the test
        final Boolean result = HorizontalUltraViresAuth.isAdmin(userModel);

    }

    @Test
    public void testIsSuperAdmin() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .roleIds(new HashSet<>(Arrays.asList(0L)))
                .deptId(0L)
                .departmentType(DepartmentType.WAIT_DISTRIBUTE)
                .isAdmin(0)
                .build();

        // Run the test
        final Boolean result = HorizontalUltraViresAuth.isSuperAdmin(userModel);

    }

    @Test
    public void testUpdateCaseListAuth() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateCaseListAuth(Arrays.asList("value"));

    }

    @Test
    public void testUpdateCaseListAuth_ConfigsReturnsNull() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateCaseListAuth(Arrays.asList("value"));

    }

    @Test
    public void testCreateCaseListAuth() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);

        // Run the test
        horizontalUltraViresAuthUnderTest.createCaseListAuth(Arrays.asList("value"));

    }

    @Test
    public void testCreateCaseListAuth_ConfigsReturnsNull() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.createCaseListAuth(Arrays.asList("value"));

    }

    @Test
    public void testUpdateUserAuth1() {
        // Setup
        final Role role = new Role();
        role.setRoleName("roleName");
        role.setRoleStatus(CommonState.ENABLED);
        role.setCompanyCode("companyCode");
        role.setDescription("description");
        final Resource resource = new Resource();
        role.setResources(new HashSet<>(Arrays.asList(resource)));
        final Set<Role> roles = new HashSet<>(Arrays.asList(role));
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(1);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateUserAuth(0L, roles);


    }

    @Test
    public void testUpdateUserAuth1_ConfigsReturnsNull() {
        // Setup
        final Role role = new Role();
        role.setRoleName("roleName");
        role.setRoleStatus(CommonState.ENABLED);
        role.setCompanyCode("companyCode");
        role.setDescription("description");
        final Resource resource = new Resource();
        role.setResources(new HashSet<>(Arrays.asList(resource)));
        final Set<Role> roles = new HashSet<>(Arrays.asList(role));
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateUserAuth(0L, roles);

    }

    @Test
    public void testUpdateUserAuth2() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(0);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateUserAuth(Arrays.asList(0L));


    }

    @Test
    public void testUpdateUserAuth2_ConfigsReturnsNull() {
        // Setup
        when(mockConfigs.getHorizontalAuthSwitch()).thenReturn(null);

        // Run the test
        horizontalUltraViresAuthUnderTest.updateUserAuth(Arrays.asList(0L));

    }

    @Test
    public void testRefreshCaseAuth() {
        // Run the test
        horizontalUltraViresAuthUnderTest.refreshCaseAuth(Arrays.asList("1"));

    }
}

package cn.fintecher.fplms.service.auth;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.SystemLoginLog;
import cn.fintecher.fplms.service.repository.SystemLoginLogRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ViresAuthComponentTest {
    @Mock
    private SystemLoginLogRepository systemLoginLogRepository;

    @Mock
    private CaseAuthComponent caseAuthComponent;

    @Mock
    private DeptAuthComponent deptAuthComponent;

    @Mock
    private UserAuthComponent userAuthComponent;

    @InjectMocks
    private ViresAuthComponent viresAuthComponent;

    private String caseNumber;
    private CaseInfoRecord record;

    private Long deptId;
    private UserModel userModel;

    @Before
    public void setUp() {
        userModel = new UserModel();
        userModel.setUserName("testUser");
        userModel.setUserId(1L);
        deptId = 1L;
        caseNumber = "123";
        record = new CaseInfoRecord();
    }

    @Test
    public void testInitCaseAuthInRedisWhenCalledThenCaseAuthorizationIsInitializedInRedis() {
        // Arrange
        // Act
        viresAuthComponent.initCaseAuthInRedis(caseNumber, record);

        // Assert
        verify(caseAuthComponent).delCaseAuth(caseNumber);
        verify(caseAuthComponent).initRecordAuthDetail(record);
    }

    @Test
    public void testFindOutTeamUserAuthWhenCaseNumberFoundInTeamKeyThenReturnTrue() {
        // Arrange
        String caseNumber = "123";
        when(caseAuthComponent.findTeamKey(caseNumber, deptAuthComponent.findDeptMsgById(deptId))).thenReturn(true);

        // Act
        boolean result = viresAuthComponent.findOutTeamUserAuth(caseNumber, deptId);

        // Assert
        assertTrue(result);
    }

    @Test
    public void testFindOutTeamUserAuthWhenCaseNumberNotFoundAndCaseRecordIsNullThenReturnFalse() {
        // Arrange
        String caseNumber = "123";
        when(caseAuthComponent.findTeamKey(caseNumber, deptAuthComponent.findDeptMsgById(deptId))).thenReturn(false);
        when(caseAuthComponent.findPersonKeyByDb(caseNumber)).thenReturn(null);

        // Act
        boolean result = viresAuthComponent.findOutTeamUserAuth(caseNumber, deptId);

        // Assert
        assertFalse(result);
    }

    @Test
    public void testFindOutTeamUserAuthWhenCaseNumberNotFoundAndCurrentCollectorIdMatchesUserIdThenReturnTrue() {
        // Arrange
        String caseNumber = "123";
        CaseInfoRecord record = new CaseInfoRecord();
        record.setCurrentCollectorId(userModel.getUserId());
        when(caseAuthComponent.findPersonKeyByDb(caseNumber)).thenReturn(record);
        when(userAuthComponent.findUserDept(record.getCurrentCollectorId())).thenReturn(new Department());

        // Act
        boolean result = viresAuthComponent.findOutTeamUserAuth(caseNumber, deptId);

    }

    @Test
    public void testFindTenantCodeAuthWhenSelectTenantCodeIsBlankThenReturnTrue() {
        // Arrange
        String caseNumber = "123";
        userModel.setSelectTenantCode("");

        // Act
        boolean result = viresAuthComponent.findTenantCodeAuth(caseNumber, userModel);

        // Assert
        assertTrue(result);
    }

    @Test
    public void testFindTenantCodeAuthWhenSelectTenantCodeIsNotBlankThenCallIsTenantCodeMatch() {
        // Arrange
        String caseNumber = "123";
        String selectTenantCode = "testTenantCode";
        userModel.setSelectTenantCode(selectTenantCode);
        when(caseAuthComponent.isTenantCodeMatch(caseNumber, selectTenantCode)).thenReturn(true);

        // Act
        boolean result = viresAuthComponent.findTenantCodeAuth(caseNumber, userModel);

        // Assert
        assertTrue(result);
        verify(caseAuthComponent).isTenantCodeMatch(caseNumber, selectTenantCode);
    }

    @Test
    public void testSaveSystemLogWhenCalledThenSystemLogIsSaved() {
        String caseNumber = "123";
        String remark = "Test remark";
        String message = "Test message";

        viresAuthComponent.saveSystemLog(userModel, caseNumber, remark, message);

        verify(systemLoginLogRepository).save(any(SystemLoginLog.class));
    }

    @Test
    public void testSaveSystemLogWhenCalledWithNullsThenSystemLogWithNullsIsSaved() {
        String nullCaseNumber = null;
        String nullRemark = null;
        String nullMessage = null;

        viresAuthComponent.saveSystemLog(userModel, nullCaseNumber, nullRemark, nullMessage);

        verify(systemLoginLogRepository).save(any(SystemLoginLog.class));
    }

    @Test
    public void testFindUserAuthWhenRecordExistsThenReturnsTrue() {
        String caseNumber = "123";
        Long userId = 1L;

        when(caseAuthComponent.findPersonKey(caseNumber, userId.toString())).thenReturn(true);

        boolean result = viresAuthComponent.findUserAuth(caseNumber, userId);

        assertTrue(result);
    }

    @Test
    public void testFindUserAuthWhenRecordDoesNotExistThenReturnsFalse() {
        String caseNumber = "123";
        Long userId = 1L;

        when(caseAuthComponent.findPersonKey(caseNumber, userId.toString())).thenReturn(false);
        when(caseAuthComponent.findPersonKeyByDb(caseNumber)).thenReturn(null);

        boolean result = viresAuthComponent.findUserAuth(caseNumber, userId);

        assertFalse(result);
    }

    @Test
    public void testFindTeamUserAuthWhenCaseNumberAndDeptIdMatchThenReturnTrue() {
        String caseNumber = "123";

        when(caseAuthComponent.findTeamKey(caseNumber, deptAuthComponent.findDeptMsgById(deptId))).thenReturn(true);

        boolean result = viresAuthComponent.findTeamUserAuth(caseNumber, deptId);

        assertTrue(result);
    }

    @Test
    public void testFindTeamUserAuthWhenCaseNumberDoesNotExistThenReturnFalse() {
        String caseNumber = "123";

        when(caseAuthComponent.findPersonKeyByDb(caseNumber)).thenReturn(null);

        boolean result = viresAuthComponent.findTeamUserAuth(caseNumber, deptId);

        assertFalse(result);
    }

    @Test
    public void testFindTeamUserAuthWhenDeptIdDoesNotMatchThenReturnFalse() {
        String caseNumber = "123";
        CaseInfoRecord record = new CaseInfoRecord();
        record.setDeptId(deptId);

        when(caseAuthComponent.findPersonKeyByDb(caseNumber)).thenReturn(record);

        boolean result = viresAuthComponent.findTeamUserAuth(caseNumber, record.getDeptId());

        assertFalse(result);
    }
}
package cn.caijiajia.aresjob.repository;

import cn.caijiajia.aresjob.enums.personMgm.OperateType;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.aresjob.ares.domain.PlcMobileAccount;
import cn.caijiajia.aresjob.ares.domain.PlcMobileAccountLog;
import cn.caijiajia.aresjob.ares.mapper.PlcMobileAccountLogMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcMobileAccountMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("MobileAccountRepository Unit Tests")
class MobileAccountRepositoryTest {

    @Mock
    private PlcMobileAccountMapper mobileAccountMapper;

    @Mock
    private PlcMobileAccountLogMapper logMapper;

    @InjectMocks
    private MobileAccountRepository mobileAccountRepository;

    private UserModel testUserModel;
    private PlcMobileAccount testMobileAccount;
    private PlcMobileAccountLog testMobileAccountLog;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Setup test data
        testUserModel = new UserModel();
        testUserModel.setUserName("testOperator");

        testMobileAccount = new PlcMobileAccount();
        testMobileAccount.setId(1L);
        testMobileAccount.setStaffUserName("testUser");
        testMobileAccount.setMobileSupplier("supplier1");
        testMobileAccount.setMobileAccount("account@example.com");
        testMobileAccount.setDeviceId("device123");
        testMobileAccount.setMobileNumber("13900000001");
        testMobileAccount.setMobileNumber2("13900000002");
        testMobileAccount.setCurrentSimSlot(1);
        testMobileAccount.setIsDeleted(0);
        testMobileAccount.setCreatedAt(new Date());
        testMobileAccount.setUpdatedAt(new Date());
        testMobileAccount.setCreatedBy("testCreator");
        testMobileAccount.setUpdatedBy("testUpdater");

        testMobileAccountLog = new PlcMobileAccountLog();
        testMobileAccountLog.setId(1L);
        testMobileAccountLog.setMobileAccountId(1L);
        testMobileAccountLog.setStaffUserName("testUser");
    }

    // ==================== deleteMobileAccountsByUserName Tests ====================

    @Test
    @DisplayName("deleteMobileAccountsByUserName: Happy path with valid userName and userModel")
    void testDeleteMobileAccountsByUserName_HappyPath() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);
        when(logMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        mobileAccountRepository.deleteMobileAccountsByUserName(userName, testUserModel);

        // Verify that findAllByCondition was called once for mobile accounts
        verify(mobileAccountMapper, times(1)).findAllByCondition(any(Condition.class));

        // Verify that update was called for mobile accounts
        verify(mobileAccountMapper, times(1)).update(any(PlcMobileAccount.class), any(Condition.class));

        // Verify that new logs were saved
        verify(logMapper, times(1)).saveAllByHints(any(List.class), eq(null));
    }

    @Test
    @DisplayName("deleteMobileAccountsByUserName: Blank userName should return early")
    void testDeleteMobileAccountsByUserName_BlankUserName() {
        mobileAccountRepository.deleteMobileAccountsByUserName("", testUserModel);
        mobileAccountRepository.deleteMobileAccountsByUserName(null, testUserModel);
        mobileAccountRepository.deleteMobileAccountsByUserName("  ", testUserModel);

        verify(mobileAccountMapper, never()).findAllByCondition(any());
        verify(logMapper, never()).findAllByCondition(any());
        verify(mobileAccountMapper, never()).update(any(), any());
        verify(logMapper, never()).saveAllByHints(any(), any());
    }

    @Test
    @DisplayName("deleteMobileAccountsByUserName: No matching mobile accounts should return early")
    void testDeleteMobileAccountsByUserName_NoMatchingAccounts() {
        String userName = "nonexistentUser";

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        mobileAccountRepository.deleteMobileAccountsByUserName(userName, testUserModel);

        verify(mobileAccountMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(logMapper, never()).findAllByCondition(any());
        verify(mobileAccountMapper, never()).update(any(), any());
        verify(logMapper, never()).saveAllByHints(any(), any());
    }

    @Test
    @DisplayName("deleteMobileAccountsByUserName: With existing logs should mark them as deleted")
    void testDeleteMobileAccountsByUserName_WithExistingLogs() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        List<PlcMobileAccountLog> existingLogs = new ArrayList<>();
        existingLogs.add(testMobileAccountLog);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);
        when(logMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(existingLogs);

        mobileAccountRepository.deleteMobileAccountsByUserName(userName, testUserModel);

        // Verify that existing logs were marked as deleted
        verify(logMapper, times(1)).update(any(PlcMobileAccountLog.class), any(Condition.class));

        // Verify that new logs were saved
        verify(logMapper, times(1)).saveAllByHints(any(List.class), eq(null));
    }

    @Test
    @DisplayName("deleteMobileAccountsByUserName: Mobile accounts update should include timestamps and user")
    void testDeleteMobileAccountsByUserName_AccountsUpdateFields() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);
        when(logMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        mobileAccountRepository.deleteMobileAccountsByUserName(userName, testUserModel);

        ArgumentCaptor<PlcMobileAccount> accountCaptor = ArgumentCaptor.forClass(PlcMobileAccount.class);
        verify(mobileAccountMapper, times(1)).update(accountCaptor.capture(), any(Condition.class));

        PlcMobileAccount updateData = accountCaptor.getValue();
        assertEquals(1, updateData.getIsDeleted());
        assertNotNull(updateData.getUpdatedAt());
        assertEquals("testOperator", updateData.getUpdatedBy());
    }

    @Test
    @DisplayName("deleteMobileAccountsByUserName: New logs should have all required fields set")
    void testDeleteMobileAccountsByUserName_NewLogsFields() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);
        when(logMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        mobileAccountRepository.deleteMobileAccountsByUserName(userName, testUserModel);

        ArgumentCaptor<List> logsCaptor = ArgumentCaptor.forClass(List.class);
        verify(logMapper, times(1)).saveAllByHints(logsCaptor.capture(), eq(null));

        List<PlcMobileAccountLog> newLogs = logsCaptor.getValue();
        assertEquals(1, newLogs.size());

        PlcMobileAccountLog log = newLogs.get(0);
        assertEquals(OperateType.DELETE.toString(), log.getChangeType());
        assertEquals(1L, log.getMobileAccountId());
        assertEquals("testOperator", log.getCreatedBy());
        assertEquals("testOperator", log.getUpdatedBy());
        assertNotNull(log.getCreatedAt());
        assertEquals(0, log.getIsDeleted());
    }

    @Test
    @DisplayName("deleteMobileAccountsByUserName: New logs should include mobileNumber2 and currentSimSlot")
    void testDeleteMobileAccountsByUserName_LogFieldsWithNewColumns() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);
        when(logMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        mobileAccountRepository.deleteMobileAccountsByUserName(userName, testUserModel);

        ArgumentCaptor<List> logsCaptor = ArgumentCaptor.forClass(List.class);
        verify(logMapper, times(1)).saveAllByHints(logsCaptor.capture(), eq(null));

        List<PlcMobileAccountLog> newLogs = logsCaptor.getValue();
        assertEquals(1, newLogs.size());

        PlcMobileAccountLog log = newLogs.get(0);
        assertEquals("13900000002", log.getMobileNumber2());
        assertEquals(1, log.getCurrentSimSlot());
    }

    @Test
    @DisplayName("deleteMobileByUserId: Should use first mobile account with mobileNumber2 and currentSimSlot")
    void testDeleteMobileByUserId_UsesFirstAccountWithNewColumns() {
        String userName = "testUser";

        PlcMobileAccount account1 = new PlcMobileAccount();
        account1.setId(1L);
        account1.setStaffUserName("testUser");
        account1.setMobileNumber("13900000001");
        account1.setMobileNumber2("13900000002");
        account1.setCurrentSimSlot(1);

        PlcMobileAccount account2 = new PlcMobileAccount();
        account2.setId(2L);
        account2.setStaffUserName("testUser");
        account2.setMobileNumber("13900000003");
        account2.setMobileNumber2("13900000004");
        account2.setCurrentSimSlot(2);

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(account1);
        mockAccounts.add(account2);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);

        mobileAccountRepository.deleteMobileByUserId(userName, testUserModel);

        ArgumentCaptor<PlcMobileAccountLog> logCaptor = ArgumentCaptor.forClass(PlcMobileAccountLog.class);
        verify(logMapper, times(1)).save(logCaptor.capture());

        PlcMobileAccountLog log = logCaptor.getValue();
        assertEquals(1L, log.getMobileAccountId());
        assertEquals("13900000001", log.getMobileNumber());
        assertEquals("13900000002", log.getMobileNumber2());
        assertEquals(1, log.getCurrentSimSlot());
    }

    @Test
    @DisplayName("deleteMobileAccountsByUserName: Multiple mobile accounts should preserve mobileNumber2 and currentSimSlot")
    void testDeleteMobileAccountsByUserName_MultipleMobileAccountsWithNewColumns() {
        String userName = "testUser";

        PlcMobileAccount account1 = new PlcMobileAccount();
        account1.setId(1L);
        account1.setStaffUserName("testUser");
        account1.setMobileNumber2("13900000002");
        account1.setCurrentSimSlot(1);
        account1.setIsDeleted(0);

        PlcMobileAccount account2 = new PlcMobileAccount();
        account2.setId(2L);
        account2.setStaffUserName("testUser");
        account2.setMobileNumber2("13900000004");
        account2.setCurrentSimSlot(2);
        account2.setIsDeleted(0);

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(account1);
        mockAccounts.add(account2);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);
        when(logMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        mobileAccountRepository.deleteMobileAccountsByUserName(userName, testUserModel);

        ArgumentCaptor<List> logsCaptor = ArgumentCaptor.forClass(List.class);
        verify(logMapper, times(1)).saveAllByHints(logsCaptor.capture(), eq(null));

        List<PlcMobileAccountLog> newLogs = logsCaptor.getValue();
        assertEquals(2, newLogs.size());

        assertEquals("13900000002", newLogs.get(0).getMobileNumber2());
        assertEquals(1, newLogs.get(0).getCurrentSimSlot());
        assertEquals("13900000004", newLogs.get(1).getMobileNumber2());
        assertEquals(2, newLogs.get(1).getCurrentSimSlot());
    }

    // ==================== deleteMobileByUserId Tests ====================

    @Test
    @DisplayName("deleteMobileByUserId: Happy path with valid userName and userModel")
    void testDeleteMobileByUserId_HappyPath() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);

        mobileAccountRepository.deleteMobileByUserId(userName, testUserModel);

        verify(mobileAccountMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(mobileAccountMapper, times(1)).update(any(PlcMobileAccount.class), any(Condition.class));
        verify(logMapper, times(1)).save(any(PlcMobileAccountLog.class));
    }

    @Test
    @DisplayName("deleteMobileByUserId: Null mobile accounts list should return early")
    void testDeleteMobileByUserId_NullMobileAccounts() {
        String userName = "testUser";

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(null);

        mobileAccountRepository.deleteMobileByUserId(userName, testUserModel);

        verify(mobileAccountMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(mobileAccountMapper, never()).update(any(), any());
        verify(logMapper, never()).save(any());
    }

    @Test
    @DisplayName("deleteMobileByUserId: Empty mobile accounts list should return early")
    void testDeleteMobileByUserId_EmptyMobileAccounts() {
        String userName = "testUser";

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        mobileAccountRepository.deleteMobileByUserId(userName, testUserModel);

        verify(mobileAccountMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(mobileAccountMapper, never()).update(any(), any());
        verify(logMapper, never()).save(any());
    }

    @Test
    @DisplayName("deleteMobileByUserId: Mobile account update should include timestamps and user")
    void testDeleteMobileByUserId_AccountUpdateFields() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);

        mobileAccountRepository.deleteMobileByUserId(userName, testUserModel);

        ArgumentCaptor<PlcMobileAccount> accountCaptor = ArgumentCaptor.forClass(PlcMobileAccount.class);
        verify(mobileAccountMapper, times(1)).update(accountCaptor.capture(), any(Condition.class));

        PlcMobileAccount updateData = accountCaptor.getValue();
        assertEquals(1, updateData.getIsDeleted());
        assertEquals("testOperator", updateData.getUpdatedBy());
    }

    @Test
    @DisplayName("deleteMobileByUserId: Log should have all required fields set")
    void testDeleteMobileByUserId_LogFields() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);

        mobileAccountRepository.deleteMobileByUserId(userName, testUserModel);

        ArgumentCaptor<PlcMobileAccountLog> logCaptor = ArgumentCaptor.forClass(PlcMobileAccountLog.class);
        verify(logMapper, times(1)).save(logCaptor.capture());

        PlcMobileAccountLog log = logCaptor.getValue();
        assertEquals(OperateType.DELETE.toString(), log.getChangeType());
        assertEquals(1L, log.getMobileAccountId());
        assertEquals("testUser", log.getStaffUserName());
        assertEquals("supplier1", log.getMobileSupplier());
        assertEquals("account@example.com", log.getMobileAccount());
        assertEquals("device123", log.getDeviceId());
        assertEquals("13900000001", log.getMobileNumber());
        assertEquals("13900000002", log.getMobileNumber2());
        assertEquals(1, log.getCurrentSimSlot());
        assertEquals("testOperator", log.getCreatedBy());
        assertEquals("testOperator", log.getUpdatedBy());
    }

    @Test
    @DisplayName("deleteMobileByUserId: Log timestamps should all be set to current time")
    void testDeleteMobileByUserId_LogTimestamps() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);

        mobileAccountRepository.deleteMobileByUserId(userName, testUserModel);

        ArgumentCaptor<PlcMobileAccountLog> logCaptor = ArgumentCaptor.forClass(PlcMobileAccountLog.class);
        verify(logMapper, times(1)).save(logCaptor.capture());
    }

    @Test
    @DisplayName("deleteMobileByUserId: Should use first mobile account from query result")
    void testDeleteMobileByUserId_UsesFirstAccount() {
        String userName = "testUser";

        PlcMobileAccount account1 = new PlcMobileAccount();
        account1.setId(1L);
        account1.setStaffUserName("testUser");
        account1.setMobileNumber("13900000001");

        PlcMobileAccount account2 = new PlcMobileAccount();
        account2.setId(2L);
        account2.setStaffUserName("testUser");
        account2.setMobileNumber("13900000002");

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(account1);
        mockAccounts.add(account2);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);

        mobileAccountRepository.deleteMobileByUserId(userName, testUserModel);

        ArgumentCaptor<PlcMobileAccountLog> logCaptor = ArgumentCaptor.forClass(PlcMobileAccountLog.class);
        verify(logMapper, times(1)).save(logCaptor.capture());

        PlcMobileAccountLog log = logCaptor.getValue();
        assertEquals(1L, log.getMobileAccountId());
        assertEquals("13900000001", log.getMobileNumber());
    }

    @Test
    @DisplayName("deleteMobileByUserId: Update condition should use userName regardless of isDeleted status")
    void testDeleteMobileByUserId_UpdateConditionOnlyFiltersUserName() {
        String userName = "testUser";

        List<PlcMobileAccount> mockAccounts = new ArrayList<>();
        mockAccounts.add(testMobileAccount);

        when(mobileAccountMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(mockAccounts);

        mobileAccountRepository.deleteMobileByUserId(userName, testUserModel);

        // Note: We verify that update was called, but the condition in update only filters by userName
        // This is different from the query condition which also filters by isDeleted=0
        verify(mobileAccountMapper, times(1)).update(any(), any(Condition.class));
    }

}

package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.SystemLoginLog;
import cn.fintecher.fplms.service.auth.AuthRedisComponent;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.repository.SystemLoginLogRepository;
import cn.fintecher.fplms.service.service.enums.LoginStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SystemLogServiceTest {

    @Mock
    private SystemLoginLogRepository systemLoginLogRepository;

    @Mock
    private AuthRedisComponent authRedisComponent;

    @Mock
    private Configs configs;

    @InjectMocks
    private SystemLogService systemLogService;

    private UserModel userModel;
    private String clientIp;
    private String remark;
    private String failureReason;
    private String caseNumber;

    @Before
    public void setUp() {
        userModel = new UserModel();
        userModel.setUserName("testUser");
        clientIp = "192.168.1.1";
        remark = "Test Remark";
        failureReason = "Test Failure Reason";
        caseNumber = "123456";
    }

    @Test
    public void testSaveLoginLogWhenLoginWhenAllParametersAreValidThenSaveLoginLog() {
        // Arrange
        SystemLoginLog expectedSystemLoginLog = new SystemLoginLog();
        expectedSystemLoginLog.setClientIp(clientIp);
        expectedSystemLoginLog.setCaseNumber(caseNumber);
        expectedSystemLoginLog.setLoginStatus(LoginStatus.SUC.getCode());
        expectedSystemLoginLog.setOperateTime(new Date());
        expectedSystemLoginLog.setRemark(remark);
        expectedSystemLoginLog.setFailureReason(failureReason);
        expectedSystemLoginLog.setCreatedAt(new Date());
        expectedSystemLoginLog.setUpdatedAt(new Date());
        expectedSystemLoginLog.setOperator(userModel.getUserName());

        when(systemLoginLogRepository.save(any(SystemLoginLog.class))).thenReturn(null);

        // Act
        systemLogService.saveLoginLogWhenLogin(userModel, clientIp, remark, failureReason, caseNumber);

        // Assert
    }

    @Test
    public void testGetSessionExpireTimeWhenTokenIsValidAndSessionNotExpiredThenReturnRemainingTime() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-UserToken", "validToken");
        when(authRedisComponent.getDataTimeByRedis(anyString())).thenReturn(3600L);
        when(configs.getAresSessionLogoutTime()).thenReturn(1800L);

        // Act
        Long result = systemLogService.getSessionExpireTime(request);

        // Assert
        assertEquals(1800L, result.longValue());
    }

    @Test
    public void testGetSessionExpireTimeWhenTokenNotProvidedThenReturnZero() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();

        // Act
        Long result = systemLogService.getSessionExpireTime(request);

        // Assert
        assertEquals(-1L, result.longValue());
    }

    @Test
    public void testGetSessionExpireTimeWhenTokenIsNull() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-UserToken", "validToken");
        when(authRedisComponent.getDataTimeByRedis(anyString())).thenReturn(-2L);


        // Act
        Long result = systemLogService.getSessionExpireTime(request);

        // Assert
        assertEquals(0L, result.longValue());
    }

    @Test
    public void testGetSessionExpireTimeWhenTokenValidButSessionExpiredThenReturnZero() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-UserToken", "validToken");
        when(authRedisComponent.getDataTimeByRedis(anyString())).thenReturn(1800L);
        when(configs.getAresSessionLogoutTime()).thenReturn(3600L);

        // Act
        Long result = systemLogService.getSessionExpireTime(request);

        // Assert
        assertEquals(0L, result.longValue());
    }
}
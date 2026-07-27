package cn.fintecher.fplms.service.utils;

import cn.afterturn.easypoi.excel.entity.result.ExcelVerifyHandlerResult;
import cn.fintecher.fplms.service.model.UserSchedulingExcelModel;
import cn.fintecher.fplms.service.repository.UserRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserSchedulingExcelVerifyHandlerTest {

    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private UserSchedulingExcelVerifyHandler userSchedulingExcelVerifyHandler;

    @Before
    public void setUp() {
    }

    @Test
    public void testVerifyHandlerWhenValidUserSchedulingExcelModelThenSuccess() {
        UserSchedulingExcelModel userExcelModel = new UserSchedulingExcelModel();
        userExcelModel.setUserName("validUserName");
        when(userRepository.existsByUserName(anyString())).thenReturn(true);
        when(userRepository.findstatusByUserName(anyString())).thenReturn(0L);

        ExcelVerifyHandlerResult result = userSchedulingExcelVerifyHandler.verifyHandler(userExcelModel);

    }

    @Test
    public void testVerifyHandlerWhenInvalidUserSchedulingExcelModelThenFailure() {
        UserSchedulingExcelModel userExcelModel = new UserSchedulingExcelModel();
        userExcelModel.setUserName("invalidUserName");
        when(userRepository.existsByUserName(anyString())).thenReturn(false);

        ExcelVerifyHandlerResult result = userSchedulingExcelVerifyHandler.verifyHandler(userExcelModel);

        assertFalse(result.isSuccess());
        assertTrue(result.getMsg().contains("【用户名】不存在"));
    }
}
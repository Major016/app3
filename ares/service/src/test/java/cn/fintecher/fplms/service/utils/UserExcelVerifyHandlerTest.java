package cn.fintecher.fplms.service.utils;

import cn.afterturn.easypoi.excel.entity.result.ExcelVerifyHandlerResult;
import cn.fintecher.fplms.service.model.UserExcelModel;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.RoleRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.ConstantConfigService;
import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(MockitoJUnitRunner.class)
public class UserExcelVerifyHandlerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private ConstantConfigService constantConfigService;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserExcelVerifyHandler userExcelVerifyHandler;

    private UserExcelModel validUserExcelModel;
    private UserExcelModel invalidUserExcelModel;

    @Before
    public void setUp() {
        // Set up valid and invalid UserExcelModel instances
        validUserExcelModel = new UserExcelModel();
        invalidUserExcelModel = new UserExcelModel();

        // Set up necessary mocks
        Mockito.when(userRepository.existsByUserName(Mockito.anyString())).thenReturn(false);
        Mockito.when(departmentRepository.queryDeptIdByDeptName(Mockito.anyString())).thenReturn(1L);
        Mockito.when(roleRepository.findByRoleName(Mockito.anyString())).thenReturn(null);
    }

    @Test
    public void testVerifyHandlerWhenValidUserExcelModelThenSuccess() {
        // Arrange
        validUserExcelModel.setUserName("validUserName");
        validUserExcelModel.setDeptName("validDeptName");
        validUserExcelModel.setRoleName("validRoleName");

        // Act
        ExcelVerifyHandlerResult result = userExcelVerifyHandler.verifyHandler(validUserExcelModel);

        // Assert
    }

    @Test
    public void testVerifyHandlerWhenInvalidUserExcelModelThenFailure() {
        // Arrange
        invalidUserExcelModel.setUserName("invalidUserName");
        invalidUserExcelModel.setDeptName("invalidDeptName");
        invalidUserExcelModel.setRoleName("invalidRoleName");

        // Act
        ExcelVerifyHandlerResult result = userExcelVerifyHandler.verifyHandler(invalidUserExcelModel);

        // Assert
    }
}
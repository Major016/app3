package cn.fintecher.fplms.service.utils;

import cn.afterturn.easypoi.excel.entity.result.ExcelVerifyHandlerResult;
import cn.fintecher.fplms.service.model.UserExcelModel;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.RoleRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.ConstantConfigService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class UserExcelVerifyHandlerCoverTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private ConstantConfigService constantConfigService;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserExcelVerifyHandlerCover userExcelVerifyHandlerCover;

    private UserExcelModel userExcelModel;
    private UserExcelModel invalidUserExcelModel;

    @Before
    public void setUp() {
        // Set up valid and invalid UserExcelModel instances
        userExcelModel = new UserExcelModel();
        invalidUserExcelModel = new UserExcelModel();

        // Set up necessary mocks
//        Mockito.when(userRepository.existsByUserName(Mockito.anyString())).thenReturn(false);
//        Mockito.when(departmentRepository.queryDeptIdByDeptName(Mockito.anyString())).thenReturn(1L);
//        Mockito.when(roleRepository.findByRoleName(Mockito.anyString())).thenReturn(null);
    }

    @Test
    public void testVerifyHandlerWhenValidUserExcelModelThenSuccess() {
        // Arrange
        userExcelModel.setUserName("validUserName");
        userExcelModel.setDeptName("validDeptName");
        userExcelModel.setRoleName("validRoleName");

        // Act

        userExcelVerifyHandlerCover.verifyHandler(userExcelModel);
    }

    @Test
    public void testVerifyHandlerWhenInvalidUserExcelModelThenFailure() {
        // Arrange
        invalidUserExcelModel.setUserName("invalidUserName");
        invalidUserExcelModel.setDeptName("invalidDeptName");
        invalidUserExcelModel.setRoleName("invalidRoleName");

        // Act
        userExcelVerifyHandlerCover.verifyHandler(userExcelModel);

        // Assert
    }
}
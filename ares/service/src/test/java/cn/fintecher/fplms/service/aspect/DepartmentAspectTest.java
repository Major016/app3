package cn.fintecher.fplms.service.aspect;

import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class DepartmentAspectTest {

    @Mock
    private HorizontalUltraViresAuth mockHorizontalUltraViresAuth;

    @InjectMocks
    private DepartmentAspect departmentAspectUnderTest;

    @Test
    public void testSaveAllDepartmentAspect() {
        departmentAspectUnderTest.saveAllDepartmentAspect();
    }

    @Test
    public void testDoAfter() {
        // Setup
        // Run the test
        departmentAspectUnderTest.doAfter();

    }
}

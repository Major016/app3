package cn.fintecher.fplms.service.resource;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.DepartmentModel;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DepartmentResourceTest {

    @Mock
    private DepartmentRepository mockDepartmentRepository;

    @InjectMocks
    private DepartmentResource departmentResourceUnderTest;

    @Test
    public void testGetDepartmentById() {
        // Setup
        final DepartmentModel expectedResult = new DepartmentModel();
        expectedResult.setId(0L);
        expectedResult.setDeptName("deptName");
        expectedResult.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        expectedResult.setDeptCode("deptCode");
        expectedResult.setDeptStatus(CommonState.ENABLED);

        // Configure DepartmentRepository.findById(...).
        final Department department1 = new Department();
        department1.setId(0L);
        department1.setDeptName("deptName");
        department1.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department1.setDeptCode("deptCode");
        department1.setDeptStatus(CommonState.ENABLED);
        final Optional<Department> department = Optional.of(department1);
        when(mockDepartmentRepository.findById(0L)).thenReturn(department);

        // Run the test
        final DepartmentModel result = departmentResourceUnderTest.getDepartmentById(0L);

    }

}

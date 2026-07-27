package cn.fintecher.fplms.service.auth;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.QDepartment;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DeptAuthComponentTest {

    @Mock
    private AuthRedisComponent authRedisComponent;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DeptAuthComponent deptAuthComponent;

    private Department department;

    @Before
    public void setUp() {
        department = new Department();
        department.setId(1L);
        department.setDeptCode("0000");
        department.setDeptStatus(CommonState.ENABLED);
        department.setDeptType(DepartmentType.TEL);
    }

    @Test
    public void testDelDeptRedisWhenCalledThenKeyIsDeleted() {
        // Arrange
        Long deptId = 1L;
        String expectedKey = "ares.hor.auth.dept-" + deptId;

        // Act
        deptAuthComponent.delDeptRedis(deptId);

        // Assert
        verify(authRedisComponent).deleteKey(expectedKey);
    }

    @Test
    public void testInitAllDeptAuthWhenGivenListOfDepartmentsThenCallsSetDataToRedisForEachDepartment() {
        // Arrange
        Department department1 = new Department();
        department1.setId(1L);
        Department department2 = new Department();
        department2.setId(2L);
        List<Department> departments = Arrays.asList(department1, department2);

        // Act
        deptAuthComponent.initAllDeptAuth(departments);

        // Assert
        verify(authRedisComponent, times(departments.size())).setDataToRedis(anyString(), anyString());
    }

    @Test
    public void testInitAllDeptAuthWhenGivenEmptyListThenDoesNotCallSetDataToRedis() {
        // Arrange
        List<Department> departments = Collections.emptyList();

        // Act
        deptAuthComponent.initAllDeptAuth(departments);

        // Assert
        verify(authRedisComponent, never()).setDataToRedis(anyString(), anyString());
    }

    @Test
    public void testFindDeptMsgByIdFromCache() {
        // Arrange
        Long deptId = 1L;
        String expectedKey = "ares.hor.auth.dept-" + deptId;
        String expectedValue = "DeptMsg";
        when(authRedisComponent.getValue(expectedKey)).thenReturn(expectedValue);

        // Act
        String result = deptAuthComponent.findDeptMsgById(deptId);

        // Assert
        verify(authRedisComponent).getValue(expectedKey);
        assertEquals(expectedValue, result);
    }

    @Test
    public void testFindDeptMsgByIdFromDatabase() {
        // Arrange
        Long deptId = 1L;
        String expectedKey = "ares.hor.auth.dept-" + deptId;
        Department department = new Department();
        department.setId(deptId);
        when(departmentRepository.findOne(QDepartment.department.id.eq(deptId))).thenReturn(Optional.of(department));

        // Act
        String result = deptAuthComponent.findDeptMsgById(deptId);

        // Assert
        verify(departmentRepository).findOne(QDepartment.department.id.eq(deptId));
        assertEquals(deptId.toString(), result);
    }

    @Test
    public void testFindDeptMsgByIdNotFound() {
        // Arrange
        Long deptId = 1L;
        String expectedKey = "ares.hor.auth.dept-" + deptId;
        when(departmentRepository.findOne(QDepartment.department.id.eq(deptId))).thenReturn(Optional.empty());

        // Act
        String result = deptAuthComponent.findDeptMsgById(deptId);

        // Assert
        verify(departmentRepository).findOne(QDepartment.department.id.eq(deptId));
        assertEquals("1", result);
    }

    @Test
    public void testFindDeptMsgByIdWhenRedisHasKeyThenReturnMessage() {
        // Arrange
        Long deptId = 1L;
        String expectedMessage = "Expected Message";
        when(authRedisComponent.getValue(anyString())).thenReturn(expectedMessage);

        // Act
        String actualMessage = deptAuthComponent.findDeptMsgById(deptId);

        // Assert
        assertEquals(expectedMessage, actualMessage);
    }

    @Test
    public void testFindDeptMsgByIdWhenRedisHasNoKeyThenReturnMessageFromDb() {
        // Arrange
        Long deptId = 1L;
        String expectedMessage = "Expected Message";
        when(departmentRepository.findOne(QDepartment.department.id.eq(deptId))).thenReturn(Optional.empty());
        expectedMessage = deptAuthComponent.findDeptMsg(department) == null ? expectedMessage : deptAuthComponent.findDeptMsg(department);

        // Act
        String actualMessage = deptAuthComponent.findDeptMsgById(deptId);

        // Assert
        assertEquals(expectedMessage, actualMessage);
    }

    @Test
    public void testFindDeptMsgByIdWhenNoDeptThenReturnTopDeptMsg() {
        // Arrange
        Long deptId = 1L;
        when(departmentRepository.findOne(QDepartment.department.id.eq(deptId))).thenReturn(Optional.empty());
        String expectedMessage = deptAuthComponent.topDeptMsg();

        // Act
        String actualMessage = deptAuthComponent.findDeptMsgById(deptId);

        // Assert
        assertEquals(expectedMessage, actualMessage);
    }
}
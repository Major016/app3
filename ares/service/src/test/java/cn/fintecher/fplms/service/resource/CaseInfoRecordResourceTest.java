package cn.fintecher.fplms.service.resource;

import cn.fintecher.fplms.service.model.request.ModifyUserRequestBase;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CaseInfoRecordResourceTest {

    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private DepartmentRepository mockDepartmentRepository;

    private CaseInfoRecordResource caseInfoRecordResourceUnderTest;

    @Before
    public void setUp() throws Exception {
        caseInfoRecordResourceUnderTest = new CaseInfoRecordResource();
        caseInfoRecordResourceUnderTest.caseInfoRecordRepository = mockCaseInfoRecordRepository;
        caseInfoRecordResourceUnderTest.departmentRepository = mockDepartmentRepository;
    }

    @Test
    public void testExistCaseInfoByUserId() {
        // Setup
        when(mockCaseInfoRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Run the test
        final Boolean result = caseInfoRecordResourceUnderTest.existCaseInfoByUserId(0L);


    }

    @Test
    public void testExistCaseInfoByUserId_CaseInfoRecordRepositoryReturnsTrue() {
        // Setup
        when(mockCaseInfoRecordRepository.exists(any(Predicate.class))).thenReturn(true);

        // Run the test
        final Boolean result = caseInfoRecordResourceUnderTest.existCaseInfoByUserId(0L);


    }

    @Test
    public void testExistCaseInfoByDeptId() {
        // Setup
        when(mockCaseInfoRecordRepository.exists(any(Predicate.class))).thenReturn(false);

        // Run the test
        final Boolean result = caseInfoRecordResourceUnderTest.existCaseInfoByDeptId(0L);

    }

    @Test
    public void testExistCaseInfoByDeptId_CaseInfoRecordRepositoryReturnsTrue() {
        // Setup
        when(mockCaseInfoRecordRepository.exists(any(Predicate.class))).thenReturn(true);

        // Run the test
        final Boolean result = caseInfoRecordResourceUnderTest.existCaseInfoByDeptId(0L);


    }

    @Test
    public void testUpdateCaseInfoRecordDept() {
        // Setup
        final ModifyUserRequestBase modifyUserRequest = new ModifyUserRequestBase();
        modifyUserRequest.setDeptId(0L);
        modifyUserRequest.setId(0L);

        // Run the test
        caseInfoRecordResourceUnderTest.updateCaseInfoRecordDept(modifyUserRequest);

    }
}

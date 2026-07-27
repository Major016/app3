package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.OutSourceCompany;
import cn.fintecher.fplms.service.model.request.OutSourceCompanyRequest;
import cn.fintecher.fplms.service.model.response.OutSourceCompanyResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.OutSourceBatchRecordTempRepository;
import cn.fintecher.fplms.service.repository.OutSourceCompanyRepository;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class OutSourceCompanyServiceTest {

    @Mock
    private OutSourceCompanyRepository mockOutSourceCompanyRepository;
    @Mock
    private CaseInfoRecordRepository mockCaseInfoRecordRepository;
    @Mock
    private OutSourceBatchRecordTempRepository mockOutSourceBatchRecordTempRepository;
    @Mock
    private DepartmentRepository mockDepartmentRepository;

    @InjectMocks
    private OutSourceCompanyService outSourceCompanyServiceUnderTest;

    @Test
    public void testSaveOutSourceCompany() {
        // Setup
        final OutSourceCompanyRequest outSourceCompanyRequest = new OutSourceCompanyRequest();
        outSourceCompanyRequest.setId(0L);
        outSourceCompanyRequest.setCompanyName("companyName");
        outSourceCompanyRequest.setCompanyCode("companyCode");
        outSourceCompanyRequest.setDeptIdList(Arrays.asList(0L));
        outSourceCompanyRequest.setCompanyStatus(CommonState.ENABLED);

        final UserModel userModel = UserModel.builder()
                .userName("realName")
                .realName("realName")
                .userId(0L)
                .build();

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
        outSourceCompanyServiceUnderTest.saveOutSourceCompany(outSourceCompanyRequest, userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testSaveOutSourceCompany_DepartmentRepositoryReturnsAbsent() {
        // Setup
        final OutSourceCompanyRequest outSourceCompanyRequest = new OutSourceCompanyRequest();
        outSourceCompanyRequest.setId(0L);
        outSourceCompanyRequest.setCompanyName("companyName");
        outSourceCompanyRequest.setCompanyCode("companyCode");
        outSourceCompanyRequest.setDeptIdList(Arrays.asList(0L));
        outSourceCompanyRequest.setCompanyStatus(CommonState.ENABLED);

        final UserModel userModel = UserModel.builder()
                .userName("realName")
                .realName("realName")
                .userId(0L)
                .build();
        when(mockDepartmentRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        outSourceCompanyServiceUnderTest.saveOutSourceCompany(outSourceCompanyRequest, userModel);
    }



    @Test(expected = CjjClientException.class)
    public void testUpdatedOutSourceCompany_OutSourceCompanyRepositoryFindByIdReturnsAbsent() {
        // Setup
        final OutSourceCompanyRequest outSourceCompanyRequest = new OutSourceCompanyRequest();
        outSourceCompanyRequest.setId(0L);
        outSourceCompanyRequest.setCompanyName("companyName");
        outSourceCompanyRequest.setCompanyCode("companyCode");
        outSourceCompanyRequest.setDeptIdList(Arrays.asList(0L));
        outSourceCompanyRequest.setCompanyStatus(CommonState.ENABLED);

        final UserModel userModel = UserModel.builder()
                .userName("realName")
                .realName("realName")
                .userId(0L)
                .build();
        when(mockOutSourceCompanyRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        outSourceCompanyServiceUnderTest.updatedOutSourceCompany(outSourceCompanyRequest, userModel);
    }

    @Test(expected = CjjClientException.class)
    public void testUpdatedOutSourceCompany_DepartmentRepositoryReturnsAbsent() {
        // Setup
        final OutSourceCompanyRequest outSourceCompanyRequest = new OutSourceCompanyRequest();
        outSourceCompanyRequest.setId(0L);
        outSourceCompanyRequest.setCompanyName("companyName");
        outSourceCompanyRequest.setCompanyCode("companyCode");
        outSourceCompanyRequest.setDeptIdList(Arrays.asList(0L));
        outSourceCompanyRequest.setCompanyStatus(CommonState.ENABLED);

        final UserModel userModel = UserModel.builder()
                .userName("realName")
                .realName("realName")
                .userId(0L)
                .build();

        // Configure OutSourceCompanyRepository.findById(...).
        final OutSourceCompany outSourceCompany1 = new OutSourceCompany();
        outSourceCompany1.setId(0L);
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptCode("deptCode");
        outSourceCompany1.setDepartments(Arrays.asList(department));
        outSourceCompany1.setCompanyStatus(CommonState.ENABLED);
        outSourceCompany1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setCreatedId(0L);
        outSourceCompany1.setCreatedRealName("realName");
        outSourceCompany1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setUpdatedId(0L);
        outSourceCompany1.setUpdatedRealName("realName");
        outSourceCompany1.setArchive(0);
        final Optional<OutSourceCompany> outSourceCompany = Optional.of(outSourceCompany1);
        when(mockOutSourceCompanyRepository.findById(0L)).thenReturn(outSourceCompany);

        when(mockDepartmentRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        outSourceCompanyServiceUnderTest.updatedOutSourceCompany(outSourceCompanyRequest, userModel);
    }

    @Test
    public void testUpdatedOutSourceCompany_CaseInfoRecordRepositoryFindAllReturnsNoItems() {
        // Setup
        final OutSourceCompanyRequest outSourceCompanyRequest = new OutSourceCompanyRequest();
        outSourceCompanyRequest.setId(0L);
        outSourceCompanyRequest.setCompanyName("companyName");
        outSourceCompanyRequest.setCompanyCode("companyCode");
        outSourceCompanyRequest.setDeptIdList(Arrays.asList(0L));
        outSourceCompanyRequest.setCompanyStatus(CommonState.ENABLED);

        final UserModel userModel = UserModel.builder()
                .userName("realName")
                .realName("realName")
                .userId(0L)
                .build();

        // Configure OutSourceCompanyRepository.findById(...).
        final OutSourceCompany outSourceCompany1 = new OutSourceCompany();
        outSourceCompany1.setId(0L);
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptCode("deptCode");
        outSourceCompany1.setDepartments(Arrays.asList(department));
        outSourceCompany1.setCompanyStatus(CommonState.ENABLED);
        outSourceCompany1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setCreatedId(0L);
        outSourceCompany1.setCreatedRealName("realName");
        outSourceCompany1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setUpdatedId(0L);
        outSourceCompany1.setUpdatedRealName("realName");
        outSourceCompany1.setArchive(0);
        final Optional<OutSourceCompany> outSourceCompany = Optional.of(outSourceCompany1);
        when(mockOutSourceCompanyRepository.findById(0L)).thenReturn(outSourceCompany);

        // Configure DepartmentRepository.findById(...).
        final Department department2 = new Department();
        department2.setId(0L);
        department2.setDeptName("deptName");
        department2.setDeptType(DepartmentType.WAIT_DISTRIBUTE);
        department2.setDeptCode("deptCode");
        department2.setDeptStatus(CommonState.ENABLED);
        final Optional<Department> department1 = Optional.of(department2);
        when(mockDepartmentRepository.findById(0L)).thenReturn(department1);

//        when(mockCaseInfoRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());
//        when(mockCaseInfoRecordRepository.exists(new BooleanBuilder(null))).thenReturn(false);
//        when(mockOutSourceBatchRecordTempRepository.exists(new BooleanBuilder(null))).thenReturn(false);

        // Run the test
        outSourceCompanyServiceUnderTest.updatedOutSourceCompany(outSourceCompanyRequest, userModel);


    }





    @Test
    public void testDeleteCompany_CaseInfoRecordRepositoryReturnsNoItems() {
        // Setup
        final OutSourceCompanyRequest outSourceCompanyRequest = new OutSourceCompanyRequest();
        outSourceCompanyRequest.setId(0L);
        outSourceCompanyRequest.setCompanyName("companyName");
        outSourceCompanyRequest.setCompanyCode("companyCode");
        outSourceCompanyRequest.setDeptIdList(Arrays.asList(0L));
        outSourceCompanyRequest.setCompanyStatus(CommonState.ENABLED);

        final UserModel userModel = UserModel.builder()
                .userName("realName")
                .realName("realName")
                .userId(0L)
                .build();

        // Configure OutSourceCompanyRepository.findById(...).
        final OutSourceCompany outSourceCompany1 = new OutSourceCompany();
        outSourceCompany1.setId(0L);
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptCode("deptCode");
        outSourceCompany1.setDepartments(Arrays.asList(department));
        outSourceCompany1.setCompanyStatus(CommonState.ENABLED);
        outSourceCompany1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setCreatedId(0L);
        outSourceCompany1.setCreatedRealName("realName");
        outSourceCompany1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setUpdatedId(0L);
        outSourceCompany1.setUpdatedRealName("realName");
        outSourceCompany1.setArchive(0);
        final Optional<OutSourceCompany> outSourceCompany = Optional.of(outSourceCompany1);
        when(mockOutSourceCompanyRepository.findById(0L)).thenReturn(outSourceCompany);

//        when(mockOutSourceBatchRecordTempRepository.findAll(new BooleanBuilder(null)))
//                .thenReturn(Collections.emptyList());
//        when(mockCaseInfoRecordRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        outSourceCompanyServiceUnderTest.deleteCompany(outSourceCompanyRequest, userModel);


    }

    @Test
    public void testViewCompanyDetail() {
        // Setup
        final OutSourceCompany expectedResult = new OutSourceCompany();
        expectedResult.setId(0L);
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptCode("deptCode");
        expectedResult.setDepartments(Arrays.asList(department));
        expectedResult.setCompanyStatus(CommonState.ENABLED);
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCreatedId(0L);
        expectedResult.setCreatedRealName("realName");
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedId(0L);
        expectedResult.setUpdatedRealName("realName");
        expectedResult.setArchive(0);

        // Configure OutSourceCompanyRepository.findById(...).
        final OutSourceCompany outSourceCompany1 = new OutSourceCompany();
        outSourceCompany1.setId(0L);
        final Department department1 = new Department();
        department1.setId(0L);
        department1.setDeptName("deptName");
        department1.setDeptCode("deptCode");
        outSourceCompany1.setDepartments(Arrays.asList(department1));
        outSourceCompany1.setCompanyStatus(CommonState.ENABLED);
        outSourceCompany1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setCreatedId(0L);
        outSourceCompany1.setCreatedRealName("realName");
        outSourceCompany1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setUpdatedId(0L);
        outSourceCompany1.setUpdatedRealName("realName");
        outSourceCompany1.setArchive(0);
        final Optional<OutSourceCompany> outSourceCompany = Optional.of(outSourceCompany1);
        when(mockOutSourceCompanyRepository.findById(0L)).thenReturn(outSourceCompany);

        // Run the test
        final OutSourceCompany result = outSourceCompanyServiceUnderTest.viewCompanyDetail(0L);

    }

    @Test(expected = CjjClientException.class)
    public void testViewCompanyDetail_OutSourceCompanyRepositoryReturnsAbsent() {
        // Setup
        when(mockOutSourceCompanyRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        outSourceCompanyServiceUnderTest.viewCompanyDetail(0L);
    }

    @Test
    public void testGetSourceCompanies() {
        // Setup
        final OutSourceCompanyRequest outSourceCompanyRequest = new OutSourceCompanyRequest();
        outSourceCompanyRequest.setId(0L);
        outSourceCompanyRequest.setCompanyName("companyName");
        outSourceCompanyRequest.setCompanyCode("companyCode");
        outSourceCompanyRequest.setDeptIdList(Arrays.asList(0L));
        outSourceCompanyRequest.setCompanyStatus(CommonState.ENABLED);

        // Configure OutSourceCompanyRepository.findAll(...).
        final OutSourceCompany outSourceCompany = new OutSourceCompany();
        outSourceCompany.setId(0L);
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptCode("deptCode");
        outSourceCompany.setDepartments(Arrays.asList(department));
        outSourceCompany.setCompanyStatus(CommonState.ENABLED);
        outSourceCompany.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany.setCreatedId(0L);
        outSourceCompany.setCreatedRealName("realName");
        outSourceCompany.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany.setUpdatedId(0L);
        outSourceCompany.setUpdatedRealName("realName");
        outSourceCompany.setArchive(0);
        final Page<OutSourceCompany> outSourceCompanies = new PageImpl<>(Arrays.asList(outSourceCompany));
        when(mockOutSourceCompanyRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(outSourceCompanies);

        // Run the test
        final Page<OutSourceCompany> result = outSourceCompanyServiceUnderTest.getSourceCompanies(
                outSourceCompanyRequest, PageRequest.of(0, 1));

        // Verify the results
    }

    @Test
    public void testGetSourceCompanies_OutSourceCompanyRepositoryReturnsNoItems() {
        // Setup
        final OutSourceCompanyRequest outSourceCompanyRequest = new OutSourceCompanyRequest();
        outSourceCompanyRequest.setId(0L);
        outSourceCompanyRequest.setCompanyName("companyName");
        outSourceCompanyRequest.setCompanyCode("companyCode");
        outSourceCompanyRequest.setDeptIdList(Arrays.asList(0L));
        outSourceCompanyRequest.setCompanyStatus(CommonState.ENABLED);

        when(mockOutSourceCompanyRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<OutSourceCompany> result = outSourceCompanyServiceUnderTest.getSourceCompanies(
                outSourceCompanyRequest, PageRequest.of(0, 1));

        // Verify the results
    }

    @Test
    public void testGetDeptList1() {
        // Setup
        final OutSourceCompany outSourceCompany = new OutSourceCompany();
        outSourceCompany.setId(0L);
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptCode("deptCode");
        outSourceCompany.setDepartments(Arrays.asList(department));
        outSourceCompany.setCompanyStatus(CommonState.ENABLED);
        outSourceCompany.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany.setCreatedId(0L);
        outSourceCompany.setCreatedRealName("realName");
        outSourceCompany.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany.setUpdatedId(0L);
        outSourceCompany.setUpdatedRealName("realName");
        outSourceCompany.setArchive(0);

        final OutSourceCompanyResponse expectedResult = new OutSourceCompanyResponse();
        expectedResult.setId(0L);
        final Department department1 = new Department();
        department1.setId(0L);
        department1.setDeptName("deptName");
        department1.setDeptCode("deptCode");
        expectedResult.setDepartments(Arrays.asList(department1));
        expectedResult.setCompanyStatus(CommonState.ENABLED);
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCreatedId(0L);
        expectedResult.setCreatedRealName("realName");
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedId(0L);
        expectedResult.setUpdatedRealName("realName");
        expectedResult.setArchive(0);
        expectedResult.setDeptIdList(Arrays.asList(Arrays.asList(0L)));

        // Run the test
        final OutSourceCompanyResponse result = outSourceCompanyServiceUnderTest.getDeptList(outSourceCompany);

    }

    @Test
    public void testQueryByIdList() {
        // Setup
        final OutSourceCompany outSourceCompany = new OutSourceCompany();
        outSourceCompany.setId(0L);
        final Department department = new Department();
        department.setId(0L);
        department.setDeptName("deptName");
        department.setDeptCode("deptCode");
        outSourceCompany.setDepartments(Arrays.asList(department));
        outSourceCompany.setCompanyStatus(CommonState.ENABLED);
        outSourceCompany.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany.setCreatedId(0L);
        outSourceCompany.setCreatedRealName("realName");
        outSourceCompany.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany.setUpdatedId(0L);
        outSourceCompany.setUpdatedRealName("realName");
        outSourceCompany.setArchive(0);
        final List<OutSourceCompany> expectedResult = Arrays.asList(outSourceCompany);

        // Configure OutSourceCompanyRepository.findAllById(...).
        final OutSourceCompany outSourceCompany1 = new OutSourceCompany();
        outSourceCompany1.setId(0L);
        final Department department1 = new Department();
        department1.setId(0L);
        department1.setDeptName("deptName");
        department1.setDeptCode("deptCode");
        outSourceCompany1.setDepartments(Arrays.asList(department1));
        outSourceCompany1.setCompanyStatus(CommonState.ENABLED);
        outSourceCompany1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setCreatedId(0L);
        outSourceCompany1.setCreatedRealName("realName");
        outSourceCompany1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        outSourceCompany1.setUpdatedId(0L);
        outSourceCompany1.setUpdatedRealName("realName");
        outSourceCompany1.setArchive(0);
        final List<OutSourceCompany> outSourceCompanies = Arrays.asList(outSourceCompany1);
        when(mockOutSourceCompanyRepository.findAllById(Arrays.asList(0L))).thenReturn(outSourceCompanies);

        // Run the test
        final List<OutSourceCompany> result = outSourceCompanyServiceUnderTest.queryByIdList(Arrays.asList(0L));

    }

    @Test
    public void testQueryByIdList_OutSourceCompanyRepositoryReturnsNoItems() {
        // Setup
        when(mockOutSourceCompanyRepository.findAllById(Arrays.asList(0L))).thenReturn(Collections.emptyList());

        // Run the test
        final List<OutSourceCompany> result = outSourceCompanyServiceUnderTest.queryByIdList(Arrays.asList(0L));

    }

}

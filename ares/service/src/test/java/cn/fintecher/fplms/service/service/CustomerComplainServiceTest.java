package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CustomerComplain;
import cn.fintecher.fplms.entity.domain.CustomerComplainHistory;
import cn.fintecher.fplms.entity.domain.Personal;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.OrgOut;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.request.ComplainCompanyNameRequest;
import cn.fintecher.fplms.service.model.request.ComplainUserNameRequest;
import cn.fintecher.fplms.service.model.request.CustomerComplainListRequest;
import cn.fintecher.fplms.service.model.request.CustomerComplainRequest;
import cn.fintecher.fplms.service.model.response.ComplainCompanyNameResponse;
import cn.fintecher.fplms.service.model.response.ComplainUserNameResponse;
import cn.fintecher.fplms.service.model.response.CustomerComplainResponse;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.BooleanBuilder;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CustomerComplainServiceTest {

    @Mock
    private CustomerComplainRepository mockCustomerComplainRepository;
    @Mock
    private CustomerComplainHistoryRepository mockCustomerComplainHistoryRepository;
    @Mock
    private PersonalRepository mockPersonalRepository;
    @Mock
    private UserRepository mockUserRepository;
    @Mock
    private DepartmentRepository mockDepartmentRepository;
    @Mock
    private OrgOutRepository mockOrgOutRepository;

    @InjectMocks
    private CustomerComplainService customerComplainServiceUnderTest;

    @Test
    public void testSaveComplain() {
        // Setup
        final CustomerComplainRequest request = new CustomerComplainRequest();
        request.setId(0L);
        request.setCustNo("custNo");
        request.setCustName("custName");
        request.setComplainPersonType(ComplainPersonType.ALL);
        request.setComplainPersonName("complainPersonName");

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();

        // Configure PersonalRepository.findOne(...).
        final Personal personal1 = new Personal();
        personal1.setId(0L);
        personal1.setUserId("userId");
        personal1.setCompanyCode("companyCode");
        personal1.setPersonalType(PersonalType.PERSONAL);
        personal1.setPersonalName("custName");
        final Optional<Personal> personal = Optional.of(personal1);
        when(mockPersonalRepository.findOne(any(Predicate.class))).thenReturn(personal);

        // Configure CustomerComplainRepository.save(...).
        final CustomerComplain customerComplain = new CustomerComplain();
        customerComplain.setId(0L);
        customerComplain.setSerialNo("serialNo");
        customerComplain.setFollowUp("followUp");
        customerComplain.setComplainStatus(ComplainStatus.WAIT);
        customerComplain.setCreatePersonNo(0L);
        customerComplain.setCreatePersonName("realName");
        customerComplain.setLatestHandleNo(0L);
        customerComplain.setLatestHandleName("realName");
        customerComplain.setLatestHandleTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        customerComplain.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        customerComplain.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final CustomerComplain s = new CustomerComplain();
        s.setId(0L);
        s.setSerialNo("serialNo");
        s.setFollowUp("followUp");
        s.setComplainStatus(ComplainStatus.WAIT);
        s.setCreatePersonNo(0L);
        s.setCreatePersonName("realName");
        s.setLatestHandleNo(0L);
        s.setLatestHandleName("realName");
        s.setLatestHandleTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(mockCustomerComplainRepository.save(any(CustomerComplain.class))).thenReturn(customerComplain);

        // Configure CustomerComplainRepository.getOne(...).
        final CustomerComplain customerComplain1 = new CustomerComplain();
        customerComplain1.setId(0L);
        customerComplain1.setSerialNo("serialNo");
        customerComplain1.setFollowUp("followUp");
        customerComplain1.setComplainStatus(ComplainStatus.WAIT);
        customerComplain1.setCreatePersonNo(0L);
        customerComplain1.setCreatePersonName("realName");
        customerComplain1.setLatestHandleNo(0L);
        customerComplain1.setLatestHandleName("realName");
        customerComplain1.setLatestHandleTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        customerComplain1.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        customerComplain1.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
//        when(mockCustomerComplainRepository.getOne(0L)).thenReturn(customerComplain1);

        // Run the test
        customerComplainServiceUnderTest.saveComplain(request, userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testSaveComplain_PersonalRepositoryReturnsAbsent() {
        // Setup
        final CustomerComplainRequest request = new CustomerComplainRequest();
        request.setId(0L);
        request.setCustNo("custNo");
        request.setCustName("custName");
        request.setComplainPersonType(ComplainPersonType.ALL);
        request.setComplainPersonName("complainPersonName");

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();
        when(mockPersonalRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        customerComplainServiceUnderTest.saveComplain(request, userModel);
    }

    @Test
    public void testGetCustNameById() {
        // Setup
        // Configure PersonalRepository.findOne(...).
        final Personal personal1 = new Personal();
        personal1.setId(0L);
        personal1.setUserId("userId");
        personal1.setCompanyCode("companyCode");
        personal1.setPersonalType(PersonalType.PERSONAL);
        personal1.setPersonalName("personalName");
        final Optional<Personal> personal = Optional.of(personal1);
        when(mockPersonalRepository.findOne(any(Predicate.class))).thenReturn(personal);

        // Run the test
        final String result = customerComplainServiceUnderTest.getCustNameById("custNo");

    }

    @Test(expected = CjjClientException.class)
    public void testGetCustNameById_PersonalRepositoryReturnsAbsent() {
        // Setup
        when(mockPersonalRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        customerComplainServiceUnderTest.getCustNameById("custNo");
    }

    @Test
    public void testGetCustomerComplainList() {
        // Setup
        final CustomerComplainListRequest request = new CustomerComplainListRequest();
        request.setCustNo("custNo");
        request.setCustName("custName");
        request.setComplainPersonType(ComplainPersonType.ALL);
        request.setComplainPersonName("complainPersonName");
        request.setContractPhone("contractPhone");
        request.setComplainSource(ComplainSource.ALL);
        request.setComplainType(ComplainType.ALL);
        request.setComplainModule(ComplainModule.SELF);
        request.setComplainedPerson("complainedPerson");
        request.setComplainStatus(ComplainStatus.WAIT);
        request.setCreateBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCreateEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setLatestHandleNo(0L);
        request.setHandleBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setHandleEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setSerialNo("serialNo");

        // Configure CustomerComplainRepository.findAll(...).
        final CustomerComplain customerComplain = new CustomerComplain();
        customerComplain.setId(0L);
        customerComplain.setSerialNo("serialNo");
        customerComplain.setFollowUp("followUp");
        customerComplain.setComplainStatus(ComplainStatus.WAIT);
        customerComplain.setCreatePersonNo(0L);
        customerComplain.setCreatePersonName("realName");
        customerComplain.setLatestHandleNo(0L);
        customerComplain.setLatestHandleName("realName");
        customerComplain.setLatestHandleTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        customerComplain.setCreateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        customerComplain.setUpdateTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final Page<CustomerComplain> customerComplains = new PageImpl<>(Arrays.asList(customerComplain));
//        when(mockCustomerComplainRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(customerComplains);

        // Run the test
        final Page<CustomerComplainResponse> result = customerComplainServiceUnderTest.getCustomerComplainList(request,
                PageRequest.of(0, 1));

    }

    @Test
    public void testGetCustomerComplainList_CustomerComplainRepositoryReturnsNull() {
        // Setup
        final CustomerComplainListRequest request = new CustomerComplainListRequest();
        request.setCustNo("custNo");
        request.setCustName("custName");
        request.setComplainPersonType(ComplainPersonType.ALL);
        request.setComplainPersonName("complainPersonName");
        request.setContractPhone("contractPhone");
        request.setComplainSource(ComplainSource.ALL);
        request.setComplainType(ComplainType.ALL);
        request.setComplainModule(ComplainModule.SELF);
        request.setComplainedPerson("complainedPerson");
        request.setComplainStatus(ComplainStatus.WAIT);
        request.setCreateBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCreateEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setLatestHandleNo(0L);
        request.setHandleBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setHandleEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setSerialNo("serialNo");

//        when(mockCustomerComplainRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(null);

        // Run the test
        final Page<CustomerComplainResponse> result = customerComplainServiceUnderTest.getCustomerComplainList(request,
                PageRequest.of(0, 1));


    }

    @Test
    public void testGetCustomerComplainList_CustomerComplainRepositoryReturnsNoItems() {
        // Setup
        final CustomerComplainListRequest request = new CustomerComplainListRequest();
        request.setCustNo("custNo");
        request.setCustName("custName");
        request.setComplainPersonType(ComplainPersonType.ALL);
        request.setComplainPersonName("complainPersonName");
        request.setContractPhone("contractPhone");
        request.setComplainSource(ComplainSource.ALL);
        request.setComplainType(ComplainType.ALL);
        request.setComplainModule(ComplainModule.SELF);
        request.setComplainedPerson("complainedPerson");
        request.setComplainStatus(ComplainStatus.WAIT);
        request.setCreateBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setCreateEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setLatestHandleNo(0L);
        request.setHandleBeginTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setHandleEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        request.setSerialNo("serialNo");

//        when(mockCustomerComplainRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<CustomerComplainResponse> result = customerComplainServiceUnderTest.getCustomerComplainList(request,
                PageRequest.of(0, 1));

    }

    @Test
    public void testGetComplainUserNameList() {
        // Setup
        final ComplainUserNameRequest request = new ComplainUserNameRequest();
        request.setDeptCode("deptCode");
        request.setHandCode("handCode");
        request.setUserName("userName");
        request.setIsAdmin(0);

        // Configure UserRepository.findAll(...).
        final User user = new User();
        user.setRealName("realName");
        user.setUserStatus(ProfessionalStatus.ONTHEJOB);
        user.setCaseSwitch(SwitchState.OPEN);
        final Department department = new Department();
        department.setDeptName("deptName");
        user.setDepartment(department);
        user.setIsAdmin(0);
        final Page<User> users = new PageImpl<>(Arrays.asList(user));
//        when(mockUserRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class))).thenReturn(users);

        // Run the test
        final Page<ComplainUserNameResponse> result = customerComplainServiceUnderTest.getComplainUserNameList(request,
                PageRequest.of(0, 1));

    }

    @Test
    public void testGetComplainUserNameList_UserRepositoryReturnsNull() {
        // Setup
        final ComplainUserNameRequest request = new ComplainUserNameRequest();
        request.setDeptCode("deptCode");
        request.setHandCode("handCode");
        request.setUserName("userName");
        request.setIsAdmin(0);

//        when(mockUserRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class))).thenReturn(null);

        // Run the test
        final Page<ComplainUserNameResponse> result = customerComplainServiceUnderTest.getComplainUserNameList(request,
                PageRequest.of(0, 1));

    }

    @Test
    public void testGetComplainUserNameList_UserRepositoryReturnsNoItems() {
        // Setup
        final ComplainUserNameRequest request = new ComplainUserNameRequest();
        request.setDeptCode("deptCode");
        request.setHandCode("handCode");
        request.setUserName("userName");
        request.setIsAdmin(0);

//        when(mockUserRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<ComplainUserNameResponse> result = customerComplainServiceUnderTest.getComplainUserNameList(request,
                PageRequest.of(0, 1));

    }

    @Test
    public void testGetComplainCompanyNameList() {
        // Setup
        final ComplainCompanyNameRequest request = new ComplainCompanyNameRequest();
        request.setCompanyName("companyName");
        request.setCompanyNo("companyNo");

        // Configure OrgOutRepository.findAll(...).
        final OrgOut orgOut = new OrgOut();
        orgOut.setOutOrgName("companyName");
        orgOut.setOutOrgType(0);
        orgOut.setRegistrationCode("registrationCode");
        orgOut.setDivisionCode("companyNo");
        orgOut.setDivisionStatus(0);
        final Page<OrgOut> orgOuts = new PageImpl<>(Arrays.asList(orgOut));
//        when(mockOrgOutRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class))).thenReturn(orgOuts);

        // Run the test
        final Page<ComplainCompanyNameResponse> result = customerComplainServiceUnderTest.getComplainCompanyNameList(
                request, PageRequest.of(0, 1));

    }

    @Test
    public void testGetComplainCompanyNameList_OrgOutRepositoryReturnsNull() {
        // Setup
        final ComplainCompanyNameRequest request = new ComplainCompanyNameRequest();
        request.setCompanyName("companyName");
        request.setCompanyNo("companyNo");

//        when(mockOrgOutRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class))).thenReturn(null);

        // Run the test
        final Page<ComplainCompanyNameResponse> result = customerComplainServiceUnderTest.getComplainCompanyNameList(
                request, PageRequest.of(0, 1));

    }

    @Test
    public void testGetComplainCompanyNameList_OrgOutRepositoryReturnsNoItems() {
        // Setup
        final ComplainCompanyNameRequest request = new ComplainCompanyNameRequest();
        request.setCompanyName("companyName");
        request.setCompanyNo("companyNo");

        when(mockOrgOutRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<ComplainCompanyNameResponse> result = customerComplainServiceUnderTest.getComplainCompanyNameList(
                request, PageRequest.of(0, 1));

    }
}

package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.managentment.Company;
import cn.fintecher.fplms.entity.managentment.SystemParam;
import cn.fintecher.fplms.service.repository.CompanyRepository;
import cn.fintecher.fplms.service.repository.SystemParamRepository;
import cn.fintecher.fplms.service.resource.FlowTaskResource;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CompanyServiceTest {

    @Mock
    private CompanyRepository mockCompanyRepository;
    @Mock
    private SystemParamRepository mockSystemParamRepository;
    @Mock
    private FlowTaskResource mockDomainClient;

    @InjectMocks
    private CompanyService companyServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        companyServiceUnderTest.companyRepository = mockCompanyRepository;
    }

    @Test
    public void testGetCompanyCode() {
        // Setup
        when(mockCompanyRepository.exists(any(Predicate.class))).thenReturn(false);

        // Run the test
        final String result = companyServiceUnderTest.getCompanyCode();

    }

    @Test
    public void testCreateCompany() {
        // Setup
        final Company company = new Company();
        company.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        company.setOperatorRealName("realName");
        company.setCompanyName("companyName");
        company.setCompanyCode("companyCode");
        company.setCompanyAddress("companyAddress");

        final UserModel operator = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();

        // Configure SystemParamRepository.findAll(...).
        final SystemParam systemParam = new SystemParam();
        systemParam.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        systemParam.setOperatorRealName("realName");
        systemParam.setCompanyCode("companyCode");
        systemParam.setParamName("paramName");
        systemParam.setOperatorId(0L);
        final Iterable<SystemParam> systemParams = Arrays.asList(systemParam);
        when(mockSystemParamRepository.findAll(any(Predicate.class))).thenReturn(systemParams);

        // Run the test
        companyServiceUnderTest.createCompany(company, operator);


    }

    @Test
    public void testCreateCompany_SystemParamRepositoryFindAllReturnsNoItems() {
        // Setup
        final Company company = new Company();
        company.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        company.setOperatorRealName("realName");
        company.setCompanyName("companyName");
        company.setCompanyCode("companyCode");
        company.setCompanyAddress("companyAddress");

        final UserModel operator = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();
        when(mockSystemParamRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        companyServiceUnderTest.createCompany(company, operator);


    }

    @Test
    public void testAfterCreateCompany() {
        // Setup
        // Run the test
        companyServiceUnderTest.afterCreateCompany("companyCode");

    }
}

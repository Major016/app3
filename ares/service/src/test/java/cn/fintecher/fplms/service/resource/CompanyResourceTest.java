package cn.fintecher.fplms.service.resource;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.entity.managentment.Company;
import cn.fintecher.fplms.service.repository.CompanyRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CompanyResourceTest {

    @Mock
    private CompanyRepository mockCompanyRepository;

    private CompanyResource companyResourceUnderTest;

    @Before
    public void setUp() throws Exception {
        companyResourceUnderTest = new CompanyResource();
        companyResourceUnderTest.companyRepository = mockCompanyRepository;
    }

    @Test
    public void testGetAllCompanyCode() {
        // Setup
        // Configure CompanyRepository.findAll(...).
        final Company company = new Company();
        company.setCompanyName("companyName");
        company.setCompanyCode("companyCode");
        company.setCompanyAddress("companyAddress");
        company.setCompanyPhone("companyPhone");
        company.setCompanyStatus(CommonState.ENABLED);
        final List<Company> companies = Arrays.asList(company);
        when(mockCompanyRepository.findAll()).thenReturn(companies);

        // Run the test
        final List<String> result = companyResourceUnderTest.getAllCompanyCode();

    }

    @Test
    public void testGetAllCompanyCode_CompanyRepositoryReturnsNoItems() {
        // Setup
        when(mockCompanyRepository.findAll()).thenReturn(Collections.emptyList());

        // Run the test
        final List<String> result = companyResourceUnderTest.getAllCompanyCode();

    }
}

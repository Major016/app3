package cn.fintecher.fplms.service.service.reduction;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.ReductionRule;
import cn.fintecher.fplms.entity.domain.ReductionRuleProportion;
import cn.fintecher.fplms.service.model.request.ReductionRuleListRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleProportionRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleRequest;
import cn.fintecher.fplms.service.model.response.ReductionRuleListResponse;
import cn.fintecher.fplms.service.model.response.ReductionRuleProportionResponse;
import cn.fintecher.fplms.service.model.response.ReductionRuleResponse;
import cn.fintecher.fplms.service.repository.ReductionRuleProportionRepository;
import cn.fintecher.fplms.service.repository.ReductionRuleRepository;
import com.querydsl.core.BooleanBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ReductionRuleServiceTest {

    @Mock
    private ReductionRuleRepository mockReductionRuleRepository;
    @Mock
    private ReductionRuleProportionRepository mockReductionRuleProportionRepository;
    @Mock
    private ModelMapper mockModelMapper;

    @InjectMocks
    private ReductionRuleService reductionRuleServiceUnderTest;

    @Test(expected = CjjClientException.class)
    public void testCheckReductionRuleWhenAdd_ThrowsCjjClientException() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        reductionRuleProportionRequest.setPlanType(0);
        reductionRuleProportionRequest.setInterestExpenseType(0);
        reductionRuleProportionRequest.setReductionProportion(new BigDecimal("0.00"));
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        when(mockReductionRuleRepository.queryIdByCode("code")).thenReturn(Arrays.asList(0L));

        // Run the test
        reductionRuleServiceUnderTest.checkReductionRuleWhenAdd(request);
    }

    @Test
    public void testCheckReductionRuleWhenAdd_ReductionRuleRepositoryQueryIdByCodeReturnsNoItems() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        reductionRuleProportionRequest.setPlanType(0);
        reductionRuleProportionRequest.setInterestExpenseType(0);
        reductionRuleProportionRequest.setReductionProportion(new BigDecimal("0.00"));
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        List<Long> idList = new ArrayList<>();
        when(mockReductionRuleRepository.queryIdByCode("code")).thenReturn(idList);
        when(mockReductionRuleRepository.queryIdByName("name")).thenReturn(idList);

        // Run the test
        reductionRuleServiceUnderTest.checkReductionRuleWhenAdd(request);
    }

    @Test
    public void testCheckReductionRuleWhenAdd_ReductionRuleRepositoryQueryIdByNameReturnsNoItems() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        reductionRuleProportionRequest.setPlanType(0);
        reductionRuleProportionRequest.setInterestExpenseType(0);
        reductionRuleProportionRequest.setReductionProportion(new BigDecimal("0.00"));
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        when(mockReductionRuleRepository.queryIdByCode("code")).thenReturn(Collections.emptyList());
        when(mockReductionRuleRepository.queryIdByName("name")).thenReturn(Collections.emptyList());
//        when(mockReductionRuleRepository.queryIdByStatus(0)).thenReturn(Arrays.asList(0L));

        // Run the test
        reductionRuleServiceUnderTest.checkReductionRuleWhenAdd(request);
    }

    @Test
    public void testCheckReductionRuleWhenAdd_ReductionRuleRepositoryQueryIdByStatusReturnsNoItems() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        reductionRuleProportionRequest.setPlanType(0);
        reductionRuleProportionRequest.setInterestExpenseType(0);
        reductionRuleProportionRequest.setReductionProportion(new BigDecimal("0.00"));
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        when(mockReductionRuleRepository.queryIdByCode("code")).thenReturn(Collections.emptyList());
        when(mockReductionRuleRepository.queryIdByName("name")).thenReturn(Collections.emptyList());
//        when(mockReductionRuleRepository.queryIdByStatus(0)).thenReturn(Collections.emptyList());

        // Run the test
        reductionRuleServiceUnderTest.checkReductionRuleWhenAdd(request);

        // Verify the results
    }

    @Test
    public void testCheckReductionRuleWhenDelete() {
        // Setup
        final ReductionRule expectedResult = new ReductionRule();
        expectedResult.setId(0L);
        expectedResult.setOperatorId(0L);
        expectedResult.setOperatorRealName("realName");
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCode("code");
        expectedResult.setName("name");
        expectedResult.setStatus(0);

        // Configure ReductionRuleRepository.findById(...).
        final ReductionRule reductionRule1 = new ReductionRule();
        reductionRule1.setId(0L);
        reductionRule1.setOperatorId(0L);
        reductionRule1.setOperatorRealName("realName");
        reductionRule1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setCode("code");
        reductionRule1.setName("name");
        reductionRule1.setStatus(0);
        final Optional<ReductionRule> reductionRule = Optional.of(reductionRule1);
        when(mockReductionRuleRepository.findById(0L)).thenReturn(reductionRule);

        // Run the test
        final ReductionRule result = reductionRuleServiceUnderTest.checkReductionRuleWhenDelete(0L);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test(expected = CjjClientException.class)
    public void testCheckReductionRuleWhenDelete_ReductionRuleRepositoryReturnsAbsent() {
        // Setup
        when(mockReductionRuleRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        reductionRuleServiceUnderTest.checkReductionRuleWhenDelete(0L);
    }


    @Test
    public void testCheckReductionRuleWhenUpdate_ReductionRuleRepositoryQueryIdByNameReturnsNoItems() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        reductionRuleProportionRequest.setPlanType(0);
        reductionRuleProportionRequest.setInterestExpenseType(0);
        reductionRuleProportionRequest.setReductionProportion(new BigDecimal("0.00"));
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        when(mockReductionRuleRepository.queryIdByCode("code")).thenReturn(Collections.emptyList());
        when(mockReductionRuleRepository.queryIdByName("name")).thenReturn(Collections.emptyList());
//        when(mockReductionRuleRepository.queryIdByStatus(0)).thenReturn(Arrays.asList(0L));

        // Run the test
        reductionRuleServiceUnderTest.checkReductionRuleWhenUpdate(0L, request);
    }

    @Test
    public void testCheckReductionRuleWhenUpdate_ReductionRuleRepositoryQueryIdByStatusReturnsNoItems() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        reductionRuleProportionRequest.setPlanType(0);
        reductionRuleProportionRequest.setInterestExpenseType(0);
        reductionRuleProportionRequest.setReductionProportion(new BigDecimal("0.00"));
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        when(mockReductionRuleRepository.queryIdByCode("code")).thenReturn(Collections.emptyList());
        when(mockReductionRuleRepository.queryIdByName("name")).thenReturn(Collections.emptyList());
//        when(mockReductionRuleRepository.queryIdByStatus(0)).thenReturn(Collections.emptyList());

        // Run the test
        reductionRuleServiceUnderTest.checkReductionRuleWhenUpdate(0L, request);

        // Verify the results
    }

    @Test
    public void testAddReductionRule() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        reductionRuleProportionRequest.setPlanType(0);
        reductionRuleProportionRequest.setInterestExpenseType(0);
        reductionRuleProportionRequest.setReductionProportion(new BigDecimal("0.00"));
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();

        // Run the test
        reductionRuleServiceUnderTest.addReductionRule(request, userModel);

        // Verify the results
        // Confirm ReductionRuleRepository.save(...).
        final ReductionRule s = new ReductionRule();
        s.setId(0L);
        s.setOperatorId(0L);
        s.setOperatorRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCode("code");
        s.setName("name");
        s.setStatus(0);
        verify(mockReductionRuleRepository).save(s);

        // Confirm ReductionRuleProportionRepository.saveAll(...).
        final ReductionRuleProportion reductionRuleProportion = new ReductionRuleProportion();
        reductionRuleProportion.setId(0L);
        reductionRuleProportion.setOperatorId(0L);
        reductionRuleProportion.setOperatorRealName("realName");
        reductionRuleProportion.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRuleProportion.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRuleProportion.setReductionRuleCode("code");
        reductionRuleProportion.setCustomerLevel("customerLevel");
        reductionRuleProportion.setPlanType(0);
        reductionRuleProportion.setInterestExpenseType(0);
        reductionRuleProportion.setReductionProportion(new BigDecimal("0.00"));
        final List<ReductionRuleProportion> iterable = Arrays.asList(reductionRuleProportion);
        verify(mockReductionRuleProportionRepository).saveAll(iterable);
    }

    @Test
    public void testDeleteReductionRule() {
        // Setup
        final ReductionRule reductionRule = new ReductionRule();
        reductionRule.setId(0L);
        reductionRule.setOperatorId(0L);
        reductionRule.setOperatorRealName("realName");
        reductionRule.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setCode("code");
        reductionRule.setName("name");
        reductionRule.setStatus(0);

        // Run the test
        reductionRuleServiceUnderTest.deleteReductionRule(reductionRule);

        // Verify the results
        // Confirm ReductionRuleRepository.delete(...).
        final ReductionRule t = new ReductionRule();
        t.setId(0L);
        t.setOperatorId(0L);
        t.setOperatorRealName("realName");
        t.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        t.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        t.setCode("code");
        t.setName("name");
        t.setStatus(0);
        verify(mockReductionRuleRepository).delete(t);
        verify(mockReductionRuleProportionRepository).deleteByReductionRuleCode("code");
    }

    @Test
    public void testUpdateReductionRule() {
        // Setup
        final ReductionRuleRequest request = new ReductionRuleRequest();
        request.setCode("code");
        request.setName("name");
        request.setStatus(0);
        final ReductionRuleProportionRequest reductionRuleProportionRequest = new ReductionRuleProportionRequest();
        reductionRuleProportionRequest.setCustomerLevel("customerLevel");
        reductionRuleProportionRequest.setPlanType(0);
        reductionRuleProportionRequest.setInterestExpenseType(0);
        reductionRuleProportionRequest.setReductionProportion(new BigDecimal("0.00"));
        request.setReductionRuleProportions(Arrays.asList(reductionRuleProportionRequest));

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userId(0L)
                .build();

        // Run the test
        reductionRuleServiceUnderTest.updateReductionRule(0L, request, userModel);

        // Verify the results
        // Confirm ReductionRuleRepository.save(...).
        final ReductionRule s = new ReductionRule();
        s.setId(0L);
        s.setOperatorId(0L);
        s.setOperatorRealName("realName");
        s.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCode("code");
        s.setName("name");
        s.setStatus(0);
        verify(mockReductionRuleRepository).save(s);
        verify(mockReductionRuleProportionRepository).deleteByReductionRuleCode("code");

        // Confirm ReductionRuleProportionRepository.saveAll(...).
        final ReductionRuleProportion reductionRuleProportion = new ReductionRuleProportion();
        reductionRuleProportion.setId(0L);
        reductionRuleProportion.setOperatorId(0L);
        reductionRuleProportion.setOperatorRealName("realName");
        reductionRuleProportion.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRuleProportion.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRuleProportion.setReductionRuleCode("code");
        reductionRuleProportion.setCustomerLevel("customerLevel");
        reductionRuleProportion.setPlanType(0);
        reductionRuleProportion.setInterestExpenseType(0);
        reductionRuleProportion.setReductionProportion(new BigDecimal("0.00"));
        final List<ReductionRuleProportion> iterable = Arrays.asList(reductionRuleProportion);
        verify(mockReductionRuleProportionRepository).saveAll(iterable);
    }

    @Test
    public void testGetReductionRule() {
        // Setup
        final ReductionRuleResponse expectedResult = new ReductionRuleResponse();
        expectedResult.setId(0L);
        expectedResult.setCode("code");
        expectedResult.setName("name");
        expectedResult.setStatus(0);
        final ReductionRuleProportionResponse reductionRuleProportionResponse = new ReductionRuleProportionResponse();
        reductionRuleProportionResponse.setCustomerLevel("customerLevel");
        reductionRuleProportionResponse.setPlanType(0);
        reductionRuleProportionResponse.setInterestExpenseType(0);
        reductionRuleProportionResponse.setReductionProportion(new BigDecimal("0.00"));
        expectedResult.setReductionRuleProportions(Arrays.asList(reductionRuleProportionResponse));

        // Configure ReductionRuleRepository.findById(...).
        final ReductionRule reductionRule1 = new ReductionRule();
        reductionRule1.setId(0L);
        reductionRule1.setOperatorId(0L);
        reductionRule1.setOperatorRealName("realName");
        reductionRule1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setCode("code");
        reductionRule1.setName("name");
        reductionRule1.setStatus(0);
        final Optional<ReductionRule> reductionRule = Optional.of(reductionRule1);
        when(mockReductionRuleRepository.findById(0L)).thenReturn(reductionRule);

        // Configure ReductionRuleProportionRepository.findByReductionRuleCode(...).
        final ReductionRuleProportion reductionRuleProportion = new ReductionRuleProportion();
        reductionRuleProportion.setId(0L);
        reductionRuleProportion.setOperatorId(0L);
        reductionRuleProportion.setOperatorRealName("realName");
        reductionRuleProportion.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRuleProportion.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRuleProportion.setReductionRuleCode("code");
        reductionRuleProportion.setCustomerLevel("customerLevel");
        reductionRuleProportion.setPlanType(0);
        reductionRuleProportion.setInterestExpenseType(0);
        reductionRuleProportion.setReductionProportion(new BigDecimal("0.00"));
        final List<ReductionRuleProportion> reductionRuleProportions = Arrays.asList(reductionRuleProportion);
        when(mockReductionRuleProportionRepository.findByReductionRuleCode("code"))
                .thenReturn(reductionRuleProportions);

        // Run the test
        final ReductionRuleResponse result = reductionRuleServiceUnderTest.getReductionRule(0L);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetReductionRule_ReductionRuleRepositoryReturnsAbsent() {
        // Setup
        when(mockReductionRuleRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final ReductionRuleResponse result = reductionRuleServiceUnderTest.getReductionRule(0L);

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testGetReductionRule_ReductionRuleProportionRepositoryReturnsNull() {
        // Setup
        final ReductionRuleResponse expectedResult = new ReductionRuleResponse();
        expectedResult.setId(0L);
        expectedResult.setCode("code");
        expectedResult.setName("name");
        expectedResult.setStatus(0);
        final ReductionRuleProportionResponse reductionRuleProportionResponse = new ReductionRuleProportionResponse();
        reductionRuleProportionResponse.setCustomerLevel("customerLevel");
        reductionRuleProportionResponse.setPlanType(0);
        reductionRuleProportionResponse.setInterestExpenseType(0);
        reductionRuleProportionResponse.setReductionProportion(new BigDecimal("0.00"));
        expectedResult.setReductionRuleProportions(Arrays.asList(reductionRuleProportionResponse));

        // Configure ReductionRuleRepository.findById(...).
        final ReductionRule reductionRule1 = new ReductionRule();
        reductionRule1.setId(0L);
        reductionRule1.setOperatorId(0L);
        reductionRule1.setOperatorRealName("realName");
        reductionRule1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setCode("code");
        reductionRule1.setName("name");
        reductionRule1.setStatus(0);
        final Optional<ReductionRule> reductionRule = Optional.of(reductionRule1);
        when(mockReductionRuleRepository.findById(0L)).thenReturn(reductionRule);

        when(mockReductionRuleProportionRepository.findByReductionRuleCode("code")).thenReturn(null);

        // Run the test
        reductionRuleServiceUnderTest.getReductionRule(0L);
    }

    @Test
    public void testGetReductionRule_ReductionRuleProportionRepositoryReturnsNoItems() {
        // Setup
        final ReductionRuleResponse expectedResult = new ReductionRuleResponse();
        expectedResult.setId(0L);
        expectedResult.setCode("code");
        expectedResult.setName("name");
        expectedResult.setStatus(0);
        final ReductionRuleProportionResponse reductionRuleProportionResponse = new ReductionRuleProportionResponse();
        reductionRuleProportionResponse.setCustomerLevel("customerLevel");
        reductionRuleProportionResponse.setPlanType(0);
        reductionRuleProportionResponse.setInterestExpenseType(0);
        reductionRuleProportionResponse.setReductionProportion(new BigDecimal("0.00"));
        expectedResult.setReductionRuleProportions(Arrays.asList(reductionRuleProportionResponse));

        // Configure ReductionRuleRepository.findById(...).
        final ReductionRule reductionRule1 = new ReductionRule();
        reductionRule1.setId(0L);
        reductionRule1.setOperatorId(0L);
        reductionRule1.setOperatorRealName("realName");
        reductionRule1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setCode("code");
        reductionRule1.setName("name");
        reductionRule1.setStatus(0);
        final Optional<ReductionRule> reductionRule = Optional.of(reductionRule1);
        when(mockReductionRuleRepository.findById(0L)).thenReturn(reductionRule);

        when(mockReductionRuleProportionRepository.findByReductionRuleCode("code")).thenReturn(Collections.emptyList());

        // Run the test
        reductionRuleServiceUnderTest.getReductionRule(0L);
    }

    @Test(expected = NullPointerException.class)
    public void testGetReductionRuleList() {
        // Setup
        final ReductionRuleListRequest request = new ReductionRuleListRequest();
        request.setCodes(Arrays.asList("value"));
        request.setNames(Arrays.asList("value"));
        request.setStatus(0);
        request.setPage(1);
        request.setSize(1);

        // Configure ReductionRuleRepository.findAll(...).
        final ReductionRule reductionRule = new ReductionRule();
        reductionRule.setId(0L);
        reductionRule.setOperatorId(0L);
        reductionRule.setOperatorRealName("realName");
        reductionRule.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setCode("code");
        reductionRule.setName("name");
        reductionRule.setStatus(0);
        final Page<ReductionRule> reductionRules = new PageImpl<>(Arrays.asList(reductionRule));
//        when(mockReductionRuleRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(reductionRules);

        // Configure ModelMapper.map(...).
        final ReductionRuleListResponse reductionRuleListResponse = new ReductionRuleListResponse();
        reductionRuleListResponse.setId(0L);
        reductionRuleListResponse.setCode("code");
        reductionRuleListResponse.setName("name");
        reductionRuleListResponse.setStatus(0);
        reductionRuleListResponse.setOperatorRealName("operatorRealName");
        final List<ReductionRuleListResponse> reductionRuleListResponses = Arrays.asList(reductionRuleListResponse);
        final ReductionRule reductionRule1 = new ReductionRule();
        reductionRule1.setId(0L);
        reductionRule1.setOperatorId(0L);
        reductionRule1.setOperatorRealName("realName");
        reductionRule1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setCode("code");
        reductionRule1.setName("name");
        reductionRule1.setStatus(0);
        final List<ReductionRule> source = Arrays.asList(reductionRule1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(reductionRuleListResponses);

        // Run the test
        reductionRuleServiceUnderTest.getReductionRuleList(request);
    }

    @Test(expected = NullPointerException.class)
    public void testGetReductionRuleList_ReductionRuleRepositoryReturnsNoItems() {
        // Setup
        final ReductionRuleListRequest request = new ReductionRuleListRequest();
        request.setCodes(Arrays.asList("value"));
        request.setNames(Arrays.asList("value"));
        request.setStatus(0);
        request.setPage(1);
        request.setSize(20);

//        when(mockReductionRuleRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final ReductionRuleListResponse reductionRuleListResponse = new ReductionRuleListResponse();
        reductionRuleListResponse.setId(0L);
        reductionRuleListResponse.setCode("code");
        reductionRuleListResponse.setName("name");
        reductionRuleListResponse.setStatus(0);
        reductionRuleListResponse.setOperatorRealName("operatorRealName");
        final List<ReductionRuleListResponse> reductionRuleListResponses = Arrays.asList(reductionRuleListResponse);
        final ReductionRule reductionRule = new ReductionRule();
        reductionRule.setId(0L);
        reductionRule.setOperatorId(0L);
        reductionRule.setOperatorRealName("realName");
        reductionRule.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setCode("code");
        reductionRule.setName("name");
        reductionRule.setStatus(0);
        final List<ReductionRule> source = Arrays.asList(reductionRule);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(reductionRuleListResponses);

        // Run the test
        reductionRuleServiceUnderTest.getReductionRuleList(request);
    }

    @Test(expected = NullPointerException.class)
    public void testGetReductionRuleList_ModelMapperReturnsNoItems() {
        // Setup
        final ReductionRuleListRequest request = new ReductionRuleListRequest();
        request.setCodes(Arrays.asList("value"));
        request.setNames(Arrays.asList("value"));
        request.setStatus(0);
        request.setPage(1);
        request.setSize(20);

        // Configure ReductionRuleRepository.findAll(...).
        final ReductionRule reductionRule = new ReductionRule();
        reductionRule.setId(0L);
        reductionRule.setOperatorId(0L);
        reductionRule.setOperatorRealName("realName");
        reductionRule.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule.setCode("code");
        reductionRule.setName("name");
        reductionRule.setStatus(0);
        final Page<ReductionRule> reductionRules = new PageImpl<>(Arrays.asList(reductionRule));
//        when(mockReductionRuleRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
//                .thenReturn(reductionRules);

        // Configure ModelMapper.map(...).
        final ReductionRule reductionRule1 = new ReductionRule();
        reductionRule1.setId(0L);
        reductionRule1.setOperatorId(0L);
        reductionRule1.setOperatorRealName("realName");
        reductionRule1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reductionRule1.setCode("code");
        reductionRule1.setName("name");
        reductionRule1.setStatus(0);
        final List<ReductionRule> source = Arrays.asList(reductionRule1);
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<ReductionRuleListResponse> result = reductionRuleServiceUnderTest.getReductionRuleList(request);

        // Verify the results
    }
}

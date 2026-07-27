package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.RoleConstantRelation;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.RoleConstantRelationRepository;
import com.querydsl.core.BooleanBuilder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ConstantConfigServiceTest {

    @Mock
    private ConstantConfigRepository mockConstantConfigRepository;
    @Mock
    private RoleConstantRelationRepository mockRoleConstantRelationRepository;
    @Mock
    private RedisTemplate<String, String> mockRedisTemplate;
    @Mock
    private ValueOperations<String, String> mockValueOps;
    @Mock
    private HashOperations<String, String, String> mockHashOperations;

    @InjectMocks
    private ConstantConfigService constantConfigServiceUnderTest;

    @Test(expected = CjjClientException.class)
    public void testFindConstantConfig() {
        // Setup
        final ConstantConfig expectedResult = new ConstantConfig();
        expectedResult.setId(0L);
        expectedResult.setParamCode("paramCode");
        expectedResult.setParamName("paramName");
        expectedResult.setParamValue("paramValue");
        expectedResult.setParentParamCode("parentParamCode");

        // Configure ConstantConfigRepository.findOne(...).
        final ConstantConfig constantConfig1 = new ConstantConfig();
        constantConfig1.setId(0L);
        constantConfig1.setParamCode("paramCode");
        constantConfig1.setParamName("paramName");
        constantConfig1.setParamValue("paramValue");
        constantConfig1.setParentParamCode("parentParamCode");
        final Optional<ConstantConfig> constantConfig = Optional.of(constantConfig1);
//        when(mockConstantConfigRepository.findOne(new BooleanBuilder(null))).thenReturn(constantConfig);

        // Run the test
        constantConfigServiceUnderTest.findConstantConfig("parenParamCode", "paramCode",
                "constant");
    }

    @Test(expected = CjjClientException.class)
    public void testFindConstantConfig_ConstantConfigRepositoryReturnsAbsent() {
        // Setup
//        when(mockConstantConfigRepository.findOne(new BooleanBuilder(null))).thenReturn(Optional.empty());

        // Run the test
        constantConfigServiceUnderTest.findConstantConfig("parenParamCode", "paramCode", "constant");
    }

    @Test
    public void testChildrenParamValue() {
        // Setup
        // Configure ConstantConfigRepository.findAll(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamValue("paramValue");
        constantConfig.setParentParamCode("parentParamCode");
        final List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig);
//        when(mockConstantConfigRepository.findAll(new BooleanBuilder(null))).thenReturn(constantConfigs);

        // Run the test
        constantConfigServiceUnderTest.childrenParamValue("parenParamCode");
    }

    @Test
    public void testChildrenParamValue_ConstantConfigRepositoryReturnsNoItems() {
        // Setup
//        when(mockConstantConfigRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final List<String> result = constantConfigServiceUnderTest.childrenParamValue("parenParamCode");

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testFindByParentCode() {
        // Setup
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamValue("paramValue");
        constantConfig.setParentParamCode("parentParamCode");
        final List<ConstantConfig> expectedResult = Arrays.asList(constantConfig);

        // Configure ConstantConfigRepository.findAll(...).
        final ConstantConfig constantConfig1 = new ConstantConfig();
        constantConfig1.setId(0L);
        constantConfig1.setParamCode("paramCode");
        constantConfig1.setParamName("paramName");
        constantConfig1.setParamValue("paramValue");
        constantConfig1.setParentParamCode("parentParamCode");
        final List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig1);
//        when(mockConstantConfigRepository.findAll(new BooleanBuilder(null))).thenReturn(constantConfigs);

        // Run the test
        constantConfigServiceUnderTest.findByParentCode("parenParamCode");
    }

    @Test
    public void testFindByParentCode_ConstantConfigRepositoryReturnsNoItems() {
        // Setup
//        when(mockConstantConfigRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final List<ConstantConfig> result = constantConfigServiceUnderTest.findByParentCode("parenParamCode");

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testConstantRelationByRoleId() {
        // Setup
        final RoleConstantRelation roleConstantRelation = new RoleConstantRelation();
        roleConstantRelation.setRoleId(0L);
        roleConstantRelation.setParamCode("paramCode");
        roleConstantRelation.setOperatorId(0L);
        roleConstantRelation.setIsDeleted((byte) 0b0);
        roleConstantRelation.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        roleConstantRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<RoleConstantRelation> expectedResult = Arrays.asList(roleConstantRelation);

        // Configure RoleConstantRelationRepository.findByRoleIdAndIsDeleted(...).
        final RoleConstantRelation roleConstantRelation1 = new RoleConstantRelation();
        roleConstantRelation1.setRoleId(0L);
        roleConstantRelation1.setParamCode("paramCode");
        roleConstantRelation1.setOperatorId(0L);
        roleConstantRelation1.setIsDeleted((byte) 0b0);
        roleConstantRelation1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        roleConstantRelation1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<RoleConstantRelation> roleConstantRelations = Arrays.asList(roleConstantRelation1);
        when(mockRoleConstantRelationRepository.findByRoleIdAndIsDeleted(0L, (byte) 0))
                .thenReturn(roleConstantRelations);

        // Run the test
        final List<RoleConstantRelation> result = constantConfigServiceUnderTest.constantRelationByRoleId(0L);

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testConstantRelationByRoleId_RoleConstantRelationRepositoryReturnsNoItems() {
        // Setup
        when(mockRoleConstantRelationRepository.findByRoleIdAndIsDeleted(0L, (byte) 0))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<RoleConstantRelation> result = constantConfigServiceUnderTest.constantRelationByRoleId(0L);

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testConstantRelationByRoleIdList() {
        // Setup
        final RoleConstantRelation roleConstantRelation = new RoleConstantRelation();
        roleConstantRelation.setRoleId(0L);
        roleConstantRelation.setParamCode("paramCode");
        roleConstantRelation.setOperatorId(0L);
        roleConstantRelation.setIsDeleted((byte) 0b0);
        roleConstantRelation.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        roleConstantRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<RoleConstantRelation> expectedResult = Arrays.asList(roleConstantRelation);

        // Configure RoleConstantRelationRepository.findByRoleIdInAndIsDeleted(...).
        final RoleConstantRelation roleConstantRelation1 = new RoleConstantRelation();
        roleConstantRelation1.setRoleId(0L);
        roleConstantRelation1.setParamCode("paramCode");
        roleConstantRelation1.setOperatorId(0L);
        roleConstantRelation1.setIsDeleted((byte) 0b0);
        roleConstantRelation1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        roleConstantRelation1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<RoleConstantRelation> roleConstantRelations = Arrays.asList(roleConstantRelation1);
        when(mockRoleConstantRelationRepository.findByRoleIdInAndIsDeleted(Arrays.asList(0L), (byte) 0))
                .thenReturn(roleConstantRelations);

        // Run the test
        final List<RoleConstantRelation> result = constantConfigServiceUnderTest.constantRelationByRoleIdList(
                Arrays.asList(0L));

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testConstantRelationByRoleIdList_RoleConstantRelationRepositoryReturnsNoItems() {
        // Setup
        when(mockRoleConstantRelationRepository.findByRoleIdInAndIsDeleted(Arrays.asList(0L), (byte) 0))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<RoleConstantRelation> result = constantConfigServiceUnderTest.constantRelationByRoleIdList(
                Arrays.asList(0L));

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testConstantRelationByRoleIdAndParamCode() {
        // Setup
        final RoleConstantRelation roleConstantRelation = new RoleConstantRelation();
        roleConstantRelation.setRoleId(0L);
        roleConstantRelation.setParamCode("paramCode");
        roleConstantRelation.setOperatorId(0L);
        roleConstantRelation.setIsDeleted((byte) 0b0);
        roleConstantRelation.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        roleConstantRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<RoleConstantRelation> expectedResult = Arrays.asList(roleConstantRelation);

        // Configure RoleConstantRelationRepository.findByRoleIdAndIsDeletedAndParamCodeIn(...).
        final RoleConstantRelation roleConstantRelation1 = new RoleConstantRelation();
        roleConstantRelation1.setRoleId(0L);
        roleConstantRelation1.setParamCode("paramCode");
        roleConstantRelation1.setOperatorId(0L);
        roleConstantRelation1.setIsDeleted((byte) 0b0);
        roleConstantRelation1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        roleConstantRelation1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<RoleConstantRelation> roleConstantRelations = Arrays.asList(roleConstantRelation1);
        when(mockRoleConstantRelationRepository.findByRoleIdAndIsDeletedAndParamCodeIn(0L, (byte) 0,
                Arrays.asList("value"))).thenReturn(roleConstantRelations);

        // Run the test
        final List<RoleConstantRelation> result = constantConfigServiceUnderTest.constantRelationByRoleIdAndParamCode(
                0L, Arrays.asList("value"));

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testConstantRelationByRoleIdAndParamCode_RoleConstantRelationRepositoryReturnsNoItems() {
        // Setup
        when(mockRoleConstantRelationRepository.findByRoleIdAndIsDeletedAndParamCodeIn(0L, (byte) 0,
                Arrays.asList("value"))).thenReturn(Collections.emptyList());

        // Run the test
        final List<RoleConstantRelation> result = constantConfigServiceUnderTest.constantRelationByRoleIdAndParamCode(
                0L, Arrays.asList("value"));

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testUpdateRelation() {
        // Setup
        final RoleConstantRelation roleConstantRelation = new RoleConstantRelation();
        roleConstantRelation.setRoleId(0L);
        roleConstantRelation.setParamCode("paramCode");
        roleConstantRelation.setOperatorId(0L);
        roleConstantRelation.setIsDeleted((byte) 0b0);
        roleConstantRelation.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        roleConstantRelation.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<RoleConstantRelation> roleConstantRelationList = Arrays.asList(roleConstantRelation);

        // Run the test
        constantConfigServiceUnderTest.updateRelation(roleConstantRelationList);

        // Verify the results
        // Confirm RoleConstantRelationRepository.saveAll(...).
        final RoleConstantRelation roleConstantRelation1 = new RoleConstantRelation();
        roleConstantRelation1.setRoleId(0L);
        roleConstantRelation1.setParamCode("paramCode");
        roleConstantRelation1.setOperatorId(0L);
        roleConstantRelation1.setIsDeleted((byte) 0b0);
        roleConstantRelation1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        roleConstantRelation1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final List<RoleConstantRelation> List = Arrays.asList(roleConstantRelation1);
        verify(mockRoleConstantRelationRepository).saveAll(List);
    }

    @Test
    public void testSaveRoleConstantRelation() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .build();

        // Run the test
        constantConfigServiceUnderTest.saveRoleConstantRelation(0L, Arrays.asList("value"), userModel);
    }

    @Test
    public void testFindByParamCode() {
        // Setup
        final ConstantConfig expectedResult = new ConstantConfig();
        expectedResult.setId(0L);
        expectedResult.setParamCode("paramCode");
        expectedResult.setParamName("paramName");
        expectedResult.setParamValue("paramValue");
        expectedResult.setParentParamCode("parentParamCode");

        // Configure ConstantConfigRepository.findAll(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamValue("paramValue");
        constantConfig.setParentParamCode("parentParamCode");
        final List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig);
//        when(mockConstantConfigRepository.findAll(new BooleanBuilder(null))).thenReturn(constantConfigs);

        // Run the test
        constantConfigServiceUnderTest.findByParamCode("paramCode");
    }

    @Test
    public void testFindByParamCode_ConstantConfigRepositoryReturnsNoItems() {
        // Setup
//        when(mockConstantConfigRepository.findAll(new BooleanBuilder(null))).thenReturn(Collections.emptyList());

        // Run the test
        final ConstantConfig result = constantConfigServiceUnderTest.findByParamCode("paramCode");

        // Verify the results
        assertNull(result);
    }

    @Test
    public void testGetAllConstantByParamCode() {
        // Setup
        final Map<String, String> expectedResult = new HashMap<>();
        when(mockRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        // Configure ConstantConfigRepository.findByParentParamCode(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamValue("paramValue");
        constantConfig.setParentParamCode("parentParamCode");
        final List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig);
        when(mockConstantConfigRepository.findByParentParamCode("roleCodeGroup")).thenReturn(constantConfigs);

        // Configure ConstantConfigRepository.findAll(...).
        final ConstantConfig constantConfig1 = new ConstantConfig();
        constantConfig1.setId(0L);
        constantConfig1.setParamCode("paramCode");
        constantConfig1.setParamName("paramName");
        constantConfig1.setParamValue("paramValue");
        constantConfig1.setParentParamCode("parentParamCode");
        final List<ConstantConfig> constantConfigs1 = Arrays.asList(constantConfig1);
//        when(mockConstantConfigRepository.findAll((Sort) null)).thenReturn(constantConfigs1);

        // Run the test
        final Map<String, String> result = constantConfigServiceUnderTest.getAllConstantByParamCode("roleCodeGroup");

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetAllConstantByParamCode_ConstantConfigRepositoryFindByParentParamCodeReturnsNoItems() {
        // Setup
        final Map<String, String> expectedResult = new HashMap<>();
        when(mockRedisTemplate.opsForValue()).thenReturn(mockValueOps);
        when(mockConstantConfigRepository.findByParentParamCode("roleCodeGroup")).thenReturn(Collections.emptyList());

        // Configure ConstantConfigRepository.findAll(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamValue("paramValue");
        constantConfig.setParentParamCode("parentParamCode");
        final List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig);
//        when(mockConstantConfigRepository.findAll((Sort) null)).thenReturn(constantConfigs);

        // Run the test
        final Map<String, String> result = constantConfigServiceUnderTest.getAllConstantByParamCode("roleCodeGroup");

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testGetAllConstantByParamCode_ConstantConfigRepositoryFindAllReturnsNoItems() {
        // Setup
        final Map<String, String> expectedResult = new HashMap<>();
        when(mockRedisTemplate.opsForValue()).thenReturn(mockValueOps);

        // Configure ConstantConfigRepository.findByParentParamCode(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamValue("paramValue");
        constantConfig.setParentParamCode("parentParamCode");
        final List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig);
        when(mockConstantConfigRepository.findByParentParamCode("roleCodeGroup")).thenReturn(constantConfigs);

//        when(mockConstantConfigRepository.findAll((Sort) null)).thenReturn(Collections.emptyList());

        // Run the test
        final Map<String, String> result = constantConfigServiceUnderTest.getAllConstantByParamCode("roleCodeGroup");

        // Verify the results
        assertEquals(expectedResult, result);
    }

    @Test
    public void testQueryListByParentParamCode() {
        // Setup
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("paramName");
        constantConfig.setParamValue("paramValue");
        constantConfig.setParentParamCode("parentParamCode");
        final List<ConstantConfig> expectedResult = Arrays.asList(constantConfig);

        // Configure ConstantConfigRepository.findAll(...).
        final ConstantConfig constantConfig1 = new ConstantConfig();
        constantConfig1.setId(0L);
        constantConfig1.setParamCode("paramCode");
        constantConfig1.setParamName("paramName");
        constantConfig1.setParamValue("paramValue");
        constantConfig1.setParentParamCode("parentParamCode");
        final List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig1);
//        when(mockConstantConfigRepository.findAll((Sort) null)).thenReturn(constantConfigs);

        // Run the test
        constantConfigServiceUnderTest.queryListByParentParamCode(
                "parentParamCode");
    }

    @Test
    public void testQueryListByParentParamCode_ConstantConfigRepositoryReturnsNoItems() {
        // Setup
//        when(mockConstantConfigRepository.findAll((Sort) null)).thenReturn(Collections.emptyList());

        // Run the test
        final List<ConstantConfig> result = constantConfigServiceUnderTest.queryListByParentParamCode(
                "parentParamCode");

        // Verify the results
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testGetNameByCodeAndParentCode() {
        // Setup

        // Run the test
        final String str = constantConfigServiceUnderTest.getNameByCodeAndParentCode("", "parentParamCode");

    }

}

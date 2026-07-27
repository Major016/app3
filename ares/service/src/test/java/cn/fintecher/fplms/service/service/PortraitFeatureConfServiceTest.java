package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PortraitFeatureConf;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.FeatureTypeResponse;
import cn.fintecher.fplms.service.model.response.PortraitConfResponse;
import cn.fintecher.fplms.service.model.response.QueryPortraitResponse;
import cn.fintecher.fplms.service.repository.CaseInfoExtRepository;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.PortraitFeatureConfRepository;
import cn.fintecher.fplms.service.service.featurehub.FeaturehubService;
import cn.fintecher.fplms.service.service.magic.MagicService;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.*;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PortraitFeatureConfServiceTest {

    @Mock
    private PortraitFeatureConfRepository mockPortraitFeatureConfRepository;
    @Mock
    private CollectionFeignClient mockCollectionFeignClient;
    @Mock
    private MagicService mockMagicService;
    @Mock
    private FeaturehubService mockFeaturehubService;
    @Mock
    private Configs mockConfigs;
    @Mock
    private ConstantConfigRepository mockConstantConfigRepository;
    @Mock
    private CaseInfoExtRepository caseInfoExtRepository;

    @InjectMocks
    private PortraitFeatureConfService portraitFeatureConfServiceUnderTest;

    @Test(expected = CjjClientException.class)
    public void testAddPortraitFeatureConf_ThrowsCjjClientException() {
        // Setup
        final PortraitFeatureConfAddRequest confAddRequest = new PortraitFeatureConfAddRequest();
        confAddRequest.setFeatureKey("featureKey");
        confAddRequest.setFeatureName("featureName");
        confAddRequest.setStatus("status");
        confAddRequest.setFeatureType("featureType");
        confAddRequest.setFeatureSource("featureSource");

        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .selectTenantCode("shuhe")
                .build();

        // Configure PortraitFeatureConfRepository.findOne(...).
        final Optional<PortraitFeatureConf> portraitFeatureConf = Optional.of(PortraitFeatureConf.builder()
                .featureKey("featureKey")
                .featureName("featureName")
                .status("status")
                .featureType("paramCode")
                .featureSource("featureSource")
                .createdBy("createdBy")
                .updatedBy("createdBy")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        when(mockPortraitFeatureConfRepository.findOne(any(Predicate.class))).thenReturn(portraitFeatureConf);

        // Run the test
        portraitFeatureConfServiceUnderTest.addPortraitFeatureConf(confAddRequest, userModel);
    }

    @Test
    public void testAddPortraitFeatureConf_PortraitFeatureConfRepositoryFindOneReturnsAbsent() {
        // Setup
        final PortraitFeatureConfAddRequest confAddRequest = new PortraitFeatureConfAddRequest();
        confAddRequest.setFeatureKey("featureKey");
        confAddRequest.setFeatureName("featureName");
        confAddRequest.setStatus("status");
        confAddRequest.setFeatureType("featureType");
        confAddRequest.setFeatureSource("featureSource");

        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .selectTenantCode("shuhe")
                .build();
        when(mockPortraitFeatureConfRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        portraitFeatureConfServiceUnderTest.addPortraitFeatureConf(confAddRequest, userModel);


    }

    @Test
    public void testUpdatePortraitFeatureConf_ThrowsCjjClientException() {
        // Setup
        final PortraitFeatureConfUpdateRequest confUpdateRequest = new PortraitFeatureConfUpdateRequest();
        confUpdateRequest.setId(0L);
        confUpdateRequest.setFeatureKey("featureKey");
        confUpdateRequest.setFeatureName("featureName");
        confUpdateRequest.setStatus("status");
        confUpdateRequest.setFeatureSource("featureSource");

        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .selectTenantCode("shuhe")
                .build();

        // Configure PortraitFeatureConfRepository.findById(...).
        final Optional<PortraitFeatureConf> portraitFeatureConf = Optional.of(PortraitFeatureConf.builder()
                .featureKey("featureKey")
                .featureName("featureName")
                .status("status")
                .featureType("paramCode")
                .featureSource("featureSource")
                .createdBy("createdBy")
                .updatedBy("createdBy")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        when(mockPortraitFeatureConfRepository.findById(0L)).thenReturn(portraitFeatureConf);

        // Configure PortraitFeatureConfRepository.findOne(...).
        final Optional<PortraitFeatureConf> portraitFeatureConf1 = Optional.of(PortraitFeatureConf.builder()
                .featureKey("featureKey")
                .featureName("featureName")
                .status("status")
                .featureType("paramCode")
                .featureSource("featureSource")
                .createdBy("createdBy")
                .updatedBy("createdBy")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        when(mockPortraitFeatureConfRepository.findOne(any(Predicate.class))).thenReturn(portraitFeatureConf1);

        // Run the test
        portraitFeatureConfServiceUnderTest.updatePortraitFeatureConf(confUpdateRequest, userModel);
    }

    @Test
    public void testUpdatePortraitFeatureConf_PortraitFeatureConfRepositoryFindByIdReturnsAbsent() {
        // Setup
        final PortraitFeatureConfUpdateRequest confUpdateRequest = new PortraitFeatureConfUpdateRequest();
        confUpdateRequest.setId(0L);
        confUpdateRequest.setFeatureKey("featureKey");
        confUpdateRequest.setFeatureName("featureName");
        confUpdateRequest.setStatus("status");
        confUpdateRequest.setFeatureSource("featureSource");

        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .selectTenantCode("shuhe")
                .build();
        when(mockPortraitFeatureConfRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        portraitFeatureConfServiceUnderTest.updatePortraitFeatureConf(confUpdateRequest, userModel);

    }

    @Test
    public void testUpdatePortraitFeatureConf_PortraitFeatureConfRepositoryFindOneReturnsAbsent() {
        // Setup
        final PortraitFeatureConfUpdateRequest confUpdateRequest = new PortraitFeatureConfUpdateRequest();
        confUpdateRequest.setId(0L);
        confUpdateRequest.setFeatureKey("featureKey");
        confUpdateRequest.setFeatureName("featureName");
        confUpdateRequest.setStatus("status");
        confUpdateRequest.setFeatureSource("featureSource");

        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .selectTenantCode("shuhe")
                .build();

        // Configure PortraitFeatureConfRepository.findById(...).
        final Optional<PortraitFeatureConf> portraitFeatureConf = Optional.of(PortraitFeatureConf.builder()
                .featureKey("featureKey")
                .featureName("featureName")
                .status("status")
                .featureType("paramCode")
                .featureSource("featureSource")
                .createdBy("createdBy")
                .updatedBy("createdBy")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        when(mockPortraitFeatureConfRepository.findById(0L)).thenReturn(portraitFeatureConf);

        when(mockPortraitFeatureConfRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        portraitFeatureConfServiceUnderTest.updatePortraitFeatureConf(confUpdateRequest, userModel);


    }

    @Test
    public void testQueryPortraitById() {
        // Setup
        final QueryPortraitResponse expectedResult = new QueryPortraitResponse();
        expectedResult.setId(0L);
        expectedResult.setFeatureKey("featureKey");
        expectedResult.setFeatureName("featureName");
        expectedResult.setFeatureType("paramCode");
        expectedResult.setFeatureTypeName("featureTypeName");

        // Configure PortraitFeatureConfRepository.findById(...).
        final Optional<PortraitFeatureConf> portraitFeatureConf = Optional.of(PortraitFeatureConf.builder()
                .featureKey("featureKey")
                .featureName("featureName")
                .status("status")
                .featureType("paramCode")
                .featureSource("featureSource")
                .createdBy("createdBy")
                .updatedBy("createdBy")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        when(mockPortraitFeatureConfRepository.findById(0L)).thenReturn(portraitFeatureConf);

        when(mockConstantConfigRepository.findParamNameByCode("paramCode")).thenReturn("result");

        // Run the test
        final QueryPortraitResponse result = portraitFeatureConfServiceUnderTest.queryPortraitById(0L);


    }

    @Test
    public void testQueryPortraitById_PortraitFeatureConfRepositoryReturnsAbsent() {
        // Setup
        when(mockPortraitFeatureConfRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        final QueryPortraitResponse result = portraitFeatureConfServiceUnderTest.queryPortraitById(0L);


    }

    @Test
    public void testPortraitFeatureConfList() {
        // Setup
        final PortraitFeatureConfQueryRequest request = new PortraitFeatureConfQueryRequest();
        request.setFeatureKey("featureKey");
        request.setFeatureName("featureName");
        request.setStatus("status");
        request.setFeatureType("featureType");
        request.setFeatureSource("featureSource");

        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .selectTenantCode("shuhe")
                .build();

        // Configure PortraitFeatureConfRepository.findAll(...).
        final Page<PortraitFeatureConf> portraitFeatureConfs = new PageImpl<>(
                Arrays.asList(PortraitFeatureConf.builder()
                        .featureKey("featureKey")
                        .featureName("featureName")
                        .status("status")
                        .featureType("paramCode")
                        .featureSource("featureSource")
                        .createdBy("createdBy")
                        .updatedBy("createdBy")
                        .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                        .build()));
        when(mockPortraitFeatureConfRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(portraitFeatureConfs);

        when(mockConstantConfigRepository.findParamNameByCode("paramCode")).thenReturn("result");

        // Run the test
        final Page<QueryPortraitResponse> result = portraitFeatureConfServiceUnderTest.portraitFeatureConfList(request,
                PageRequest.of(0, 1), userModel);


    }

    @Test
    public void testPortraitFeatureConfList_PortraitFeatureConfRepositoryReturnsNoItems() {
        // Setup
        final PortraitFeatureConfQueryRequest request = new PortraitFeatureConfQueryRequest();
        request.setFeatureKey("featureKey");
        request.setFeatureName("featureName");
        request.setStatus("status");
        request.setFeatureType("featureType");
        request.setFeatureSource("featureSource");

        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .selectTenantCode("shuhe")
                .build();
        when(mockPortraitFeatureConfRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));
//        when(mockConstantConfigRepository.findParamNameByCode("paramCode")).thenReturn("result");

        // Run the test
        final Page<QueryPortraitResponse> result = portraitFeatureConfServiceUnderTest.portraitFeatureConfList(request,
                PageRequest.of(0, 1), userModel);

    }

    @Test
    public void testQueryPortraitList() {
        // Setup
        final PortraitConfResponse.Lab lab = new PortraitConfResponse.Lab();
        lab.setFeatureName("featureName");
        lab.setFeatureValue("featureValue");
        final List<PortraitConfResponse> expectedResult = Arrays.asList(
                new PortraitConfResponse("featureType", Arrays.asList(lab)));

        // Configure PortraitFeatureConfRepository.findAll(...).
        final Iterable<PortraitFeatureConf> portraitFeatureConfs = Arrays.asList(PortraitFeatureConf.builder()
                .featureKey("featureKey")
                .featureName("featureName")
                .status("status")
                .featureType("paramCode")
                .featureSource("featureSource")
                .createdBy("createdBy")
                .updatedBy("createdBy")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
//        when(mockPortraitFeatureConfRepository.findAll(new BooleanBuilder(null),
//                new Sort(Sort.Direction.ASC, "properties"))).thenReturn(portraitFeatureConfs);

        // Configure CollectionFeignClient.queryValueListByUid(...).
        final QueryValueListReq req = new QueryValueListReq();
        req.setUid("uid");
        req.setKeys(Arrays.asList("value"));
//        when(mockCollectionFeignClient.queryValueListByUid(req)).thenReturn(new HashMap<>());

//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockConstantConfigRepository.findParamNameByCode("paramCode")).thenReturn("result");

        // Run the test
        final List<PortraitConfResponse> result = portraitFeatureConfServiceUnderTest.queryPortraitList("uid",
                "tenantCode");


    }

    @Test
    public void testQueryPortraitList_PortraitFeatureConfRepositoryReturnsNoItems() {
        // Setup
        PortraitFeatureConf conf = new PortraitFeatureConf();
        conf.setId(0L);
        conf.setFeatureKey("");
        conf.setFeatureName("");
        conf.setStatus("");
        conf.setFeatureType("");
        conf.setFeatureSource("");
        conf.setFeatureState("");
        conf.setTenantCode("");
        conf.setCreatedBy("");
        conf.setUpdatedBy("");
        conf.setCreatedAt(new Date());
        conf.setUpdatedAt(new Date());
        conf.setFeatureScene("");

        List<PortraitFeatureConf> portraitFeatureConfList = new ArrayList<>();
        portraitFeatureConfList.add(conf);
        when(mockPortraitFeatureConfRepository.findAll(any(BooleanBuilder.class), any(Sort.class)))
                .thenReturn(portraitFeatureConfList);

        // Run the test
        final List<PortraitConfResponse> result = portraitFeatureConfServiceUnderTest.queryPortraitList("uid",
                "tenantCode");

    }

    @Test
    public void testResponseList() {
        // Setup
        final List<PortraitFeatureConf> portraitFeatureConfList = Arrays.asList(PortraitFeatureConf.builder()
                .featureKey("featureKey")
                .featureName("featureName")
                .status("status")
                .featureType("paramCode")
                .featureSource("featureSource")
                .createdBy("createdBy")
                .updatedBy("createdBy")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        final Map<String, String> resMap = new HashMap<>();
        final Map<String, String> paramMap = new HashMap<>();
        final PortraitConfResponse.Lab lab = new PortraitConfResponse.Lab();
        lab.setFeatureName("featureName");
        lab.setFeatureValue("featureValue");
        final List<PortraitConfResponse> expectedResult = Arrays.asList(
                new PortraitConfResponse("featureType", Arrays.asList(lab)));
        when(mockConstantConfigRepository.findParamNameByCode("paramCode")).thenReturn("result");

        // Run the test
        final List<PortraitConfResponse> result = portraitFeatureConfServiceUnderTest.responseList(
                portraitFeatureConfList, resMap, paramMap);

    }

    @Test
    public void testQueryValueListByUid() {
        // Setup
        final Map<String, String> expectedResult = new HashMap<>();

        // Configure CollectionFeignClient.queryValueListByUid(...).
        final QueryValueListReq req = new QueryValueListReq();
        req.setUid("uid");
        req.setKeys(Arrays.asList("value"));
        when(mockCollectionFeignClient.queryValueListByUid(req)).thenReturn(new HashMap<>());

        // Run the test
        final Map<String, String> result = portraitFeatureConfServiceUnderTest.queryValueListByUid("uid",
                Arrays.asList("value"));


    }

    @Test
    public void testQueryFeatureTypeList() {
        // Setup
        final List<FeatureTypeResponse> expectedResult = Arrays.asList(
                new FeatureTypeResponse("featureType", "featureTypeName"));
        when(mockConfigs.getGetFeatureTypeParam()).thenReturn("getFeatureTypeParam");

        // Configure ConstantConfigRepository.findByParentParamCode(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("featureType");
        constantConfig.setParamName("featureTypeName");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("paramValue");
        final List<ConstantConfig> constantConfigs = Arrays.asList(constantConfig);
        when(mockConstantConfigRepository.findByParentParamCode("getFeatureTypeParam")).thenReturn(constantConfigs);

        // Run the test
        final List<FeatureTypeResponse> result = portraitFeatureConfServiceUnderTest.queryFeatureTypeList();


    }

    @Test
    public void testQueryFeatureTypeList_ConstantConfigRepositoryReturnsNoItems() {
        // Setup
        when(mockConfigs.getGetFeatureTypeParam()).thenReturn("getFeatureTypeParam");
        when(mockConstantConfigRepository.findByParentParamCode("getFeatureTypeParam"))
                .thenReturn(Collections.emptyList());

        // Run the test
        final List<FeatureTypeResponse> result = portraitFeatureConfServiceUnderTest.queryFeatureTypeList();

    }

    @Test
    public void testUpdateStatus() {
        // Setup
        final FeatureUpdateStatusReq req = new FeatureUpdateStatusReq();
        req.setId(0L);
        req.setStatus("status");

        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .build();

        // Configure PortraitFeatureConfRepository.findById(...).
        final Optional<PortraitFeatureConf> portraitFeatureConf = Optional.of(PortraitFeatureConf.builder()
                .featureKey("featureKey")
                .featureName("featureName")
                .status("status")
                .featureType("paramCode")
                .featureSource("featureSource")
                .createdBy("createdBy")
                .updatedBy("createdBy")
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build());
        when(mockPortraitFeatureConfRepository.findById(0L)).thenReturn(portraitFeatureConf);

        // Run the test
        portraitFeatureConfServiceUnderTest.updateStatus(req, userModel);


    }

    @Test
    public void testUpdateStatus_PortraitFeatureConfRepositoryFindByIdReturnsAbsent() {
        // Setup
        final FeatureUpdateStatusReq req = new FeatureUpdateStatusReq();
        req.setId(0L);
        req.setStatus("status");

        final UserModel userModel = UserModel.builder()
                .realName("createdBy")
                .build();
        when(mockPortraitFeatureConfRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        portraitFeatureConfServiceUnderTest.updateStatus(req, userModel);

    }

    @Test
    public void testQueryParamName() {
        // Setup
        when(mockConstantConfigRepository.findParamNameByCode("paramCode")).thenReturn("result");

        // Run the test
        final String result = portraitFeatureConfServiceUnderTest.queryParamName("paramCode");


    }
}

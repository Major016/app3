package cn.fintecher.fplms.service.service;

import cn.caijiajia.listhub.common.req.BatchGetContentListByConditionReq;
import cn.caijiajia.listhub.feignclient.ListhubApiFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PlcAlarmLog;
import cn.fintecher.fplms.entity.domain.PlcRedAlert;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.FQZCodeConfig;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.PlcRedModel;
import cn.fintecher.fplms.service.model.request.AddRedAlertRequest;
import cn.fintecher.fplms.service.model.request.DelRedAlertRequest;
import cn.fintecher.fplms.service.model.request.ModelRedAlertRequest;
import cn.fintecher.fplms.service.model.response.RedAlertResponse;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.PlcAlarmLogRepository;
import cn.fintecher.fplms.service.repository.PlcRedAlertRepository;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PlcRedAlertServiceTest {

    @Mock
    private PlcRedAlertRepository mockPlcRedAlertRepository;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private ConstantConfigRepository mockConstantConfigRepository;
    @Mock
    private SwitchConfigs mockSwitchConfigs;
    @Mock
    private Configs mockConfigs;
    @Mock
    private ListhubApiFeignClient mockListhubApiFeignClient;
    @Mock
    private PlcAlarmLogRepository mockPlcAlarmLogRepository;

    @InjectMocks
    private PlcRedAlertService plcRedAlertServiceUnderTest;

    @Test(expected = CjjClientException.class)
    public void testSaveRedAlert_ThrowsCjjClientException() {
        // Setup
        final AddRedAlertRequest request = new AddRedAlertRequest();
        request.setContValue("contValue");
        request.setUnitName("unitName");
        request.setAgilityType("agilityType");
        request.setFromSource("fromSource");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();

        // Configure PlcRedAlertRepository.findOne(...).
        final PlcRedAlert plcRedAlert1 = new PlcRedAlert();
        plcRedAlert1.setId(0L);
        plcRedAlert1.setContValue("contValue");
        plcRedAlert1.setUnitName("unitName");
        plcRedAlert1.setAgilityType("agilityType");
        plcRedAlert1.setFromSource("fromSource");
        plcRedAlert1.setCperatorId(0L);
        plcRedAlert1.setCreatedRealName("userName");
        plcRedAlert1.setUpdatedId(0L);
        plcRedAlert1.setUpdatedRealName("userName");
        plcRedAlert1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert1.setDeleteStatus("0");
        final Optional<PlcRedAlert> plcRedAlert = Optional.of(plcRedAlert1);
//        when(mockPlcRedAlertRepository.findOne(new BooleanBuilder(null))).thenReturn(plcRedAlert);

        // Run the test
        plcRedAlertServiceUnderTest.saveRedAlert(request, userModel);
    }

    @Test
    public void testSaveRedAlert_PlcRedAlertRepositoryFindOneReturnsAbsent() {
        // Setup
        final AddRedAlertRequest request = new AddRedAlertRequest();
        request.setContValue("13788889999");
        request.setUnitName("unitName");
        request.setAgilityType("agilityType");
        request.setFromSource("fromSource");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        when(mockPlcRedAlertRepository.findOne(any(Predicate.class))).thenReturn(Optional.empty());

        // Run the test
        plcRedAlertServiceUnderTest.saveRedAlert(request, userModel);


    }

    @Test
    public void testDelredAlert() {
        // Setup
        final DelRedAlertRequest request = new DelRedAlertRequest();
        request.setIds("1,2");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();

        // Configure PlcRedAlertRepository.findAllById(...).
        final PlcRedAlert plcRedAlert = new PlcRedAlert();
        plcRedAlert.setId(0L);
        plcRedAlert.setContValue("contValue");
        plcRedAlert.setUnitName("unitName");
        plcRedAlert.setAgilityType("agilityType");
        plcRedAlert.setFromSource("fromSource");
        plcRedAlert.setCperatorId(0L);
        plcRedAlert.setCreatedRealName("userName");
        plcRedAlert.setUpdatedId(0L);
        plcRedAlert.setUpdatedRealName("userName");
        plcRedAlert.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setDeleteStatus("0");
        final List<PlcRedAlert> plcRedAlerts = Arrays.asList(plcRedAlert);
        when(mockPlcRedAlertRepository.findAllById(anyList())).thenReturn(plcRedAlerts);

        // Run the test
        plcRedAlertServiceUnderTest.delredAlert(request, userModel);


    }

    @Test
    public void testDelredAlert_PlcRedAlertRepositoryFindAllByIdReturnsNoItems() {
        // Setup
        final DelRedAlertRequest request = new DelRedAlertRequest();
        request.setIds("1,2");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        when(mockPlcRedAlertRepository.findAllById(anyList())).thenReturn(Collections.emptyList());

        // Run the test
        plcRedAlertServiceUnderTest.delredAlert(request, userModel);


    }

    @Test
    public void testAddolad() {
        // Setup
        final PlcRedModel plcRedModel = new PlcRedModel();
        plcRedModel.setId(0L);
        plcRedModel.setContValue("contValue");
        plcRedModel.setUnitName("unitName");
        plcRedModel.setAgilityType("agilityType");
        plcRedModel.setFromSource("fromSource");
        final List<PlcRedModel> plcRedModels = Arrays.asList(plcRedModel);
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();

        // Configure PlcRedAlertRepository.findByContValueAndUnitNameAndDeleteStatus(...).
        final PlcRedAlert plcRedAlert = new PlcRedAlert();
        plcRedAlert.setId(0L);
        plcRedAlert.setContValue("contValue");
        plcRedAlert.setUnitName("unitName");
        plcRedAlert.setAgilityType("agilityType");
        plcRedAlert.setFromSource("fromSource");
        plcRedAlert.setCperatorId(0L);
        plcRedAlert.setCreatedRealName("userName");
        plcRedAlert.setUpdatedId(0L);
        plcRedAlert.setUpdatedRealName("userName");
        plcRedAlert.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setDeleteStatus("0");
        when(mockPlcRedAlertRepository.findByContValueAndUnitNameAndDeleteStatus("contValue", "unitName",
                "0")).thenReturn(plcRedAlert);

        // Configure ConstantConfigRepository.findOne(...).
        final ConstantConfig constantConfig1 = new ConstantConfig();
        constantConfig1.setId(0L);
        constantConfig1.setParamCode("paramCode");
        constantConfig1.setParamName("paramName");
        constantConfig1.setParamStatus(0);
        constantConfig1.setParamValue("paramValue");
        final Optional<ConstantConfig> constantConfig = Optional.of(constantConfig1);
//        when(mockConstantConfigRepository.findOne(new BooleanBuilder(null))).thenReturn(constantConfig);

        // Run the test
        plcRedAlertServiceUnderTest.addolad(plcRedModels, userModel);


    }


    @Test
    public void testAddolad_ConstantConfigRepositoryReturnsAbsent() {
        // Setup
        final PlcRedModel plcRedModel = new PlcRedModel();
        plcRedModel.setId(0L);
        plcRedModel.setContValue("contValue");
        plcRedModel.setUnitName("unitName");
        plcRedModel.setAgilityType("agilityType");
        plcRedModel.setFromSource("fromSource");
        final List<PlcRedModel> plcRedModels = Arrays.asList(plcRedModel);
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();

        // Configure PlcRedAlertRepository.findByContValueAndUnitNameAndDeleteStatus(...).
        final PlcRedAlert plcRedAlert = new PlcRedAlert();
        plcRedAlert.setId(0L);
        plcRedAlert.setContValue("contValue");
        plcRedAlert.setUnitName("unitName");
        plcRedAlert.setAgilityType("agilityType");
        plcRedAlert.setFromSource("fromSource");
        plcRedAlert.setCperatorId(0L);
        plcRedAlert.setCreatedRealName("userName");
        plcRedAlert.setUpdatedId(0L);
        plcRedAlert.setUpdatedRealName("userName");
        plcRedAlert.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setDeleteStatus("0");
        when(mockPlcRedAlertRepository.findByContValueAndUnitNameAndDeleteStatus("contValue", "unitName",
                "0")).thenReturn(plcRedAlert);

//        when(mockConstantConfigRepository.findOne(new BooleanBuilder(null))).thenReturn(Optional.empty());

        // Run the test
        plcRedAlertServiceUnderTest.addolad(plcRedModels, userModel);


    }

    @Test
    public void testModelRedAlert() {
        // Setup
        final ModelRedAlertRequest request = new ModelRedAlertRequest();
        request.setId(0L);
        request.setUnitName("unitName");
        request.setAgilityType("agilityType");
        request.setFromSource("fromSource");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();

        // Configure PlcRedAlertRepository.findById(...).
        final PlcRedAlert plcRedAlert1 = new PlcRedAlert();
        plcRedAlert1.setId(0L);
        plcRedAlert1.setContValue("contValue");
        plcRedAlert1.setUnitName("unitName");
        plcRedAlert1.setAgilityType("agilityType");
        plcRedAlert1.setFromSource("fromSource");
        plcRedAlert1.setCperatorId(0L);
        plcRedAlert1.setCreatedRealName("userName");
        plcRedAlert1.setUpdatedId(0L);
        plcRedAlert1.setUpdatedRealName("userName");
        plcRedAlert1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert1.setDeleteStatus("0");
        final Optional<PlcRedAlert> plcRedAlert = Optional.of(plcRedAlert1);
        when(mockPlcRedAlertRepository.findById(0L)).thenReturn(plcRedAlert);

        // Run the test
        plcRedAlertServiceUnderTest.modelRedAlert(request, userModel);


    }

    @Test(expected = NoSuchElementException.class)
    public void testModelRedAlert_PlcRedAlertRepositoryFindByIdReturnsAbsent() {
        // Setup
        final ModelRedAlertRequest request = new ModelRedAlertRequest();
        request.setId(0L);
        request.setUnitName("unitName");
        request.setAgilityType("agilityType");
        request.setFromSource("fromSource");

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        when(mockPlcRedAlertRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        plcRedAlertServiceUnderTest.modelRedAlert(request, userModel);
    }

    @Test
    public void testListRedalert() {
        // Setup
        // Configure PlcRedAlertRepository.findAll(...).
        final PlcRedAlert plcRedAlert = new PlcRedAlert();
        plcRedAlert.setId(0L);
        plcRedAlert.setContValue("13788889999");
        plcRedAlert.setUnitName("unitName");
        plcRedAlert.setAgilityType("agilityType");
        plcRedAlert.setFromSource("fromSource");
        plcRedAlert.setCperatorId(0L);
        plcRedAlert.setCreatedRealName("userName");
        plcRedAlert.setUpdatedId(0L);
        plcRedAlert.setUpdatedRealName("userName");
        plcRedAlert.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setDeleteStatus("0");
        final Page<PlcRedAlert> plcRedAlerts = new PageImpl<>(Arrays.asList(plcRedAlert));
        when(mockPlcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(plcRedAlerts);

        // Configure ModelMapper.map(...).
        final RedAlertResponse redAlertResponse = new RedAlertResponse();
        redAlertResponse.setId(0L);
        redAlertResponse.setContValue("contValue");
        redAlertResponse.setUnitName("unitName");
        redAlertResponse.setAgilityType("agilityType");
        redAlertResponse.setFromSource("fromSource");
        final List<RedAlertResponse> redAlertResponses = Arrays.asList(redAlertResponse);
        final PlcRedAlert plcRedAlert1 = new PlcRedAlert();
        plcRedAlert1.setId(0L);
        plcRedAlert1.setContValue("contValue");
        plcRedAlert1.setUnitName("unitName");
        plcRedAlert1.setAgilityType("agilityType");
        plcRedAlert1.setFromSource("fromSource");
        plcRedAlert1.setCperatorId(0L);
        plcRedAlert1.setCreatedRealName("userName");
        plcRedAlert1.setUpdatedId(0L);
        plcRedAlert1.setUpdatedRealName("userName");
        plcRedAlert1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert1.setDeleteStatus("0");
        final List<PlcRedAlert> source = Arrays.asList(plcRedAlert1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(redAlertResponses);

        // Run the test
        final Page<RedAlertResponse> result = plcRedAlertServiceUnderTest.listRedalert("contValue", "unitName",
                "agilityType", "fromSource", PageRequest.of(0, 1));

    }

    @Test
    public void testListRedalert_PlcRedAlertRepositoryReturnsNoItems() {
        // Setup
        when(mockPlcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final RedAlertResponse redAlertResponse = new RedAlertResponse();
        redAlertResponse.setId(0L);
        redAlertResponse.setContValue("contValue");
        redAlertResponse.setUnitName("unitName");
        redAlertResponse.setAgilityType("agilityType");
        redAlertResponse.setFromSource("fromSource");
        final List<RedAlertResponse> redAlertResponses = Arrays.asList(redAlertResponse);
        final PlcRedAlert plcRedAlert = new PlcRedAlert();
        plcRedAlert.setId(0L);
        plcRedAlert.setContValue("contValue");
        plcRedAlert.setUnitName("unitName");
        plcRedAlert.setAgilityType("agilityType");
        plcRedAlert.setFromSource("fromSource");
        plcRedAlert.setCperatorId(0L);
        plcRedAlert.setCreatedRealName("userName");
        plcRedAlert.setUpdatedId(0L);
        plcRedAlert.setUpdatedRealName("userName");
        plcRedAlert.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setDeleteStatus("0");
        final List<PlcRedAlert> source = Arrays.asList(plcRedAlert);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(redAlertResponses);

        // Run the test
        final Page<RedAlertResponse> result = plcRedAlertServiceUnderTest.listRedalert("contValue", "unitName",
                "agilityType", "fromSource", PageRequest.of(0, 1));

    }

    @Test
    public void testListRedalert_ModelMapperReturnsNoItems() {
        // Setup
        // Configure PlcRedAlertRepository.findAll(...).
        final PlcRedAlert plcRedAlert = new PlcRedAlert();
        plcRedAlert.setId(0L);
        plcRedAlert.setContValue("contValue");
        plcRedAlert.setUnitName("unitName");
        plcRedAlert.setAgilityType("agilityType");
        plcRedAlert.setFromSource("fromSource");
        plcRedAlert.setCperatorId(0L);
        plcRedAlert.setCreatedRealName("userName");
        plcRedAlert.setUpdatedId(0L);
        plcRedAlert.setUpdatedRealName("userName");
        plcRedAlert.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setDeleteStatus("0");
        final Page<PlcRedAlert> plcRedAlerts = new PageImpl<>(Arrays.asList(plcRedAlert));
        when(mockPlcRedAlertRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(plcRedAlerts);

        // Configure ModelMapper.map(...).
        final PlcRedAlert plcRedAlert1 = new PlcRedAlert();
        plcRedAlert1.setId(0L);
        plcRedAlert1.setContValue("contValue");
        plcRedAlert1.setUnitName("unitName");
        plcRedAlert1.setAgilityType("agilityType");
        plcRedAlert1.setFromSource("fromSource");
        plcRedAlert1.setCperatorId(0L);
        plcRedAlert1.setCreatedRealName("userName");
        plcRedAlert1.setUpdatedId(0L);
        plcRedAlert1.setUpdatedRealName("userName");
        plcRedAlert1.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert1.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert1.setDeleteStatus("0");
        final List<PlcRedAlert> source = Arrays.asList(plcRedAlert1);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<RedAlertResponse> result = plcRedAlertServiceUnderTest.listRedalert("contValue", "unitName",
                "agilityType", "fromSource", PageRequest.of(0, 1));

    }

    @Test
    public void testRedAlertExists() {
        // Setup
        when(mockPlcRedAlertRepository.exists(any(Predicate.class))).thenReturn(false);
        when(mockSwitchConfigs.getAresAntiFraudSwitch()).thenReturn(0);

        // Configure Configs.getAresFQZCodeConfig(...).
        final List<FQZCodeConfig> fqzCodeConfigs = Arrays.asList(FQZCodeConfig.builder()
                .configCode("configCode")
                .isOpen(false)
                .build());
//        when(mockConfigs.getAresFQZCodeConfig()).thenReturn(fqzCodeConfigs);

//        when(mockListhubApiFeignClient.batchGetContentListByCondition(
//                new BatchGetContentListByConditionReq(Arrays.asList(), Arrays.asList("value"))))
//                .thenReturn(new HashMap<>());

        // Run the test
        final boolean result = plcRedAlertServiceUnderTest.redAlertExists("mobile");

    }

    @Test
    public void testRedAlertExists_PlcRedAlertRepositoryReturnsTrue() {
        // Setup
        when(mockPlcRedAlertRepository.exists(any(Predicate.class))).thenReturn(true);

        // Run the test
        final boolean result = plcRedAlertServiceUnderTest.redAlertExists("mobile");

    }

    @Test
    public void testRedAlertExists_ConfigsReturnsNoItems() {
        // Setup
        when(mockPlcRedAlertRepository.exists(any(Predicate.class))).thenReturn(false);
        when(mockSwitchConfigs.getAresAntiFraudSwitch()).thenReturn(0);
//        when(mockConfigs.getAresFQZCodeConfig()).thenReturn(Collections.emptyList());

        // Run the test
        final boolean result = plcRedAlertServiceUnderTest.redAlertExists("mobile");

    }

    @Test
    public void testRedAlertFindList() {
        // Setup
        // Configure PlcRedAlertRepository.findByDeleteStatusAndContValueIn(...).
        final PlcRedAlert plcRedAlert = new PlcRedAlert();
        plcRedAlert.setId(0L);
        plcRedAlert.setContValue("contValue");
        plcRedAlert.setUnitName("unitName");
        plcRedAlert.setAgilityType("agilityType");
        plcRedAlert.setFromSource("fromSource");
        plcRedAlert.setCperatorId(0L);
        plcRedAlert.setCreatedRealName("userName");
        plcRedAlert.setUpdatedId(0L);
        plcRedAlert.setUpdatedRealName("userName");
        plcRedAlert.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setDeleteStatus("0");
        final List<PlcRedAlert> plcRedAlerts = Arrays.asList(plcRedAlert);
        when(mockPlcRedAlertRepository.findByDeleteStatusAndContValueIn("0", Arrays.asList("value")))
                .thenReturn(plcRedAlerts);

        when(mockSwitchConfigs.getAresAntiFraudSwitch()).thenReturn(0);

        // Configure Configs.getAresFQZCodeConfig(...).
        final List<FQZCodeConfig> fqzCodeConfigs = Arrays.asList(FQZCodeConfig.builder()
                .configCode("configCode")
                .isOpen(false)
                .build());
//        when(mockConfigs.getAresFQZCodeConfig()).thenReturn(fqzCodeConfigs);

//        when(mockListhubApiFeignClient.batchGetContentListByCondition(
//                new BatchGetContentListByConditionReq(Arrays.asList(), Arrays.asList("value"))))
//                .thenReturn(new HashMap<>());

        // Run the test
        final List<String> result = plcRedAlertServiceUnderTest.redAlertFindList(Arrays.asList("value"));

    }

    @Test
    public void testRedAlertFindList_PlcRedAlertRepositoryReturnsNoItems() {
        // Setup
        when(mockPlcRedAlertRepository.findByDeleteStatusAndContValueIn("0", Arrays.asList("value")))
                .thenReturn(Collections.emptyList());
        when(mockSwitchConfigs.getAresAntiFraudSwitch()).thenReturn(0);

        // Configure Configs.getAresFQZCodeConfig(...).
        final List<FQZCodeConfig> fqzCodeConfigs = Arrays.asList(FQZCodeConfig.builder()
                .configCode("configCode")
                .isOpen(false)
                .build());
//        when(mockConfigs.getAresFQZCodeConfig()).thenReturn(fqzCodeConfigs);

//        when(mockListhubApiFeignClient.batchGetContentListByCondition(
//                new BatchGetContentListByConditionReq(Arrays.asList(), Arrays.asList("value"))))
//                .thenReturn(new HashMap<>());

        // Run the test
        final List<String> result = plcRedAlertServiceUnderTest.redAlertFindList(Arrays.asList("value"));

    }

    @Test
    public void testRedAlertFindList_ConfigsReturnsNoItems() {
        // Setup
        // Configure PlcRedAlertRepository.findByDeleteStatusAndContValueIn(...).
        final PlcRedAlert plcRedAlert = new PlcRedAlert();
        plcRedAlert.setId(0L);
        plcRedAlert.setContValue("contValue");
        plcRedAlert.setUnitName("unitName");
        plcRedAlert.setAgilityType("agilityType");
        plcRedAlert.setFromSource("fromSource");
        plcRedAlert.setCperatorId(0L);
        plcRedAlert.setCreatedRealName("userName");
        plcRedAlert.setUpdatedId(0L);
        plcRedAlert.setUpdatedRealName("userName");
        plcRedAlert.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcRedAlert.setDeleteStatus("0");
        final List<PlcRedAlert> plcRedAlerts = Arrays.asList(plcRedAlert);
        when(mockPlcRedAlertRepository.findByDeleteStatusAndContValueIn("0", Arrays.asList("value")))
                .thenReturn(plcRedAlerts);

        when(mockSwitchConfigs.getAresAntiFraudSwitch()).thenReturn(0);
//        when(mockConfigs.getAresFQZCodeConfig()).thenReturn(Collections.emptyList());

        // Run the test
        final List<String> result = plcRedAlertServiceUnderTest.redAlertFindList(Arrays.asList("value"));

    }

    @Test
    public void testSaveAlarmLog() {
        // Setup
        // Run the test
        plcRedAlertServiceUnderTest.saveAlarmLog("businessName", "alarmType");


    }
}

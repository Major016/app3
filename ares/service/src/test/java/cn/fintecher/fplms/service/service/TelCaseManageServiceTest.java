package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.entity.managentment.MobileAccount;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.InfoconverterFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.PageResponse;
import cn.fintecher.fplms.service.model.response.TelAllCasePoolResponse;
import cn.fintecher.fplms.service.model.response.TelPersonalCasePoolResponse;
import cn.fintecher.fplms.service.repository.*;
import com.querydsl.core.types.Predicate;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.data.domain.*;

import java.lang.reflect.Type;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import org.junit.*;
import static org.junit.Assert.*;

import cn.fintecher.fplms.service.model.response.TelSettleCasePoolResponse;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.service.model.QueueResponse;
import cn.fintecher.fplms.service.model.response.CaseTransferModel;

@RunWith(MockitoJUnitRunner.class)
public class TelCaseManageServiceTest {



    @Mock
    private Configs configs;

    @Mock
    private PTPService ptpService;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @InjectMocks
    private TelCaseManageService telCaseManageService;


    @Mock
    private ModelMapper modelMapper;

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private InfoconverterFeignClient infoconverterFeignClient;

    @Mock
    private PersonalContactRepository personalContactRepository;

    @Mock
    private CaseInfoRecordService caseInfoRecordService;

    @Mock
    private ConstantConfigRepository constantConfigRepository;

    @Mock
    private RuleCodeRepository ruleCodeRepository;

    @Mock
    private TelCaseTransferService telCaseTransferService;



    @Test
    public void stopCasePool() {
        Pageable pageable = PageRequest.of(1,2);
        TelStopCasePoolRequestBaseBase telAllCasePoolRequest = new TelStopCasePoolRequestBaseBase();
        UserModel userModel = new UserModel();
        List<CaseInfo> caseInfoList = new ArrayList<>();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("123");
        caseInfoList.add(caseInfo);
        Page<CaseInfo> caseInfoPage = new PageImpl<CaseInfo>(caseInfoList, pageable, caseInfoList.size());

        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(caseInfoPage);

        Type type = new TypeToken<List<TelAllCasePoolResponse>>() {
        }.getType();
        List<TelAllCasePoolResponse> telAllCasePoolResponses =  new ArrayList<>();
        TelAllCasePoolResponse telAllCasePoolResponse = new TelAllCasePoolResponse();
        telAllCasePoolResponses.add(telAllCasePoolResponse);
        when(modelMapper.map(caseInfoPage.getContent(), type)).thenReturn(telAllCasePoolResponses);



        telCaseManageService.stopCasePool(pageable,telAllCasePoolRequest,userModel);
    }

    @Test
    public void queryCaseNumber() {
        TelPersonalCasePoolRequestBaseBase telPersonalCasePoolRequest = new TelPersonalCasePoolRequestBaseBase();
        telPersonalCasePoolRequest.setUid("123");
        telPersonalCasePoolRequest.setCaseNumber("123");
        telPersonalCasePoolRequest.setFromRouteNo("123");
        telPersonalCasePoolRequest.setFakeMobile("123");

        UserModel userModel = null;
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("123");

        when(caseInfoRepository.findByUid(telPersonalCasePoolRequest.getUid())).thenReturn(null);

        when(caseInfoRepository.findByCaseNumber(telPersonalCasePoolRequest.getCaseNumber())).thenReturn(caseInfo);

        when(configs.getCcRouteNo()).thenReturn("123,456");

        when(infoconverterFeignClient.getRealMobile(telPersonalCasePoolRequest.getFakeMobile())).thenReturn("13788889999");

        List<PersonalContact> personalContacts = new ArrayList<>();
        PersonalContact personalContact = new PersonalContact();
        personalContact.setId(1L);
        personalContacts.add(personalContact);
        when(personalContactRepository.findByCaseNumberAndContValue(any(), any())).thenReturn(personalContacts);

        telCaseManageService.queryCaseNumber(telPersonalCasePoolRequest, userModel);
    }



    @Test
    public void queryCaseNumberStatus() {
        TelPersonalCasePoolRequestBaseBase telPersonalCasePoolRequest = new TelPersonalCasePoolRequestBaseBase();
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);
        telPersonalCasePoolRequest.setCaseNumber("123");

        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("123");

        when(caseInfoRepository.findByCaseNumber(telPersonalCasePoolRequest.getCaseNumber())).thenReturn(caseInfo);

        when(caseInfoRecordRepository.exists(any(Predicate.class))).thenReturn(true);


        telCaseManageService.queryCaseNumberStatus(telPersonalCasePoolRequest, userModel);

    }

    @Test
    public void settleCasePool() {
        TelCaseManageService t = new TelCaseManageService();
        Pageable pageable = PageRequest.of(1,2);
        TelSettleCasePoolRequestBaseBase telSettleCasePoolRequest = new TelSettleCasePoolRequestBaseBase();
        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode("shuhe");

        List<CaseInfo> caseInfoList = new ArrayList<>();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setCaseNumber("123");
        caseInfoList.add(caseInfo);
        Page<CaseInfo> caseInfoPage = new PageImpl<CaseInfo>(caseInfoList, pageable, caseInfoList.size());

        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(caseInfoPage);

        Type type = new TypeToken<List<TelSettleCasePoolResponse>>() {
        }.getType();
        List<TelSettleCasePoolResponse> telSettleCasePoolResponses = new ArrayList<>();
        TelSettleCasePoolResponse telSettleCasePoolResponse = new TelSettleCasePoolResponse();
        telSettleCasePoolResponses.add(telSettleCasePoolResponse);
        when(modelMapper.map(caseInfoPage.getContent(), type)).thenReturn(telSettleCasePoolResponses);

        telCaseManageService.settleCasePool(pageable, telSettleCasePoolRequest, userModel);

    }

    @Test
    public void findQueuesByQueueType() {
        List<RuleCategory> categoryList = new ArrayList<>();

        categoryList.add(RuleCategory.TEL);


        RuleCode ruleCode = new RuleCode();
        Iterable<RuleCode> all = Arrays.asList(ruleCode);
        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(all);

        Type listType = new TypeToken<List<QueueResponse>>() {
        }.getType();

        List<QueueResponse> queueResponse = new ArrayList<>();

        when(modelMapper.map(all, listType)).thenReturn(queueResponse);




        telCaseManageService.findQueuesByQueueType(categoryList);

    }

    @Test
    public void getQueueInfo() {
        Long queueId = 123L;
        RuleCode ruleCode = new RuleCode();
        when(ruleCodeRepository.findById(queueId)).thenReturn(Optional.of(ruleCode));
        telCaseManageService.getQueueInfo(queueId);

    }

    @Test
    public void telTransferCaseNext() {
        TransferCaseRequest request = new TransferCaseRequest();
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);
        request.setIsFullData(true);
        TelTeamCasePoolRequestBaseBase telTeamCasePoolRequest = new TelTeamCasePoolRequestBaseBase();
        request.setTelTeamCasePoolRequest(telTeamCasePoolRequest);
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(1L);
        caseInfoRecord.setCaseInfo(caseInfo);
        Iterable<CaseInfoRecord> all = Arrays.asList(caseInfoRecord);

        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(all);

        List<CaseTransferModel> distribute = new ArrayList<>();
        when(telCaseTransferService.distribute(request, userModel, true, true)).thenReturn(distribute);

        telCaseManageService.telTransferCaseNext(request, userModel);

    }

    @Test
    public void telTransferCaseConfirm() {
        TransferCaseRequest request = new TransferCaseRequest();
        UserModel userModel = new UserModel();
        userModel.setUserId(1L);
        request.setIsFullData(true);
        TelTeamCasePoolRequestBaseBase telTeamCasePoolRequest = new TelTeamCasePoolRequestBaseBase();

        request.setTelTeamCasePoolRequest(telTeamCasePoolRequest);

        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(1L);
        caseInfoRecord.setCaseInfo(caseInfo);
        Iterable<CaseInfoRecord> all = Arrays.asList(caseInfoRecord);

        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(all);
        List<CaseTransferModel> distribute = new ArrayList<>();

        telCaseManageService.telTransferCaseConfirm(request, userModel);

    }





}

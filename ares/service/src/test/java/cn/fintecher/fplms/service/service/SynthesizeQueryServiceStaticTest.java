package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CaseType;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.ExcelExportUtil;
import cn.fintecher.fplms.common.utils.Generic;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.PhoneCode;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.service.approval.Approval;
import cn.fintecher.fplms.service.utils.FileUtils;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.SpringContextUtils;
import com.querydsl.core.types.Predicate;
import org.apache.commons.collections4.IterableUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@PrepareForTest({HttpUtil.class, ExcelExportUtil.class})
@RunWith(PowerMockRunner.class)
public class SynthesizeQueryServiceStaticTest {

    @Mock
    private LoanInfoRepository loanInfoRepository;

    @Mock
    private PersonalContactRepository personalContactRepository;

    @Mock
    private CaseInfoRepository caseInfoRepository;

    @Mock
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Mock
    private CaseFollowupRecordRepository caseFollowupRecordRepository;

    @Mock
    private PhoneCodeRepository phoneCodeRepository;

    @Mock
    private  UploadFileService uploadFileService;

    @Mock
    private RuleCodeRepository ruleCodeRepository;
    @InjectMocks
    private SynthesizeQueryService synthesizeQueryService;


    @Test
    public void testinBoundQuery(){
        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode("shuhe");
        InBoundQueryRequest request=new InBoundQueryRequest();
        request.setOrderNo("123");
        request.setCaseNumber("123");
        request.setMobileNo("13788889999");
        Pageable pageable = PageRequest.of(5,5);
        LoanInfo loanInfo = new LoanInfo();
        Optional<LoanInfo> loanInfoOpt = Optional.of(loanInfo);
        when(loanInfoRepository.findOne(any(Predicate.class))).thenReturn(loanInfoOpt);
        PowerMockito.mockStatic(HttpUtil.class);

        PowerMockito.when(HttpUtil.doGet(anyString())).thenReturn("13788889999");
        PersonalContact personalContact = new PersonalContact();
        personalContact.setCaseNumber("123");
        List<PersonalContact> personalContactList = Arrays.asList(personalContact);

        when(personalContactRepository.findByContValue(request.getMobileNo())).thenReturn(personalContactList);

        CaseInfo caseInfo = new CaseInfo();

        caseInfo.setStopCollectionStatus("YES");
        caseInfo.setId(1l);
        caseInfo.setCaseNumber("123");
        List<CaseInfo> caseInfoList = new ArrayList<>();
        caseInfoList.add(caseInfo);

        Page<CaseInfo> search = new PageImpl<CaseInfo>(caseInfoList, pageable, caseInfoList.size());

        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(search);
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();


        Iterable<CaseInfoRecord> caseInfoRecordIterable = Arrays.asList(caseInfoRecord);

        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(caseInfoRecordIterable);

        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setPhoneCode("123");

        when(caseFollowupRecordRepository.findFirstPhoneCode(anyString())).thenReturn(caseFollowupRecord);

        PhoneCode firstByTelephoneCode = new PhoneCode();

        when(phoneCodeRepository.findFirstByTelephoneCode(anyString())).thenReturn(firstByTelephoneCode);


        synthesizeQueryService.inBoundQuery(userModel,request,pageable);
    }


    @Test
    public void testsynthesizeCaseQuery(){
        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode("shuhe");
        SynthesizeQueryRequest request=new SynthesizeQueryRequest();
        request.setOrderNo("123");
        request.setCaseNumber("123");
        request.setMobileNo("13788889999");
        request.setOverdueStatusStr("1,2");
        request.setCaseNumberList(Arrays.asList("123"));

        Pageable pageable = PageRequest.of(5,5);
        LoanInfo loanInfo = new LoanInfo();
        loanInfo.setCaseNumber("123");
        Optional<LoanInfo> loanInfoOpt = Optional.of(loanInfo);

        when(loanInfoRepository.findOne(any(Predicate.class))).thenReturn(loanInfoOpt);

        List<String> caseNumbers = Arrays.asList("123");
        when(personalContactRepository.getCaseNumberBycontValue(request.getMobileNo())).thenReturn(caseNumbers);


        CaseInfo caseInfo = new CaseInfo();

        caseInfo.setStopCollectionStatus("YES");
        caseInfo.setId(1l);
        caseInfo.setCaseNumber("123");
        List<CaseInfo> caseInfoList = new ArrayList<>();
        caseInfoList.add(caseInfo);

        Page<CaseInfo> search = new PageImpl<CaseInfo>(caseInfoList, pageable, caseInfoList.size());
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(search);


        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();


        Iterable<CaseInfoRecord> caseInfoRecordIterable = Arrays.asList(caseInfoRecord);

        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(caseInfoRecordIterable);


        CaseFollowupRecord caseFollowupRecord = new CaseFollowupRecord();
        caseFollowupRecord.setPhoneCode("123");

        when(caseFollowupRecordRepository.findFirstPhoneCode(anyString())).thenReturn(caseFollowupRecord);

        PhoneCode firstByTelephoneCode = new PhoneCode();

        when(phoneCodeRepository.findFirstByTelephoneCode(anyString())).thenReturn(firstByTelephoneCode);


        synthesizeQueryService.synthesizeCaseQuery(userModel,request,pageable);
    }

    @Test
    public void testqueryNextCaseInfo(){
        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode("shuhe");
        SynthesizeQueryRequest request=new SynthesizeQueryRequest();
        request.setOrderNo("123");
        request.setCaseNumber("123");
        request.setMobileNo("13788889999");
        request.setOverdueStatusStr("1,2");
        request.setCaseNumberList(Arrays.asList("123"));

        Pageable pageable = PageRequest.of(5,5);
        LoanInfo loanInfo = new LoanInfo();
        loanInfo.setCaseNumber("123");
        Optional<LoanInfo> loanInfoOpt = Optional.of(loanInfo);

        when(loanInfoRepository.findOne(any(Predicate.class))).thenReturn(loanInfoOpt);

        List<String> caseNumbers = Arrays.asList("123");
        when(personalContactRepository.getCaseNumberBycontValue(request.getMobileNo())).thenReturn(caseNumbers);


        CaseInfo caseInfo = new CaseInfo();

        caseInfo.setStopCollectionStatus("YES");
        caseInfo.setId(1l);
        caseInfo.setCaseNumber("123");
        List<CaseInfo> caseInfoList = new ArrayList<>();
        caseInfoList.add(caseInfo);

        Page<CaseInfo> search = new PageImpl<CaseInfo>(caseInfoList, pageable, caseInfoList.size());
        when(caseInfoRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(search);





        synthesizeQueryService.queryNextCaseInfo(pageable,request,userModel);
    }


    @Test
    public void testcaseSearchExportCase()throws Exception{
        CaseInfoRecordSearchRequest request=new CaseInfoRecordSearchRequest();

        request.setCaseIds(Arrays.asList(1l));


        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode("shuhe");

        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(1l);
        caseInfoRecord.setCaseInfo(caseInfo);
        Iterable<CaseInfoRecord> search = Arrays.asList(caseInfoRecord);

        when(caseInfoRecordRepository.findAll(any(Predicate.class))).thenReturn(search);

        PowerMockito.mockStatic(ExcelExportUtil.class);
        File file = Files.createTempFile("tempFile", ".txt").toFile();

        PowerMockito.when(ExcelExportUtil.generateExcel(any(Generic.class),anyString())).thenReturn(file);

        UploadFile uploadFile = new UploadFile();
        uploadFile.setUrl("123");

        when(uploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(uploadFile);


        synthesizeQueryService.caseSearchExportCase(request,userModel);
    }

    @Test
    public void testgetCaseCollectionStatus(){
        synthesizeQueryService.getCaseCollectionStatus(CaseType.VISIT);

        synthesizeQueryService.getCaseCollectionStatus(CaseType.TEL);

        synthesizeQueryService.getCaseCollectionStatus(CaseType.OUTER);


        synthesizeQueryService.getCaseCollectionStatus(CaseType.WAIT_DISTRIBUTE);

        synthesizeQueryService.getCaseCollectionStatus(CaseType.GRAB_CASE);

        synthesizeQueryService.getCaseCollectionStatus(CaseType.VERIFIER);




    }

    @Test
    public void testcaseSearchExportFollow(){
        CaseInfoSearchRequest request = new CaseInfoSearchRequest();

//        request.setCaseIds(Arrays.asList(1l));
        request.setChannelCode(RuleCategory.TEL);




        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode("shuhe");

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("123");
        Iterable<RuleCode> ruleCodeList = Arrays.asList(ruleCode);

        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(ruleCodeList);



        synthesizeQueryService.caseSearchExportFollow(request,userModel);
    }



    @Test
    public void testcaseInfoRecordSearch(){
        UserModel userModel = new UserModel();
        userModel.setSelectTenantCode("shuhe");
        CaseInfoSearchRequest request = new CaseInfoSearchRequest();

//        request.setCaseIds(Arrays.asList(1l));
        request.setChannelCode(RuleCategory.TEL);

        Pageable pageable = PageRequest.of(5,5);

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("123");
        Iterable<RuleCode> ruleCodeList = Arrays.asList(ruleCode);

        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(ruleCodeList);
        when(ruleCodeRepository.findAll()).thenReturn(Arrays.asList(ruleCode));


        LoanInfo loanInfo = new LoanInfo();
        loanInfo.setCaseNumber("123");
        Optional<LoanInfo> loanInfoOpt = Optional.of(loanInfo);

        when(loanInfoRepository.findOne(any(Predicate.class))).thenReturn(loanInfoOpt);

        List<String> caseNumbers = Arrays.asList("123");
        when(personalContactRepository.getCaseNumberBycontValue(request.getMobileNo())).thenReturn(caseNumbers);


        CaseInfo caseInfo = new CaseInfo();

        caseInfo.setStopCollectionStatus("YES");
        caseInfo.setId(1l);
        caseInfo.setCaseNumber("123");
        CaseInfoRecord caseInfoRecord = new CaseInfoRecord();
        caseInfoRecord.setCurrentCollectorId(1l);
        caseInfo.setCaseInfoRecords(Arrays.asList(caseInfoRecord));
        List<CaseInfo> caseInfoList = new ArrayList<>();
        caseInfoList.add(caseInfo);

        Page<CaseInfo> search = new PageImpl<CaseInfo>(caseInfoList, pageable, caseInfoList.size());

        when(caseInfoRepository.findAll(any(Predicate.class),any(Pageable.class))).thenReturn(search);

        synthesizeQueryService.caseInfoRecordSearch(userModel,request,pageable);
    }

    @Test
    public void testcaseSearchAmount(){
        CaseInfoSearchRequest request=new CaseInfoSearchRequest();
        request.setChannelCode(RuleCategory.TEL);

        RuleCode ruleCode = new RuleCode();
        ruleCode.setRuleCode("123");
        Iterable<RuleCode> ruleCodeList = Arrays.asList();

        when(ruleCodeRepository.findAll(any(Predicate.class))).thenReturn(ruleCodeList);
        
        UserModel userModel=new UserModel();

        synthesizeQueryService.caseSearchAmount(request,userModel);
    }
}

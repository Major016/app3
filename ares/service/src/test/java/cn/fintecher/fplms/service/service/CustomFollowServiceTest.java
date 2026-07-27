package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.model.UploadFile;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.PlcCollectionAccount;
import cn.fintecher.fplms.service.model.CustomFollowDetail;
import cn.fintecher.fplms.service.model.request.CustomFollowRequest;
import cn.fintecher.fplms.service.model.request.IdRequest;
import cn.fintecher.fplms.service.model.response.CustomFollowResponse;
import cn.fintecher.fplms.service.repository.PlcCollectionAccountRepository;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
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
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CustomFollowServiceTest {

    @Mock
    private UploadFileService mockUploadFileService;
    @Mock
    private NameListEliminateStrategyService mockNameListEliminateStrategyService;
    @Mock
    private ModelMapper mockModelMapper;
    @Mock
    private PlcCollectionAccountRepository mockPlcCollectionAccountRepository;

    @InjectMocks
    private CustomFollowService customFollowServiceUnderTest;

    @Before
    public void setUp() throws Exception {
        ReflectionTestUtils.setField(customFollowServiceUnderTest, "baseUrl", "baseUrl");
    }

    @Test
    public void testImportFollowInTemplate() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        final CustomFollowResponse expectedResult = new CustomFollowResponse();
        expectedResult.setIsSuccess(CommonFlag.YES);
        expectedResult.setUrl("url");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        expectedResult.setCustomFollowDetailList(Arrays.asList(customFollowDetail));
        expectedResult.setPersonalNameKey("personalNameKey");
        expectedResult.setPersonalNoKey("personalNoKey");
        expectedResult.setSuccessCount(0);
        expectedResult.setErrorCount(0);

        when(mockNameListEliminateStrategyService.returnFile(0L)).thenReturn("content".getBytes());

        // Configure PlcCollectionAccountRepository.findByAccountNumberAndIsDelete(...).
        final PlcCollectionAccount plcCollectionAccount = new PlcCollectionAccount();
        plcCollectionAccount.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setPersonalNo("personalNo");
        plcCollectionAccount.setAccountNumber("accountNumber");
        plcCollectionAccount.setIsDelete("N");
        plcCollectionAccount.setCaseType("caseMode");
        plcCollectionAccount.setCaseState("caseMode");
        plcCollectionAccount.setCaseMode("caseMode");
        plcCollectionAccount.setOperatorId(0L);
        plcCollectionAccount.setOperatorName("userName");
//        when(mockPlcCollectionAccountRepository.findByAccountNumberAndIsDelete("cellData", "N"))
//                .thenReturn(plcCollectionAccount);

        // Configure PlcCollectionAccountRepository.findByPersonalNoAndIsDelete(...).
        final PlcCollectionAccount plcCollectionAccount1 = new PlcCollectionAccount();
        plcCollectionAccount1.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount1.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount1.setPersonalNo("personalNo");
        plcCollectionAccount1.setAccountNumber("accountNumber");
        plcCollectionAccount1.setIsDelete("N");
        plcCollectionAccount1.setCaseType("caseMode");
        plcCollectionAccount1.setCaseState("caseMode");
        plcCollectionAccount1.setCaseMode("caseMode");
        plcCollectionAccount1.setOperatorId(0L);
        plcCollectionAccount1.setOperatorName("userName");
//        when(mockPlcCollectionAccountRepository.findByPersonalNoAndIsDelete("cellData", "N"))
//                .thenReturn(plcCollectionAccount1);

        // Run the test
        final CustomFollowResponse result = customFollowServiceUnderTest.importFollowInTemplate(0L, userModel);

    }

    @Test
    public void testImportFollowInTemplate_PlcCollectionAccountRepositoryFindByAccountNumberAndIsDeleteReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        final CustomFollowResponse expectedResult = new CustomFollowResponse();
        expectedResult.setIsSuccess(CommonFlag.YES);
        expectedResult.setUrl("url");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        expectedResult.setCustomFollowDetailList(Arrays.asList(customFollowDetail));
        expectedResult.setPersonalNameKey("personalNameKey");
        expectedResult.setPersonalNoKey("personalNoKey");
        expectedResult.setSuccessCount(0);
        expectedResult.setErrorCount(0);

        when(mockNameListEliminateStrategyService.returnFile(0L)).thenReturn("content".getBytes());
//        when(mockPlcCollectionAccountRepository.findByAccountNumberAndIsDelete("cellData", "N")).thenReturn(null);

        // Run the test
        final CustomFollowResponse result = customFollowServiceUnderTest.importFollowInTemplate(0L, userModel);

    }

    @Test
    public void testImportFollowInTemplate_PlcCollectionAccountRepositoryFindByPersonalNoAndIsDeleteReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        final CustomFollowResponse expectedResult = new CustomFollowResponse();
        expectedResult.setIsSuccess(CommonFlag.YES);
        expectedResult.setUrl("url");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        expectedResult.setCustomFollowDetailList(Arrays.asList(customFollowDetail));
        expectedResult.setPersonalNameKey("personalNameKey");
        expectedResult.setPersonalNoKey("personalNoKey");
        expectedResult.setSuccessCount(0);
        expectedResult.setErrorCount(0);

        when(mockNameListEliminateStrategyService.returnFile(0L)).thenReturn("content".getBytes());
//        when(mockPlcCollectionAccountRepository.findByPersonalNoAndIsDelete("cellData", "N")).thenReturn(null);

        // Run the test
        final CustomFollowResponse result = customFollowServiceUnderTest.importFollowInTemplate(0L, userModel);

    }

    @Test
    public void testImportFollowOutTemplate() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        final CustomFollowResponse expectedResult = new CustomFollowResponse();
        expectedResult.setIsSuccess(CommonFlag.YES);
        expectedResult.setUrl("url");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        expectedResult.setCustomFollowDetailList(Arrays.asList(customFollowDetail));
        expectedResult.setPersonalNameKey("personalNameKey");
        expectedResult.setPersonalNoKey("personalNoKey");
        expectedResult.setSuccessCount(0);
        expectedResult.setErrorCount(0);

        when(mockNameListEliminateStrategyService.returnFile(0L)).thenReturn("content".getBytes());

        // Configure PlcCollectionAccountRepository.findByPersonalNoAndIsDelete(...).
        final PlcCollectionAccount plcCollectionAccount = new PlcCollectionAccount();
        plcCollectionAccount.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setPersonalNo("personalNo");
        plcCollectionAccount.setAccountNumber("accountNumber");
        plcCollectionAccount.setIsDelete("N");
        plcCollectionAccount.setCaseType("caseMode");
        plcCollectionAccount.setCaseState("caseMode");
        plcCollectionAccount.setCaseMode("caseMode");
        plcCollectionAccount.setOperatorId(0L);
        plcCollectionAccount.setOperatorName("userName");
//        when(mockPlcCollectionAccountRepository.findByPersonalNoAndIsDelete("cellData", "N"))
//                .thenReturn(plcCollectionAccount);

        // Configure ModelMapper.map(...).
        final CustomFollowDetail customFollowDetail1 = new CustomFollowDetail();
        customFollowDetail1.setPersonalNo("cellData");
        customFollowDetail1.setPersonalName("cellData");
        customFollowDetail1.setAccountNumber("cellData");
        customFollowDetail1.setCaseMode("value");
        customFollowDetail1.setCaseNumber("cellData");
        final PlcCollectionAccount source = new PlcCollectionAccount();
        source.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        source.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        source.setPersonalNo("personalNo");
        source.setAccountNumber("accountNumber");
        source.setIsDelete("N");
        source.setCaseType("caseMode");
        source.setCaseState("caseMode");
        source.setCaseMode("caseMode");
        source.setOperatorId(0L);
        source.setOperatorName("userName");
//        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(customFollowDetail1);

        // Run the test
        final CustomFollowResponse result = customFollowServiceUnderTest.importFollowOutTemplate(0L, userModel);

    }

    @Test
    public void testImportFollowOutTemplate_PlcCollectionAccountRepositoryReturnsNull() {
        // Setup
        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        final CustomFollowResponse expectedResult = new CustomFollowResponse();
        expectedResult.setIsSuccess(CommonFlag.YES);
        expectedResult.setUrl("url");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        expectedResult.setCustomFollowDetailList(Arrays.asList(customFollowDetail));
        expectedResult.setPersonalNameKey("personalNameKey");
        expectedResult.setPersonalNoKey("personalNoKey");
        expectedResult.setSuccessCount(0);
        expectedResult.setErrorCount(0);

        when(mockNameListEliminateStrategyService.returnFile(0L)).thenReturn("content".getBytes());
//        when(mockPlcCollectionAccountRepository.findByPersonalNoAndIsDelete("cellData", "N")).thenReturn(null);

        // Run the test
        final CustomFollowResponse result = customFollowServiceUnderTest.importFollowOutTemplate(0L, userModel);


    }

    @Test
    public void testDownLoadFollowInTemplate() throws Exception {
        // Setup
        // Configure UploadFileService.fileUpload(...).
        final UploadFile uploadFile = new UploadFile();
        uploadFile.setId(0L);
        uploadFile.setFileName("fileName");
        uploadFile.setOriginalName("originalName");
        uploadFile.setExtensionName("extensionName");
        uploadFile.setUrl("url");
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(uploadFile);

        // Run the test
        final String result = customFollowServiceUnderTest.downLoadFollowInTemplate();

    }

    @Test
    public void testDownLoadFollowInTemplate_UploadFileServiceThrowsException() throws Exception {
        // Setup
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenThrow(Exception.class);

        // Run the test
        final String result = customFollowServiceUnderTest.downLoadFollowInTemplate();


    }

    @Test
    public void testDownLoadFollowOutTemplate() throws Exception {
        // Setup
        // Configure UploadFileService.fileUpload(...).
        final UploadFile uploadFile = new UploadFile();
        uploadFile.setId(0L);
        uploadFile.setFileName("fileName");
        uploadFile.setOriginalName("originalName");
        uploadFile.setExtensionName("extensionName");
        uploadFile.setUrl("url");
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenReturn(uploadFile);

        // Run the test
        final String result = customFollowServiceUnderTest.downLoadFollowOutTemplate();


    }

    @Test
    public void testDownLoadFollowOutTemplate_UploadFileServiceThrowsException() throws Exception {
        // Setup
        when(mockUploadFileService.fileUpload(any(MultipartFile.class))).thenThrow(Exception.class);

        // Run the test
        final String result = customFollowServiceUnderTest.downLoadFollowOutTemplate();


    }

    @Test
    public void testFindAllByPage() {
        // Setup
        final CustomFollowRequest request = new CustomFollowRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalNameKey("personalNameKey");
        request.setPersonalNoKey("personalNoKey");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        request.setCustomFollowDetailList(Arrays.asList(customFollowDetail));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();

        // Configure PlcCollectionAccountRepository.findAll(...).
        final PlcCollectionAccount plcCollectionAccount = new PlcCollectionAccount();
        plcCollectionAccount.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setPersonalNo("personalNo");
        plcCollectionAccount.setAccountNumber("accountNumber");
        plcCollectionAccount.setIsDelete("N");
        plcCollectionAccount.setCaseType("caseMode");
        plcCollectionAccount.setCaseState("caseMode");
        plcCollectionAccount.setCaseMode("caseMode");
        plcCollectionAccount.setOperatorId(0L);
        plcCollectionAccount.setOperatorName("userName");
        final Page<PlcCollectionAccount> plcCollectionAccounts = new PageImpl<>(Arrays.asList(plcCollectionAccount));
        when(mockPlcCollectionAccountRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
                .thenReturn(plcCollectionAccounts);

        // Configure ModelMapper.map(...).
        final CustomFollowDetail customFollowDetail1 = new CustomFollowDetail();
        customFollowDetail1.setPersonalNo("cellData");
        customFollowDetail1.setPersonalName("cellData");
        customFollowDetail1.setAccountNumber("cellData");
        customFollowDetail1.setCaseMode("value");
        customFollowDetail1.setCaseNumber("cellData");
        final List<CustomFollowDetail> customFollowDetails = Arrays.asList(customFollowDetail1);
        final PlcCollectionAccount plcCollectionAccount1 = new PlcCollectionAccount();
        plcCollectionAccount1.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount1.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount1.setPersonalNo("personalNo");
        plcCollectionAccount1.setAccountNumber("accountNumber");
        plcCollectionAccount1.setIsDelete("N");
        plcCollectionAccount1.setCaseType("caseMode");
        plcCollectionAccount1.setCaseState("caseMode");
        plcCollectionAccount1.setCaseMode("caseMode");
        plcCollectionAccount1.setOperatorId(0L);
        plcCollectionAccount1.setOperatorName("userName");
        final List<PlcCollectionAccount> source = Arrays.asList(plcCollectionAccount1);
        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(customFollowDetails);

        // Run the test
        final Page<CustomFollowDetail> result = customFollowServiceUnderTest.findAllByPage(PageRequest.of(0, 1),
                request, userModel);

    }

    @Test
    public void testFindAllByPage_PlcCollectionAccountRepositoryReturnsNoItems() {
        // Setup
        final CustomFollowRequest request = new CustomFollowRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalNameKey("personalNameKey");
        request.setPersonalNoKey("personalNoKey");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        request.setCustomFollowDetailList(Arrays.asList(customFollowDetail));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        when(mockPlcCollectionAccountRepository.findAll(any(Predicate.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Configure ModelMapper.map(...).
        final CustomFollowDetail customFollowDetail1 = new CustomFollowDetail();
        customFollowDetail1.setPersonalNo("cellData");
        customFollowDetail1.setPersonalName("cellData");
        customFollowDetail1.setAccountNumber("cellData");
        customFollowDetail1.setCaseMode("value");
        customFollowDetail1.setCaseNumber("cellData");
        final List<CustomFollowDetail> customFollowDetails = Arrays.asList(customFollowDetail1);
        final PlcCollectionAccount plcCollectionAccount = new PlcCollectionAccount();
        plcCollectionAccount.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setPersonalNo("personalNo");
        plcCollectionAccount.setAccountNumber("accountNumber");
        plcCollectionAccount.setIsDelete("N");
        plcCollectionAccount.setCaseType("caseMode");
        plcCollectionAccount.setCaseState("caseMode");
        plcCollectionAccount.setCaseMode("caseMode");
        plcCollectionAccount.setOperatorId(0L);
        plcCollectionAccount.setOperatorName("userName");
        final List<PlcCollectionAccount> source = Arrays.asList(plcCollectionAccount);
        when(mockModelMapper.map(anyList(), any(Type.class))).thenReturn(customFollowDetails);

        // Run the test
        final Page<CustomFollowDetail> result = customFollowServiceUnderTest.findAllByPage(PageRequest.of(0, 1),
                request, userModel);

    }

    @Test
    public void testFindAllByPage_ModelMapperReturnsNoItems() {
        // Setup
        final CustomFollowRequest request = new CustomFollowRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalNameKey("personalNameKey");
        request.setPersonalNoKey("personalNoKey");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        request.setCustomFollowDetailList(Arrays.asList(customFollowDetail));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();

        // Configure PlcCollectionAccountRepository.findAll(...).
        final PlcCollectionAccount plcCollectionAccount = new PlcCollectionAccount();
        plcCollectionAccount.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setPersonalNo("personalNo");
        plcCollectionAccount.setAccountNumber("accountNumber");
        plcCollectionAccount.setIsDelete("N");
        plcCollectionAccount.setCaseType("caseMode");
        plcCollectionAccount.setCaseState("caseMode");
        plcCollectionAccount.setCaseMode("caseMode");
        plcCollectionAccount.setOperatorId(0L);
        plcCollectionAccount.setOperatorName("userName");
        final Page<PlcCollectionAccount> plcCollectionAccounts = new PageImpl<>(Arrays.asList(plcCollectionAccount));
        when(mockPlcCollectionAccountRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
                .thenReturn(plcCollectionAccounts);

        // Configure ModelMapper.map(...).
        final PlcCollectionAccount plcCollectionAccount1 = new PlcCollectionAccount();
        plcCollectionAccount1.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount1.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount1.setPersonalNo("personalNo");
        plcCollectionAccount1.setAccountNumber("accountNumber");
        plcCollectionAccount1.setIsDelete("N");
        plcCollectionAccount1.setCaseType("caseMode");
        plcCollectionAccount1.setCaseState("caseMode");
        plcCollectionAccount1.setCaseMode("caseMode");
        plcCollectionAccount1.setOperatorId(0L);
        plcCollectionAccount1.setOperatorName("userName");
        final List<PlcCollectionAccount> source = Arrays.asList(plcCollectionAccount1);
        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(Collections.emptyList());

        // Run the test
        final Page<CustomFollowDetail> result = customFollowServiceUnderTest.findAllByPage(PageRequest.of(0, 1),
                request, userModel);

    }

    @Test
    public void testFollowIn() {
        // Setup
        final CustomFollowRequest request = new CustomFollowRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalNameKey("personalNameKey");
        request.setPersonalNoKey("personalNoKey");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        request.setCustomFollowDetailList(Arrays.asList(customFollowDetail));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        final CustomFollowResponse expectedResult = new CustomFollowResponse();
        expectedResult.setIsSuccess(CommonFlag.YES);
        expectedResult.setUrl("url");
        final CustomFollowDetail customFollowDetail1 = new CustomFollowDetail();
        customFollowDetail1.setPersonalNo("cellData");
        customFollowDetail1.setPersonalName("cellData");
        customFollowDetail1.setAccountNumber("cellData");
        customFollowDetail1.setCaseMode("value");
        customFollowDetail1.setCaseNumber("cellData");
        expectedResult.setCustomFollowDetailList(Arrays.asList(customFollowDetail1));
        expectedResult.setPersonalNameKey("personalNameKey");
        expectedResult.setPersonalNoKey("personalNoKey");
        expectedResult.setSuccessCount(0);
        expectedResult.setErrorCount(0);

        // Configure ModelMapper.map(...).
        final PlcCollectionAccount plcCollectionAccount = new PlcCollectionAccount();
        plcCollectionAccount.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setPersonalNo("personalNo");
        plcCollectionAccount.setAccountNumber("accountNumber");
        plcCollectionAccount.setIsDelete("N");
        plcCollectionAccount.setCaseType("caseMode");
        plcCollectionAccount.setCaseState("caseMode");
        plcCollectionAccount.setCaseMode("caseMode");
        plcCollectionAccount.setOperatorId(0L);
        plcCollectionAccount.setOperatorName("userName");
        final CustomFollowDetail source = new CustomFollowDetail();
        source.setPersonalNo("cellData");
        source.setPersonalName("cellData");
        source.setAccountNumber("cellData");
        source.setCaseMode("value");
        source.setCaseNumber("cellData");
        when(mockModelMapper.map(eq(source), any(Type.class))).thenReturn(plcCollectionAccount);

        // Run the test
        final CustomFollowResponse result = customFollowServiceUnderTest.followIn(request, userModel);


    }

    @Test
    public void testFollowOut() {
        // Setup
        final CustomFollowRequest request = new CustomFollowRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalNameKey("personalNameKey");
        request.setPersonalNoKey("personalNoKey");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        request.setCustomFollowDetailList(Arrays.asList(customFollowDetail));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        final CustomFollowResponse expectedResult = new CustomFollowResponse();
        expectedResult.setIsSuccess(CommonFlag.YES);
        expectedResult.setUrl("url");
        final CustomFollowDetail customFollowDetail1 = new CustomFollowDetail();
        customFollowDetail1.setPersonalNo("cellData");
        customFollowDetail1.setPersonalName("cellData");
        customFollowDetail1.setAccountNumber("cellData");
        customFollowDetail1.setCaseMode("value");
        customFollowDetail1.setCaseNumber("cellData");
        expectedResult.setCustomFollowDetailList(Arrays.asList(customFollowDetail1));
        expectedResult.setPersonalNameKey("personalNameKey");
        expectedResult.setPersonalNoKey("personalNoKey");
        expectedResult.setSuccessCount(0);
        expectedResult.setErrorCount(0);

        // Configure PlcCollectionAccountRepository.findByPersonalNoAndIsDelete(...).
        final PlcCollectionAccount plcCollectionAccount = new PlcCollectionAccount();
        plcCollectionAccount.setModifiedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setCreatedTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        plcCollectionAccount.setPersonalNo("personalNo");
        plcCollectionAccount.setAccountNumber("accountNumber");
        plcCollectionAccount.setIsDelete("N");
        plcCollectionAccount.setCaseType("caseMode");
        plcCollectionAccount.setCaseState("caseMode");
        plcCollectionAccount.setCaseMode("caseMode");
        plcCollectionAccount.setOperatorId(0L);
        plcCollectionAccount.setOperatorName("userName");
        when(mockPlcCollectionAccountRepository.findByPersonalNoAndIsDelete("cellData", "N"))
                .thenReturn(plcCollectionAccount);

        // Run the test
        final CustomFollowResponse result = customFollowServiceUnderTest.followOut(request, userModel);


    }



    @Test
    public void testSearchFollowIn() {
        // Setup
        final CustomFollowRequest request = new CustomFollowRequest();
        request.setCaseNumber("caseNumber");
        request.setPersonalNameKey("personalNameKey");
        request.setPersonalNoKey("{\"1\":\"1\"}");
        request.setPersonalNo("personalNo");
        request.setPersonalName("personalName");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        request.setCustomFollowDetailList(Arrays.asList(customFollowDetail));

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        final CustomFollowResponse expectedResult = new CustomFollowResponse();
        expectedResult.setIsSuccess(CommonFlag.YES);
        expectedResult.setUrl("url");
        final CustomFollowDetail customFollowDetail1 = new CustomFollowDetail();
        customFollowDetail1.setPersonalNo("cellData");
        customFollowDetail1.setPersonalName("cellData");
        customFollowDetail1.setAccountNumber("cellData");
        customFollowDetail1.setCaseMode("value");
        customFollowDetail1.setCaseNumber("cellData");
        expectedResult.setCustomFollowDetailList(Arrays.asList(customFollowDetail1));
        expectedResult.setPersonalNameKey("personalNameKey");
        expectedResult.setPersonalNoKey("{\"1\":\"1\"}");
        expectedResult.setSuccessCount(0);
        expectedResult.setErrorCount(0);

        // Run the test
        final CustomFollowResponse result = customFollowServiceUnderTest.searchFollowIn(request, userModel);


    }

    @Test
    public void testDeleteById() {
        // Setup
        final IdRequest request = new IdRequest();
        request.setId(0L);

        final UserModel userModel = UserModel.builder()
                .userName("userName")
                .userId(0L)
                .build();
        final CustomFollowResponse expectedResult = new CustomFollowResponse();
        expectedResult.setIsSuccess(CommonFlag.YES);
        expectedResult.setUrl("url");
        final CustomFollowDetail customFollowDetail = new CustomFollowDetail();
        customFollowDetail.setPersonalNo("cellData");
        customFollowDetail.setPersonalName("cellData");
        customFollowDetail.setAccountNumber("cellData");
        customFollowDetail.setCaseMode("value");
        customFollowDetail.setCaseNumber("cellData");
        expectedResult.setCustomFollowDetailList(Arrays.asList(customFollowDetail));
        expectedResult.setPersonalNameKey("personalNameKey");
        expectedResult.setPersonalNoKey("personalNoKey");
        expectedResult.setSuccessCount(0);
        expectedResult.setErrorCount(0);

        // Run the test
        final CustomFollowResponse result = customFollowServiceUnderTest.deleteById(request, userModel);


    }
}

package cn.fintecher.fplms.service.service;

import cn.caijiajia.customercenter.feignclient.CustomerSupplementFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerSupplementFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.bo.SupplementInfoBo;
import cn.caijiajia.personas.common.req.UserSupplementInfoReq;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.fintecher.fplms.common.enums.SupplementStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.response.QueryImageInfoResp;
import cn.fintecher.fplms.common.resultutils.ResultResponse;
import cn.fintecher.fplms.common.vo.SupplementInfoVo;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PersonalContact;
import cn.fintecher.fplms.entity.domain.PlcUserSupplement;
import cn.fintecher.fplms.entity.managentment.ConstantConfig;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.ImagedataFeignClient;
import cn.fintecher.fplms.service.model.request.UpdateImgStatusRequest;
import cn.fintecher.fplms.service.model.request.UpdateSupplementRequest;
import cn.fintecher.fplms.service.model.request.UserSupplementRequest;
import cn.fintecher.fplms.service.model.response.ImageResponse;
import cn.fintecher.fplms.service.model.response.QuerySupplementInfoReponse;
import cn.fintecher.fplms.service.model.response.UserSupplementResponse;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.ConstantConfigRepository;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.UserSupplementRepository;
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

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserSupplementServiceTest {

    @Mock
    private UserSupplementRepository mockUserSupplementRepository;
    @Mock
    private PersonalContactRepository mockPersonalContactRepository;
    @Mock
    private ConstantConfigRepository mockConstantConfigRepository;
    @Mock
    private CjjRabbitTemplate mockRabbitTemplate;
    @Mock
    private ImagedataFeignClient mockImagedataFeignClient;
    @Mock
    private CustomerSupplementFeignClientProxy mockCustomerSupplementFeignClientProxy;
    @Mock
    private CustomerSupplementFeignClient mockCustomerSupplementFeignClient;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private Configs mockConfigs;
    @Mock
    private SwitchConfigs mockSwitchConfigs;

    @InjectMocks
    private UserSupplementService userSupplementServiceUnderTest;

    @Test
    public void testSend() {
        // Setup
        final UserSupplementRequest request = UserSupplementRequest.builder()
                .paramCode("paramCode")
                .caseNumber("caseNumber")
                .contId(Arrays.asList(0L))
                .build();
        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .build();

        // Configure PersonalContactRepository.findAll(...).
        final PersonalContact personalContact = new PersonalContact();
        personalContact.setId(0L);
        personalContact.setCaseNumber("caseNumber");
        personalContact.setCustomerName("customerName");
        personalContact.setContValue("mobile");
        personalContact.setSocialRelation("socialRelation");
        final Iterable<PersonalContact> personalContacts = Arrays.asList(personalContact);
        when(mockPersonalContactRepository.findAll(any(Predicate.class))).thenReturn(personalContacts);

        // Configure ConstantConfigRepository.findByParamCodeAndParamStatus(...).
        final ConstantConfig constantConfig = new ConstantConfig();
        constantConfig.setId(0L);
        constantConfig.setParamCode("paramCode");
        constantConfig.setParamName("matter");
        constantConfig.setParamStatus(0);
        constantConfig.setParamValue("trigger");
        when(mockConstantConfigRepository.findByParamCodeAndParamStatus("paramCode", 1)).thenReturn(constantConfig);

        when(mockConfigs.getAresUserSupplementSendCount()).thenReturn(0L);
        when(mockUserSupplementRepository.count(any(Predicate.class))).thenReturn(0L);

        // Configure UserSupplementRepository.save(...).
        final PlcUserSupplement plcUserSupplement = PlcUserSupplement.builder()
                .caseNumber("caseNumber")
                .matter("matter")
                .bizSerial("148e8e9f-5dd0-412a-8910-74eec9496038")
                .mobile("mobile")
                .contactRelation("contactRelation")
                .status(SupplementStatus.SUBMIT)
                .sendUserId(0L)
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build();
//        when(mockUserSupplementRepository.save(PlcUserSupplement.builder()
//                .caseNumber("caseNumber")
//                .matter("matter")
//                .bizSerial("148e8e9f-5dd0-412a-8910-74eec9496038")
//                .mobile("mobile")
//                .contactRelation("contactRelation")
//                .status(SupplementStatus.SUBMIT)
//                .sendUserId(0L)
//                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
//                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
//                .build())).thenReturn(plcUserSupplement);

        // Configure CaseInfoRepository.findByCaseNumber(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
//        when(mockCaseInfoRepository.findByCaseNumber("caseNumber")).thenReturn(caseInfo);

        // Run the test
        final ResultResponse result = userSupplementServiceUnderTest.send(request, userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testSend_PersonalContactRepositoryReturnsNoItems() {
        // Setup
        final UserSupplementRequest request = UserSupplementRequest.builder()
                .paramCode("paramCode")
                .caseNumber("caseNumber")
                .contId(Arrays.asList(0L))
                .build();
        final UserModel userModel = UserModel.builder()
                .userId(0L)
                .build();
        when(mockPersonalContactRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        userSupplementServiceUnderTest.send(request, userModel);
    }


    @Test
    public void testList() {
        // Setup
        // Configure UserSupplementRepository.findAll(...).
        final Page<PlcUserSupplement> plcUserSupplements = new PageImpl<>(Arrays.asList(PlcUserSupplement.builder()
                .caseNumber("caseNumber")
                .matter("matter")
                .bizSerial("148e8e9f-5dd0-412a-8910-74eec9496038")
                .mobile("mobile")
                .contactRelation("contactRelation")
                .status(SupplementStatus.SUBMIT)
                .sendUserId(0L)
                .createdAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .updatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .build()));
        when(mockUserSupplementRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(plcUserSupplements);

        // Run the test
        final Page<UserSupplementResponse> result = userSupplementServiceUnderTest.list("caseNumber",
                PageRequest.of(1, 1),"");

    }

    @Test
    public void testList_UserSupplementRepositoryReturnsNoItems() {
        // Setup
        when(mockUserSupplementRepository.findAll(any(Predicate.class), any(Pageable.class))).thenReturn(
                new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<UserSupplementResponse> result = userSupplementServiceUnderTest.list("caseNumber",
                PageRequest.of(1, 1),"");

    }

    @Test
    public void testQuerySupplementInfo() {
        // Setup
        final QuerySupplementInfoReponse expectedResult = QuerySupplementInfoReponse.builder()
                .supplementInfo("supplementInfo")
                .images(Arrays.asList(SupplementInfoVo.builder()
                        .ImageTypeName("ImageTypeName")
                        .ImageType("ImageType")
                        .imageId("imageId")
                        .build()))
                .build();

        // Configure PersonasFeignClient.querySupplementInfoV2(...).
        final SupplementInfoBo supplementInfoBo = new SupplementInfoBo();
        supplementInfoBo.setId(0L);
        supplementInfoBo.setUid("uid");
        supplementInfoBo.setBizSerial("bizSerial");
        supplementInfoBo.setSupplementInfo("supplementInfo");
        supplementInfoBo.setType("type");
        final List<SupplementInfoBo> supplementInfoBos = Arrays.asList(supplementInfoBo);
//        when(mockPersonasFeignClient.querySupplementInfoV2(
//                new UserSupplementInfoReq("uid", "type", "scene", "secScene", "bizSerial")))
//                .thenReturn(supplementInfoBos);

        // Configure ImagedataFeignClient.generalQueryImgInfo(...).
        final List<QueryImageInfoResp> queryImageInfoResps = Arrays.asList(QueryImageInfoResp.builder()
                .imgId("imageId")
                .imgType("ImageType")
                .imgTypeName("ImageTypeName")
                .imgBase64("img")
                .build());
//        when(mockImagedataFeignClient.generalQueryImgInfo(GeneralQueryImgInfo.builder()
//                .uid("uid")
//                .imgId("imgId")
//                .bizSerial("bizSerial")
//                .bizImgType("imageType")
//                .queryLatestPhoto(false)
//                .queryBase64(false)
//                .build())).thenReturn(queryImageInfoResps);

        // Run the test
        final QuerySupplementInfoReponse result = userSupplementServiceUnderTest.querySupplementInfo("bizSerial",
                "uid");

    }

    @Test
    public void testQuerySupplementInfo_PersonasFeignClientReturnsNoItems() {
        // Setup
        final QuerySupplementInfoReponse expectedResult = QuerySupplementInfoReponse.builder()
                .supplementInfo("supplementInfo")
                .images(Arrays.asList(SupplementInfoVo.builder()
                        .ImageTypeName("ImageTypeName")
                        .ImageType("ImageType")
                        .imageId("imageId")
                        .build()))
                .build();
//        when(mockPersonasFeignClient.querySupplementInfoV2(
//                new UserSupplementInfoReq("uid", "type", "scene", "secScene", "bizSerial")))
//                .thenReturn(Collections.emptyList());

        // Run the test
        final QuerySupplementInfoReponse result = userSupplementServiceUnderTest.querySupplementInfo("bizSerial",
                "uid");

    }

    @Test
    public void testQuerySupplementInfo_ImagedataFeignClientReturnsNoItems() {
        // Setup
        final QuerySupplementInfoReponse expectedResult = QuerySupplementInfoReponse.builder()
                .supplementInfo("supplementInfo")
                .images(Arrays.asList(SupplementInfoVo.builder()
                        .ImageTypeName("ImageTypeName")
                        .ImageType("ImageType")
                        .imageId("imageId")
                        .build()))
                .build();

        // Configure PersonasFeignClient.querySupplementInfoV2(...).
        final SupplementInfoBo supplementInfoBo = new SupplementInfoBo();
        supplementInfoBo.setId(0L);
        supplementInfoBo.setUid("uid");
        supplementInfoBo.setBizSerial("bizSerial");
        supplementInfoBo.setSupplementInfo("supplementInfo");
        supplementInfoBo.setType("type");
        final List<SupplementInfoBo> supplementInfoBos = Arrays.asList(supplementInfoBo);
//        when(mockPersonasFeignClient.querySupplementInfoV2(
//                new UserSupplementInfoReq("uid", "type", "scene", "secScene", "bizSerial")))
//                .thenReturn(supplementInfoBos);

//        when(mockImagedataFeignClient.generalQueryImgInfo(GeneralQueryImgInfo.builder()
//                .uid("uid")
//                .imgId("imgId")
//                .bizSerial("bizSerial")
//                .bizImgType("imageType")
//                .queryLatestPhoto(false)
//                .queryBase64(false)
//                .build())).thenReturn(Collections.emptyList());

        // Run the test
        final QuerySupplementInfoReponse result = userSupplementServiceUnderTest.querySupplementInfo("bizSerial",
                "uid");

    }

    @Test
    public void testUpdateSupplementData() {
        // Setup
        final UpdateSupplementRequest request = UpdateSupplementRequest.builder()
                .bizSerial("bizSerial")
                .supplementInfo("supplementInfo")
                .build();

        PlcUserSupplement plcUserSupplement = new PlcUserSupplement();
        plcUserSupplement.setCaseNumber("test");
        when(mockUserSupplementRepository.findByBizSerial(anyString())).thenReturn(plcUserSupplement);

        // Configure PersonasFeignClient.querySupplementInfoV2(...).
        final SupplementInfoBo supplementInfoBo = new SupplementInfoBo();
        supplementInfoBo.setId(0L);
        supplementInfoBo.setUid("uid");
        supplementInfoBo.setBizSerial("bizSerial");
        supplementInfoBo.setSupplementInfo("{\"remark\":\"\"}");
        supplementInfoBo.setType("type");
        final List<SupplementInfoBo> supplementInfoBos = Arrays.asList(supplementInfoBo);
        when(mockCustomerSupplementFeignClientProxy.querySupplementInfoV2(any(UserSupplementInfoReq.class)))
                .thenReturn(supplementInfoBos);

        // Run the test
        userSupplementServiceUnderTest.updateSupplementData(request);


    }

    @Test
    public void testUpdateSupplementData_PersonasFeignClientQuerySupplementInfoV2ReturnsNoItems() {
        // when
        String bizSerial = "bizSerial";

        PlcUserSupplement plcUserSupplement = new PlcUserSupplement();
        plcUserSupplement.setCaseNumber("test");
        when(mockUserSupplementRepository.findByBizSerial(bizSerial)).thenReturn(plcUserSupplement);

        // Setup
        final UpdateSupplementRequest request = UpdateSupplementRequest.builder()
                .bizSerial(bizSerial)
                .supplementInfo("supplementInfo")
                .build();
//        when(mockPersonasFeignClient.querySupplementInfoV2(
//                new UserSupplementInfoReq("uid", "type", "scene", "secScene", "bizSerial")))
//                .thenReturn(Collections.emptyList());

        // Run the test
        userSupplementServiceUnderTest.updateSupplementData(request);

    }

    @Test
    public void testUpdateImgStatus() {
        // Setup
        final UpdateImgStatusRequest request = UpdateImgStatusRequest.builder()
                .imgId("imgId")
                .build();

        // Run the test
        userSupplementServiceUnderTest.updateImgStatus(request);


    }

    @Test
    public void testQueryImgBase64ByImgId() {
        // Setup
        final ImageResponse expectedResult = ImageResponse.builder()
                .img("img")
                .build();

        // Configure ImagedataFeignClient.generalQueryImgInfo(...).
        final List<QueryImageInfoResp> queryImageInfoResps = Arrays.asList(QueryImageInfoResp.builder()
                .imgId("imageId")
                .imgType("ImageType")
                .imgTypeName("ImageTypeName")
                .imgBase64("img")
                .build());
//        when(mockImagedataFeignClient.generalQueryImgInfo(GeneralQueryImgInfo.builder()
//                .uid("uid")
//                .imgId("imgId")
//                .bizSerial("bizSerial")
//                .bizImgType("imageType")
//                .queryLatestPhoto(false)
//                .queryBase64(false)
//                .build())).thenReturn(queryImageInfoResps);

        // Run the test
        final ImageResponse result = userSupplementServiceUnderTest.queryImgBase64ByImgId("imgId", "imageType");

    }

    @Test
    public void testQueryImgBase64ByImgId_ImagedataFeignClientReturnsNoItems() {
        // Setup
        final ImageResponse expectedResult = ImageResponse.builder()
                .img("img")
                .build();
//        when(mockImagedataFeignClient.generalQueryImgInfo(GeneralQueryImgInfo.builder()
//                .uid("uid")
//                .imgId("imgId")
//                .bizSerial("bizSerial")
//                .bizImgType("imageType")
//                .queryLatestPhoto(false)
//                .queryBase64(false)
//                .build())).thenReturn(Collections.emptyList());

        // Run the test
        final ImageResponse result = userSupplementServiceUnderTest.queryImgBase64ByImgId("imgId", "imageType");


    }
}

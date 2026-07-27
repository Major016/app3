package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.Operation;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.ReviewCallModel;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.response.LightChannelResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.PlaceholderResolver;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class LightChannelServcieTest {

    @Mock
    private SmsSendService mockSmsSendService;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private PlaceholderResolver mockPlaceholderResolver;
    @Mock
    private ChannelSettingRepository mockChannelSettingRepository;
    @Mock
    private SmsTemplateRepository mockSmsTemplateRepository;
    @Mock
    private LightChannelRepository mockLightChannelRepository;
    @Mock
    private CaseApplyRecordService mockCaseApplyRecordService;
    @Mock
    private QueueSignHistoryRepository mockQueueSignHistoryRepository;
    @Mock
    private ChannelModifyLogRepository mockChannelModifyLogRepository;

    private LightChannelServcie lightChannelServcieUnderTest;

    @Before
    public void setUp() throws Exception {
        lightChannelServcieUnderTest = new LightChannelServcie(mockSmsSendService, mockCaseInfoRepository,
                mockPlaceholderResolver, mockChannelSettingRepository, mockSmsTemplateRepository);
        ReflectionTestUtils.setField(lightChannelServcieUnderTest, "lightChannelRepository",
                mockLightChannelRepository);
        ReflectionTestUtils.setField(lightChannelServcieUnderTest, "caseApplyRecordService",
                mockCaseApplyRecordService);
        ReflectionTestUtils.setField(lightChannelServcieUnderTest, "queueSignHistoryRepository",
                mockQueueSignHistoryRepository);
        ReflectionTestUtils.setField(lightChannelServcieUnderTest, "channelModifyLogRepository",
                mockChannelModifyLogRepository);
    }



    @Test(expected = CjjClientException.class)
    public void testAdd_LightChannelRepositoryExistsByQueueCodeReturnsTrue() {
        // Setup
        final LightChannel lightChannel = new LightChannel();
        lightChannel.setId(0L);
        lightChannel.setQueueCode("queueCode");
        lightChannel.setQueueName("queueName");
        lightChannel.setAgentCode("handCode");
        lightChannel.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannel.setStatus(CommonState.ENABLED);
        lightChannel.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel.setCreateName("realName");
        lightChannel.setUpdateName("realName");
        lightChannel.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel.setRemark("applyDescription");
        lightChannel.setReviewer("reviewer");
        lightChannel.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting = new ChannelSetting();
        lightChannel.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userCode("handCode")
                .handCode("handCode")
                .build();
        when(mockLightChannelRepository.existsByQueueCode("queueCode")).thenReturn(true);

        // Run the test
        lightChannelServcieUnderTest.add(lightChannel, userModel);
    }


    @Test
    public void testReviewCall() {
        // Setup
        final ReviewCallModel reviewCallModel = new ReviewCallModel();
        reviewCallModel.setApplyId(0L);
        reviewCallModel.setQueueId(0L);
        reviewCallModel.setApplyStatus(ApplyStatus.NOTAPPLY);
        reviewCallModel.setReviewDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reviewCallModel.setReviewer("reviewer");

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userCode("handCode")
                .handCode("handCode")
                .build();

        // Configure ChannelModifyLogRepository.getOne(...).
        final ChannelModifyLog channelModifyLog = new ChannelModifyLog();
        channelModifyLog.setId(0L);
        channelModifyLog.setQueueId(0L);
        channelModifyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelModifyLog.setCreateName("realName");
        channelModifyLog.setOperation(Operation.ADD);
        final LightChannelHistory lightChannelHistory = new LightChannelHistory();
        lightChannelHistory.setId(0L);
        lightChannelHistory.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelHistory.setStatus(CommonState.ENABLED);
        lightChannelHistory.setReviewer("reviewer");
        lightChannelHistory.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetHistory channelSetHistory = new ChannelSetHistory();
        channelSetHistory.setId(0L);
        channelSetHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelSetHistory.setCreateName("realName");
        lightChannelHistory.setChannelSetHistory(new HashSet<>(Arrays.asList(channelSetHistory)));
        channelModifyLog.setLightChannelHistory(lightChannelHistory);
        when(mockChannelModifyLogRepository.getOne(0L)).thenReturn(channelModifyLog);

        // Configure LightChannelRepository.getOne(...).
        final LightChannel lightChannel = new LightChannel();
        lightChannel.setId(0L);
        lightChannel.setQueueCode("queueCode");
        lightChannel.setQueueName("queueName");
        lightChannel.setAgentCode("handCode");
        lightChannel.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannel.setStatus(CommonState.ENABLED);
        lightChannel.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel.setCreateName("realName");
        lightChannel.setUpdateName("realName");
        lightChannel.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel.setRemark("applyDescription");
        lightChannel.setReviewer("reviewer");
        lightChannel.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting = new ChannelSetting();
        lightChannel.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));
        when(mockLightChannelRepository.getOne(0L)).thenReturn(lightChannel);

        // Configure CaseInfoRepository.findAll(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("caseNumber");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final Iterable<CaseInfo> caseInfos = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(caseInfos);

        // Run the test
        lightChannelServcieUnderTest.reviewCall(reviewCallModel, userModel);


    }

    @Test
    public void testReviewCall_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final ReviewCallModel reviewCallModel = new ReviewCallModel();
        reviewCallModel.setApplyId(0L);
        reviewCallModel.setQueueId(0L);
        reviewCallModel.setApplyStatus(ApplyStatus.NOTAPPLY);
        reviewCallModel.setReviewDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        reviewCallModel.setReviewer("reviewer");

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userCode("handCode")
                .handCode("handCode")
                .build();

        // Configure ChannelModifyLogRepository.getOne(...).
        final ChannelModifyLog channelModifyLog = new ChannelModifyLog();
        channelModifyLog.setId(0L);
        channelModifyLog.setQueueId(0L);
        channelModifyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelModifyLog.setCreateName("realName");
        channelModifyLog.setOperation(Operation.ADD);
        final LightChannelHistory lightChannelHistory = new LightChannelHistory();
        lightChannelHistory.setId(0L);
        lightChannelHistory.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelHistory.setStatus(CommonState.ENABLED);
        lightChannelHistory.setReviewer("reviewer");
        lightChannelHistory.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetHistory channelSetHistory = new ChannelSetHistory();
        channelSetHistory.setId(0L);
        channelSetHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelSetHistory.setCreateName("realName");
        lightChannelHistory.setChannelSetHistory(new HashSet<>(Arrays.asList(channelSetHistory)));
        channelModifyLog.setLightChannelHistory(lightChannelHistory);
        when(mockChannelModifyLogRepository.getOne(0L)).thenReturn(channelModifyLog);

        // Configure LightChannelRepository.getOne(...).
        final LightChannel lightChannel = new LightChannel();
        lightChannel.setId(0L);
        lightChannel.setQueueCode("queueCode");
        lightChannel.setQueueName("queueName");
        lightChannel.setAgentCode("handCode");
        lightChannel.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannel.setStatus(CommonState.ENABLED);
        lightChannel.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel.setCreateName("realName");
        lightChannel.setUpdateName("realName");
        lightChannel.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel.setRemark("applyDescription");
        lightChannel.setReviewer("reviewer");
        lightChannel.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting = new ChannelSetting();
        lightChannel.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));
        when(mockLightChannelRepository.getOne(0L)).thenReturn(lightChannel);

//        when(mockCaseInfoRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        lightChannelServcieUnderTest.reviewCall(reviewCallModel, userModel);


    }

    @Test
    public void testUpdate() {
        // Setup
        final LightChannel lightChannelRequest = new LightChannel();
        lightChannelRequest.setId(0L);
        lightChannelRequest.setQueueCode("queueCode");
        lightChannelRequest.setQueueName("queueName");
        lightChannelRequest.setAgentCode("handCode");
        lightChannelRequest.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelRequest.setStatus(CommonState.ENABLED);
        lightChannelRequest.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannelRequest.setCreateName("realName");
        lightChannelRequest.setUpdateName("realName");
        lightChannelRequest.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannelRequest.setRemark("applyDescription");
        lightChannelRequest.setReviewer("reviewer");
        lightChannelRequest.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting = new ChannelSetting();
        lightChannelRequest.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userCode("handCode")
                .handCode("handCode")
                .build();
        when(mockLightChannelRepository.countByQueueCode("queueCode", 0L)).thenReturn(0);

        // Configure LightChannelRepository.findById(...).
        final LightChannel lightChannel1 = new LightChannel();
        lightChannel1.setId(0L);
        lightChannel1.setQueueCode("queueCode");
        lightChannel1.setQueueName("queueName");
        lightChannel1.setAgentCode("handCode");
        lightChannel1.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannel1.setStatus(CommonState.ENABLED);
        lightChannel1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel1.setCreateName("realName");
        lightChannel1.setUpdateName("realName");
        lightChannel1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel1.setRemark("applyDescription");
        lightChannel1.setReviewer("reviewer");
        lightChannel1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting1 = new ChannelSetting();
        lightChannel1.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting1)));
        final Optional<LightChannel> lightChannel = Optional.of(lightChannel1);
        when(mockLightChannelRepository.findById(0L)).thenReturn(lightChannel);

        // Configure ChannelModifyLogRepository.save(...).
        final ChannelModifyLog channelModifyLog = new ChannelModifyLog();
        channelModifyLog.setId(0L);
        channelModifyLog.setQueueId(0L);
        channelModifyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelModifyLog.setCreateName("realName");
        channelModifyLog.setOperation(Operation.ADD);
        final LightChannelHistory lightChannelHistory = new LightChannelHistory();
        lightChannelHistory.setId(0L);
        lightChannelHistory.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelHistory.setStatus(CommonState.ENABLED);
        lightChannelHistory.setReviewer("reviewer");
        lightChannelHistory.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetHistory channelSetHistory = new ChannelSetHistory();
        channelSetHistory.setId(0L);
        channelSetHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelSetHistory.setCreateName("realName");
        lightChannelHistory.setChannelSetHistory(new HashSet<>(Arrays.asList(channelSetHistory)));
        channelModifyLog.setLightChannelHistory(lightChannelHistory);
        final ChannelModifyLog s = new ChannelModifyLog();
        s.setId(0L);
        s.setQueueId(0L);
        s.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        s.setCreateName("realName");
        s.setOperation(Operation.ADD);
        final LightChannelHistory lightChannelHistory1 = new LightChannelHistory();
        lightChannelHistory1.setId(0L);
        lightChannelHistory1.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelHistory1.setStatus(CommonState.ENABLED);
        lightChannelHistory1.setReviewer("reviewer");
        lightChannelHistory1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetHistory channelSetHistory1 = new ChannelSetHistory();
        channelSetHistory1.setId(0L);
        channelSetHistory1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelSetHistory1.setCreateName("realName");
        lightChannelHistory1.setChannelSetHistory(new HashSet<>(Arrays.asList(channelSetHistory1)));
        s.setLightChannelHistory(lightChannelHistory1);
        when(mockChannelModifyLogRepository.save(any(ChannelModifyLog.class))).thenReturn(channelModifyLog);

        // Run the test
        lightChannelServcieUnderTest.update(lightChannelRequest, userModel);


    }

    @Test(expected = CjjClientException.class)
    public void testUpdate_LightChannelRepositoryFindByIdReturnsAbsent() {
        // Setup
        final LightChannel lightChannelRequest = new LightChannel();
        lightChannelRequest.setId(0L);
        lightChannelRequest.setQueueCode("queueCode");
        lightChannelRequest.setQueueName("queueName");
        lightChannelRequest.setAgentCode("handCode");
        lightChannelRequest.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelRequest.setStatus(CommonState.ENABLED);
        lightChannelRequest.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannelRequest.setCreateName("realName");
        lightChannelRequest.setUpdateName("realName");
        lightChannelRequest.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannelRequest.setRemark("applyDescription");
        lightChannelRequest.setReviewer("reviewer");
        lightChannelRequest.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting = new ChannelSetting();
        lightChannelRequest.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));

        final UserModel userModel = UserModel.builder()
                .realName("realName")
                .userCode("handCode")
                .handCode("handCode")
                .build();
        when(mockLightChannelRepository.countByQueueCode("queueCode", 0L)).thenReturn(0);
        when(mockLightChannelRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        lightChannelServcieUnderTest.update(lightChannelRequest, userModel);
    }

    @Test
    public void testView() {
        // Setup
        final LightChannelResponse expectedResult = new LightChannelResponse();
        final ChannelSetting channelSetting = new ChannelSetting();
        expectedResult.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));
        final QueueSignHistory queueSignHistory = new QueueSignHistory();
        queueSignHistory.setQueueId(0L);
        queueSignHistory.setSignContent("applyDescription");
        queueSignHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        queueSignHistory.setCreateName("realName");
        expectedResult.setQueueSignHistoryList(Arrays.asList(queueSignHistory));

        // Configure LightChannelRepository.findById(...).
        final LightChannel lightChannel1 = new LightChannel();
        lightChannel1.setId(0L);
        lightChannel1.setQueueCode("queueCode");
        lightChannel1.setQueueName("queueName");
        lightChannel1.setAgentCode("handCode");
        lightChannel1.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannel1.setStatus(CommonState.ENABLED);
        lightChannel1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel1.setCreateName("realName");
        lightChannel1.setUpdateName("realName");
        lightChannel1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel1.setRemark("applyDescription");
        lightChannel1.setReviewer("reviewer");
        lightChannel1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting1 = new ChannelSetting();
        lightChannel1.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting1)));
        final Optional<LightChannel> lightChannel = Optional.of(lightChannel1);
        when(mockLightChannelRepository.findById(0L)).thenReturn(lightChannel);

        // Configure QueueSignHistoryRepository.findAll(...).
        final QueueSignHistory queueSignHistory1 = new QueueSignHistory();
        queueSignHistory1.setId(0L);
        queueSignHistory1.setQueueId(0L);
        queueSignHistory1.setSignContent("applyDescription");
        queueSignHistory1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        queueSignHistory1.setCreateName("realName");
        final Iterable<QueueSignHistory> queueSignHistories = Arrays.asList(queueSignHistory1);
        when(mockQueueSignHistoryRepository.findAll(any(Predicate.class))).thenReturn(queueSignHistories);

        // Run the test
        final LightChannelResponse result = lightChannelServcieUnderTest.view(0L);

    }

    @Test(expected = NoSuchElementException.class)
    public void testView_LightChannelRepositoryReturnsAbsent() {
        // Setup
        when(mockLightChannelRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        lightChannelServcieUnderTest.view(0L);
    }

    @Test
    public void testView_QueueSignHistoryRepositoryReturnsNoItems() {
        // Setup
        final LightChannelResponse expectedResult = new LightChannelResponse();
        final ChannelSetting channelSetting = new ChannelSetting();
        expectedResult.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));
        final QueueSignHistory queueSignHistory = new QueueSignHistory();
        queueSignHistory.setQueueId(0L);
        queueSignHistory.setSignContent("applyDescription");
        queueSignHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        queueSignHistory.setCreateName("realName");
        expectedResult.setQueueSignHistoryList(Arrays.asList(queueSignHistory));

        // Configure LightChannelRepository.findById(...).
        final LightChannel lightChannel1 = new LightChannel();
        lightChannel1.setId(0L);
        lightChannel1.setQueueCode("queueCode");
        lightChannel1.setQueueName("queueName");
        lightChannel1.setAgentCode("handCode");
        lightChannel1.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannel1.setStatus(CommonState.ENABLED);
        lightChannel1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel1.setCreateName("realName");
        lightChannel1.setUpdateName("realName");
        lightChannel1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel1.setRemark("applyDescription");
        lightChannel1.setReviewer("reviewer");
        lightChannel1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting1 = new ChannelSetting();
        lightChannel1.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting1)));
        final Optional<LightChannel> lightChannel = Optional.of(lightChannel1);
        when(mockLightChannelRepository.findById(0L)).thenReturn(lightChannel);

        when(mockQueueSignHistoryRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final LightChannelResponse result = lightChannelServcieUnderTest.view(0L);

    }

    @Test
    public void testUpdateStatus() {
        // Setup
        // Configure LightChannelRepository.findById(...).
        final LightChannel lightChannel1 = new LightChannel();
        lightChannel1.setId(0L);
        lightChannel1.setQueueCode("queueCode");
        lightChannel1.setQueueName("queueName");
        lightChannel1.setAgentCode("handCode");
        lightChannel1.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannel1.setStatus(CommonState.ENABLED);
        lightChannel1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel1.setCreateName("realName");
        lightChannel1.setUpdateName("realName");
        lightChannel1.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel1.setRemark("applyDescription");
        lightChannel1.setReviewer("reviewer");
        lightChannel1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting = new ChannelSetting();
        lightChannel1.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));
        final Optional<LightChannel> lightChannel = Optional.of(lightChannel1);
        when(mockLightChannelRepository.findById(0L)).thenReturn(lightChannel);

        // Run the test
        lightChannelServcieUnderTest.updateStatus(0L);


    }

    @Test(expected = CjjClientException.class)
    public void testUpdateStatus_LightChannelRepositoryFindByIdReturnsAbsent() {
        // Setup
        when(mockLightChannelRepository.findById(0L)).thenReturn(Optional.empty());

        // Run the test
        lightChannelServcieUnderTest.updateStatus(0L);
    }

    @Test
    public void testGetAll() {
        // Setup
        final BooleanBuilder booleanBuilder = new BooleanBuilder(null);

        // Configure LightChannelRepository.findAll(...).
        final LightChannel lightChannel = new LightChannel();
        lightChannel.setId(0L);
        lightChannel.setQueueCode("queueCode");
        lightChannel.setQueueName("queueName");
        lightChannel.setAgentCode("handCode");
        lightChannel.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannel.setStatus(CommonState.ENABLED);
        lightChannel.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel.setCreateName("realName");
        lightChannel.setUpdateName("realName");
        lightChannel.setTimeModified(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        lightChannel.setRemark("applyDescription");
        lightChannel.setReviewer("reviewer");
        lightChannel.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetting channelSetting = new ChannelSetting();
        lightChannel.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));
        final Page<LightChannel> lightChannels = new PageImpl<>(Arrays.asList(lightChannel));
        when(mockLightChannelRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
                .thenReturn(lightChannels);

        // Run the test
        final Page<LightChannel> result = lightChannelServcieUnderTest.getAll(booleanBuilder, PageRequest.of(0, 1));

        // Verify the results
    }

    @Test
    public void testGetAll_LightChannelRepositoryReturnsNoItems() {
        // Setup
        final BooleanBuilder booleanBuilder = new BooleanBuilder(null);
        when(mockLightChannelRepository.findAll(eq(new BooleanBuilder(null)), any(Pageable.class)))
                .thenReturn(new PageImpl<>(Collections.emptyList()));

        // Run the test
        final Page<LightChannel> result = lightChannelServcieUnderTest.getAll(booleanBuilder, PageRequest.of(0, 1));

        // Verify the results
    }

    @Test
    public void testGetAllChannelHistory() {
        // Setup
        final ChannelModifyLog channelModifyLog = new ChannelModifyLog();
        channelModifyLog.setId(0L);
        channelModifyLog.setQueueId(0L);
        channelModifyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelModifyLog.setCreateName("realName");
        channelModifyLog.setOperation(Operation.ADD);
        final LightChannelHistory lightChannelHistory = new LightChannelHistory();
        lightChannelHistory.setId(0L);
        lightChannelHistory.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelHistory.setStatus(CommonState.ENABLED);
        lightChannelHistory.setReviewer("reviewer");
        lightChannelHistory.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetHistory channelSetHistory = new ChannelSetHistory();
        channelSetHistory.setId(0L);
        channelSetHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelSetHistory.setCreateName("realName");
        lightChannelHistory.setChannelSetHistory(new HashSet<>(Arrays.asList(channelSetHistory)));
        channelModifyLog.setLightChannelHistory(lightChannelHistory);
        final List<ChannelModifyLog> expectedResult = Arrays.asList(channelModifyLog);

        // Configure ChannelModifyLogRepository.findAll(...).
        final ChannelModifyLog channelModifyLog1 = new ChannelModifyLog();
        channelModifyLog1.setId(0L);
        channelModifyLog1.setQueueId(0L);
        channelModifyLog1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelModifyLog1.setCreateName("realName");
        channelModifyLog1.setOperation(Operation.ADD);
        final LightChannelHistory lightChannelHistory1 = new LightChannelHistory();
        lightChannelHistory1.setId(0L);
        lightChannelHistory1.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelHistory1.setStatus(CommonState.ENABLED);
        lightChannelHistory1.setReviewer("reviewer");
        lightChannelHistory1.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetHistory channelSetHistory1 = new ChannelSetHistory();
        channelSetHistory1.setId(0L);
        channelSetHistory1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelSetHistory1.setCreateName("realName");
        lightChannelHistory1.setChannelSetHistory(new HashSet<>(Arrays.asList(channelSetHistory1)));
        channelModifyLog1.setLightChannelHistory(lightChannelHistory1);
        final Iterable<ChannelModifyLog> channelModifyLogs = Arrays.asList(channelModifyLog1);
        when(mockChannelModifyLogRepository.findAll(any(Predicate.class))).thenReturn(channelModifyLogs);

        // Run the test
        final List<ChannelModifyLog> result = lightChannelServcieUnderTest.getAllChannelHistory(0L);

    }

    @Test
    public void testGetAllChannelHistory_ChannelModifyLogRepositoryReturnsNoItems() {
        // Setup
        when(mockChannelModifyLogRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final List<ChannelModifyLog> result = lightChannelServcieUnderTest.getAllChannelHistory(0L);

    }

    @Test
    public void testApplyRecord() {
        lightChannelServcieUnderTest.applyRecord(0L, UserModel.builder()
                .realName("realName")
                .userCode("handCode")
                .handCode("handCode")
                .build());
    }

    @Test
    public void testViewBusinessMessage() {
        // Setup
        final LightChannelResponse expectedResult = new LightChannelResponse();
        final ChannelSetting channelSetting = new ChannelSetting();
        expectedResult.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));
        final QueueSignHistory queueSignHistory = new QueueSignHistory();
        queueSignHistory.setQueueId(0L);
        queueSignHistory.setSignContent("applyDescription");
        queueSignHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        queueSignHistory.setCreateName("realName");
        expectedResult.setQueueSignHistoryList(Arrays.asList(queueSignHistory));

        // Configure ChannelModifyLogRepository.getOne(...).
        final ChannelModifyLog channelModifyLog = new ChannelModifyLog();
        channelModifyLog.setId(0L);
        channelModifyLog.setQueueId(0L);
        channelModifyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelModifyLog.setCreateName("realName");
        channelModifyLog.setOperation(Operation.ADD);
        final LightChannelHistory lightChannelHistory = new LightChannelHistory();
        lightChannelHistory.setId(0L);
        lightChannelHistory.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelHistory.setStatus(CommonState.ENABLED);
        lightChannelHistory.setReviewer("reviewer");
        lightChannelHistory.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetHistory channelSetHistory = new ChannelSetHistory();
        channelSetHistory.setId(0L);
        channelSetHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelSetHistory.setCreateName("realName");
        lightChannelHistory.setChannelSetHistory(new HashSet<>(Arrays.asList(channelSetHistory)));
        channelModifyLog.setLightChannelHistory(lightChannelHistory);
        when(mockChannelModifyLogRepository.getOne(0L)).thenReturn(channelModifyLog);

        // Configure QueueSignHistoryRepository.findAll(...).
        final QueueSignHistory queueSignHistory1 = new QueueSignHistory();
        queueSignHistory1.setId(0L);
        queueSignHistory1.setQueueId(0L);
        queueSignHistory1.setSignContent("applyDescription");
        queueSignHistory1.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        queueSignHistory1.setCreateName("realName");
        final Iterable<QueueSignHistory> queueSignHistories = Arrays.asList(queueSignHistory1);
        when(mockQueueSignHistoryRepository.findAll(any(Predicate.class))).thenReturn(queueSignHistories);

        // Run the test
        final LightChannelResponse result = lightChannelServcieUnderTest.viewBusinessMessage(0L);

    }

    @Test
    public void testViewBusinessMessage_QueueSignHistoryRepositoryReturnsNoItems() {
        // Setup
        final LightChannelResponse expectedResult = new LightChannelResponse();
        final ChannelSetting channelSetting = new ChannelSetting();
        expectedResult.setChannelSettingSet(new HashSet<>(Arrays.asList(channelSetting)));
        final QueueSignHistory queueSignHistory = new QueueSignHistory();
        queueSignHistory.setQueueId(0L);
        queueSignHistory.setSignContent("applyDescription");
        queueSignHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        queueSignHistory.setCreateName("realName");
        expectedResult.setQueueSignHistoryList(Arrays.asList(queueSignHistory));

        // Configure ChannelModifyLogRepository.getOne(...).
        final ChannelModifyLog channelModifyLog = new ChannelModifyLog();
        channelModifyLog.setId(0L);
        channelModifyLog.setQueueId(0L);
        channelModifyLog.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelModifyLog.setCreateName("realName");
        channelModifyLog.setOperation(Operation.ADD);
        final LightChannelHistory lightChannelHistory = new LightChannelHistory();
        lightChannelHistory.setId(0L);
        lightChannelHistory.setChannelStatus(ApplyStatus.NOTAPPLY);
        lightChannelHistory.setStatus(CommonState.ENABLED);
        lightChannelHistory.setReviewer("reviewer");
        lightChannelHistory.setReviewerDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        final ChannelSetHistory channelSetHistory = new ChannelSetHistory();
        channelSetHistory.setId(0L);
        channelSetHistory.setTimeCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        channelSetHistory.setCreateName("realName");
        lightChannelHistory.setChannelSetHistory(new HashSet<>(Arrays.asList(channelSetHistory)));
        channelModifyLog.setLightChannelHistory(lightChannelHistory);
        when(mockChannelModifyLogRepository.getOne(0L)).thenReturn(channelModifyLog);

        when(mockQueueSignHistoryRepository.findAll(any(Predicate.class))).thenReturn(Collections.emptyList());

        // Run the test
        final LightChannelResponse result = lightChannelServcieUnderTest.viewBusinessMessage(0L);


    }
}

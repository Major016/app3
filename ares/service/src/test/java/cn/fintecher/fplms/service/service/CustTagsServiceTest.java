package cn.fintecher.fplms.service.service;

import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.DayJobLog;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.job.context.CustTagesContext;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.repository.mt.BatchJobStatusChildRepository;
import cn.fintecher.fplms.service.service.featurehub.FeaturehubService;
import cn.fintecher.fplms.service.service.magic.MagicService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CustTagsServiceTest {

    @Mock
    private DistributedLock mockDistributedLock;
    @Mock
    private BatchJobStatusRepository mockBatchJobStatusRepository;
    @Mock
    private RedisTemplate mockRedisTemplate;
    @Mock
    private BatchJobStatusChildRepository mockBatchJobStatusChildRepository;
    @Mock
    private DayJobLogRepository mockDayJobLogRepository;
    @Mock
    private CaseInfoRepository mockCaseInfoRepository;
    @Mock
    private UserTagRepository mockUserTagRepository;
    @Mock
    private FeaturehubService mockFeaturehubService;
    @Mock
    private MagicService mockMagicService;
    @Mock
    private ThreadPoolTaskExecutor mockOutSourceCustTagsExecutor;
    @Mock
    private Configs mockConfigs;
    @Mock
    private PlcCustSnapshotTagsRepository mockPlcCustSnapshotTagsRepository;

    @InjectMocks
    private CustTagsService custTagsServiceUnderTest;

    @Test
    public void testGetJobType() {
        custTagsServiceUnderTest.getJobType();
    }

    @Test
    public void testRun() {
        // Setup
        final CustTagesContext custTagesContext = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");
//        when(mockBatchJobStatusChildRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB", "shardingItem"))
//                .thenReturn("result");

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

//        doAnswer(invocation -> {
//            ((Runnable) invocation.getArguments()[0]).run();
//            return null;
//        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
//        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setDescription("description");
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setVisible(0);
        final Set<UserTag> userTags1 = new HashSet<>(Arrays.asList(userTag1));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags1);

//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

//        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
//                "DONE")).thenReturn(0L);

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
//        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.run(custTagesContext);


    }

    @Test
    public void testRun_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final CustTagesContext custTagesContext = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");
//        when(mockBatchJobStatusChildRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB", "shardingItem"))
//                .thenReturn("result");
//        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(Collections.emptyList());

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

//        doAnswer(invocation -> {
//            ((Runnable) invocation.getArguments()[0]).run();
//            return null;
//        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
//        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setDescription("description");
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setVisible(0);
        final Set<UserTag> userTags1 = new HashSet<>(Arrays.asList(userTag1));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags1);

//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

//        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
//                "DONE")).thenReturn(0L);

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
//        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.run(custTagesContext);


    }

    @Test
    public void testRun_UserTagRepositoryFindTagsByTagSourceReturnsNoItems() {
        // Setup
        final CustTagesContext custTagesContext = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");
//        when(mockBatchJobStatusChildRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB", "shardingItem"))
//                .thenReturn("result");

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(Collections.emptyList());
//        doAnswer(invocation -> {
//            ((Runnable) invocation.getArguments()[0]).run();
//            return null;
//        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
//        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final Set<UserTag> userTags = new HashSet<>(Arrays.asList(userTag));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags);

//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

//        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
//                "DONE")).thenReturn(0L);

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
//        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.run(custTagesContext);

    }

    @Test
    public void testRun_ConfigsReturnsNoItems() {
        // Setup
        final CustTagesContext custTagesContext = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");
//        when(mockBatchJobStatusChildRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB", "shardingItem"))
//                .thenReturn("result");

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

//        doAnswer(invocation -> {
//            ((Runnable) invocation.getArguments()[0]).run();
//            return null;
//        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
//        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Collections.emptyList());

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setDescription("description");
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setVisible(0);
        final Set<UserTag> userTags1 = new HashSet<>(Arrays.asList(userTag1));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags1);

//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

//        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
//                "DONE")).thenReturn(0L);

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
//        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.run(custTagesContext);


    }

    @Test
    public void testRun_UserTagRepositoryFindUserTagSetByCaseIdReturnsNoItems() {
        // Setup
        final CustTagesContext custTagesContext = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");
//        when(mockBatchJobStatusChildRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB", "shardingItem"))
//                .thenReturn("result");

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

//        doAnswer(invocation -> {
//            ((Runnable) invocation.getArguments()[0]).run();
//            return null;
//        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
//        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(Collections.emptySet());
//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

//        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
//                "DONE")).thenReturn(0L);

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
//        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.run(custTagesContext);


    }

    @Test
    public void testRun_BatchJobStatusRepositoryFindBeginDateByTypeReturnsNull() {
        // Setup
        final CustTagesContext custTagesContext = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");
//        when(mockBatchJobStatusChildRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB", "shardingItem"))
//                .thenReturn("result");

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
//        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

//        doAnswer(invocation -> {
//            ((Runnable) invocation.getArguments()[0]).run();
//            return null;
//        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
//        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setDescription("description");
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setVisible(0);
        final Set<UserTag> userTags1 = new HashSet<>(Arrays.asList(userTag1));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags1);

//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

//        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
//                "DONE")).thenReturn(0L);
//        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(null);

        // Run the test
        custTagsServiceUnderTest.run(custTagesContext);


    }

    @Test
    public void testIsExecute() {
        // Setup
        final CustTagesContext custTagesContext = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");

        // Run the test
        final boolean result = custTagsServiceUnderTest.isExecute("batchNo", custTagesContext);


    }

    @Test
    public void testExecuteAndStop() {
        // Setup
        final CustTagesContext context = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setDescription("description");
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setVisible(0);
        final Set<UserTag> userTags1 = new HashSet<>(Arrays.asList(userTag1));
        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags1);

        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
                "DONE")).thenReturn(0L);
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.executeAndStop(context);


    }

    @Test
    public void testExecuteAndStop_CaseInfoRepositoryReturnsNoItems() {
        // Setup
        final CustTagesContext context = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();
        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(Collections.emptyList());

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

//        doAnswer(invocation -> {
//            ((Runnable) invocation.getArguments()[0]).run();
//            return null;
//        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
//        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setDescription("description");
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setVisible(0);
        final Set<UserTag> userTags1 = new HashSet<>(Arrays.asList(userTag1));
//        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags1);

//        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

//        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
//        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
//                "DONE")).thenReturn(0L);
//        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
//        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.executeAndStop(context);


    }

    @Test
    public void testExecuteAndStop_UserTagRepositoryFindTagsByTagSourceReturnsNoItems() {
        // Setup
        final CustTagesContext context = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(Collections.emptyList());
        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final Set<UserTag> userTags = new HashSet<>(Arrays.asList(userTag));
        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags);

        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
                "DONE")).thenReturn(0L);
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.executeAndStop(context);


    }

    @Test
    public void testExecuteAndStop_ConfigsReturnsNoItems() {
        // Setup
        final CustTagesContext context = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Collections.emptyList());

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setDescription("description");
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setVisible(0);
        final Set<UserTag> userTags1 = new HashSet<>(Arrays.asList(userTag1));
        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags1);

        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
                "DONE")).thenReturn(0L);
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.executeAndStop(context);


    }

    @Test
    public void testExecuteAndStop_UserTagRepositoryFindUserTagSetByCaseIdReturnsNoItems() {
        // Setup
        final CustTagesContext context = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));
        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(Collections.emptySet());
        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);
        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
                "DONE")).thenReturn(0L);
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");

        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);

        // Run the test
        custTagsServiceUnderTest.executeAndStop(context);


    }

    @Test
    public void testExecuteAndStop_BatchJobStatusRepositoryFindBeginDateByTypeReturnsNull() {
        // Setup
        final CustTagesContext context = CustTagesContext.builder()
                .shardingTotal(0)
                .shardingItem(0)
                .batchNo("batchNo")
                .build();

        // Configure CaseInfoRepository.findIdsForOutsourceTags(...).
        final CaseInfo caseInfo = new CaseInfo();
        caseInfo.setId(0L);
        caseInfo.setCaseNumber("customerNo");
        caseInfo.setUid("uid");
        caseInfo.setTotalOverduePrincipal(new BigDecimal("0.00"));
        caseInfo.setTotalUnpaidPrincipal(new BigDecimal("0.00"));
        final List<CaseInfo> caseInfoList = Arrays.asList(caseInfo);
        when(mockCaseInfoRepository.findIdsForOutsourceTags(0, 0)).thenReturn(caseInfoList);

        // Configure UserTagRepository.findTagsByTagSource(...).
        final UserTag userTag = new UserTag();
        userTag.setId(0L);
        userTag.setCode("code");
        userTag.setDescription("description");
        userTag.setProperty(CommonFlag.YES);
        userTag.setVisible(0);
        final List<UserTag> userTags = Arrays.asList(userTag);
//        when(mockUserTagRepository.findTagsByTagSource("name")).thenReturn(userTags);

        doAnswer(invocation -> {
            ((Runnable) invocation.getArguments()[0]).run();
            return null;
        }).when(mockOutSourceCustTagsExecutor).execute(any(Runnable.class));
        when(mockConfigs.getAresIgnoreTagValue()).thenReturn(Arrays.asList("value"));

        // Configure UserTagRepository.findUserTagSetByCaseId(...).
        final UserTag userTag1 = new UserTag();
        userTag1.setId(0L);
        userTag1.setCode("code");
        userTag1.setDescription("description");
        userTag1.setProperty(CommonFlag.YES);
        userTag1.setVisible(0);
        final Set<UserTag> userTags1 = new HashSet<>(Arrays.asList(userTag1));
        when(mockUserTagRepository.findUserTagSetByCaseId(0L)).thenReturn(userTags1);

        when(mockFeaturehubService.getValue(any(FeatureValueReq.class))).thenReturn(new HashMap<>());
//        when(mockMagicService.getValue("uid", Arrays.asList("value"), new HashMap<>())).thenReturn(new HashMap<>());
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(mockBatchJobStatusChildRepository.findDoneStatusByType("batchNo", "SYNC_CUST_TAGS_JOB",
                "DONE")).thenReturn(0L);
        when(mockBatchJobStatusRepository.findStatus("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn("result");
        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(null);

        // Run the test
        custTagsServiceUnderTest.executeAndStop(context);


    }

    @Test
    public void testGetJobStatus() {
        // Setup
        final BatchJobStatus expectedResult = new BatchJobStatus();
        expectedResult.setJobType("jobType");
        expectedResult.setStatus("status");
        expectedResult.setBatchNo("batchNo");
        expectedResult.setDay(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCompleteCount(0L);
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Run the test
        final BatchJobStatus result = custTagsServiceUnderTest.getJobStatus(0L, "status", "batchNo", "jobType");

    }

    @Test
    public void testGetChildJobStatus() {
        // Setup
        final BatchJobStatusChild expectedResult = new BatchJobStatusChild();
        expectedResult.setJobType("jobType");
        expectedResult.setShardingItem("shardingItem");
        expectedResult.setStatus("status");
        expectedResult.setBatchNo("batchNo");
        expectedResult.setDay(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setCompleteCount(0L);
        expectedResult.setCreatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        expectedResult.setUpdatedAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        // Run the test
        final BatchJobStatusChild result = custTagsServiceUnderTest.getChildJobStatus(0L, "status", "batchNo",
                "jobType", 0);

    }

    @Test
    public void testSaveJobLog() {
        // Setup
        // Configure BatchJobStatusRepository.findBeginDateByType(...).
        final Date date = new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime();
        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(date);
        ValueOperations valueOperations = Mockito.mock(ValueOperations.class);

        when(mockRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // Run the test
        custTagsServiceUnderTest.saveJobLog("batchNo");


    }

    @Test
    public void testSaveJobLog_BatchJobStatusRepositoryReturnsNull() {
        // Setup
        when(mockBatchJobStatusRepository.findBeginDateByType("batchNo", "SYNC_CUST_TAGS_JOB")).thenReturn(null);

        // Run the test
        custTagsServiceUnderTest.saveJobLog("batchNo");

    }
}

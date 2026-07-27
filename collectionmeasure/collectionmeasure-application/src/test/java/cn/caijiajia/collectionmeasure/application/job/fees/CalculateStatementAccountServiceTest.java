package cn.caijiajia.collectionmeasure.application.job.fees;

import cn.caijiajia.collectionmeasure.application.job.context.impl.StatementAccountJobContext;
import cn.caijiajia.collectionmeasure.application.service.fees.StatementAccountService;
import cn.caijiajia.collectionmeasure.application.utils.DateUtils;
import cn.caijiajia.collectionmeasure.domain.enums.FeeCheckInfoStatus;
import cn.caijiajia.collectionmeasure.domain.enums.FrequencyEnum;
import cn.caijiajia.collectionmeasure.domain.enums.JobType;
import cn.caijiajia.collectionmeasure.domain.enums.RedisLockKey;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BatchJobStatusDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.CheckInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.FeeTypeInfoDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeStatementAccountInfo;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalculateStatementAccountServiceTest {

    @Mock
    private FeeTypeInfoDAO mockFeeTypeInfoDAO;
    @Mock
    private BatchJobStatusDAO batchJobStatusDAO;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private CheckInfoDAO mockCheckInfoDAO;
    @Mock
    private StatementAccountService mockStatementAccountService;

    @InjectMocks
    private CalculateStatementAccountService calculateStatementAccountServiceUnderTest;

    @Test
    void testPrepareContext() {
        // Setup
        final StatementAccountJobContext context = new StatementAccountJobContext();
        context.setJobType(JobType.BASE_INDICATORS_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.QUEUE_TARGET_IMPORT_JOB);
        context.setShardingTotal(0);
        context.setShardingItem(0);
        context.setFrequency(FrequencyEnum.BY_MONTH);

        // Run the test
        calculateStatementAccountServiceUnderTest.prepareContext(context);

        // Verify the results
    }

    @Test
    void testIsExecute() {
        // Setup
        final StatementAccountJobContext context = new StatementAccountJobContext();
        context.setJobType(JobType.BASE_INDICATORS_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.QUEUE_TARGET_IMPORT_JOB);
        context.setBatchNo("batchNo");
        context.setShardingTotal(0);
        context.setShardingItem(0);
        context.setFrequency(FrequencyEnum.MANUAL);

        // Run the test
        final boolean result = calculateStatementAccountServiceUnderTest.isExecute(context);

        // Verify the results
        assertThat(result).isFalse();
    }

    @Test
    void testDealData() {
        // Setup
        final StatementAccountJobContext context = new StatementAccountJobContext();
        context.setJobType(JobType.BASE_INDICATORS_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.QUEUE_TARGET_IMPORT_JOB);
        context.setShardingTotal(0);
        context.setShardingItem(0);
        context.setFrequency(FrequencyEnum.MANUAL);

//        when(mockFeeTypeInfoDAO.selectFeeCodeByFrequency(FrequencyEnum.MANUAL.getCode(), context.getShardingTotal(), context.getShardingItem()))
//                .thenReturn(Arrays.asList("feeCode"));

        // Configure CheckInfoDAO.selectSimpleFeeCheckInfo(...).
        final FeeCheckInfo feeCheckInfo = new FeeCheckInfo();
        feeCheckInfo.setId(0L);
        feeCheckInfo.setBizId("bizId");
        feeCheckInfo.setFeeCode("feeCode");
        feeCheckInfo.setCheckCode("checkCode");
        feeCheckInfo.setBatchNo("batchNo");
        final List<FeeCheckInfo> feeCheckInfoList = Arrays.asList(feeCheckInfo);
        when(mockCheckInfoDAO.selectSimpleFeeCheckInfo("feeCode",
                DateUtils.getUpMonthStart(),
                DateUtils.getUpMonthEnd(), FeeCheckInfoStatus.WAIT_CHECK.getCode())).thenReturn(feeCheckInfoList);

        // Configure StatementAccountService.calculateStatementAmount(...).
        final FeeCheckInfo feeCheckInfo1 = new FeeCheckInfo();
        feeCheckInfo1.setId(0L);
        feeCheckInfo1.setBizId("bizId");
        feeCheckInfo1.setFeeCode("feeCode");
        feeCheckInfo1.setCheckCode("checkCode");
        feeCheckInfo1.setBatchNo("batchNo");
        final List<FeeCheckInfo> feeCheckInfoSimpleList = Arrays.asList(feeCheckInfo1);
        when(mockStatementAccountService.calculateStatementAmount(feeCheckInfoSimpleList))
                .thenReturn(new BigDecimal("0.00"));

        when(mockStatementAccountService.getStatementAccountCode()).thenReturn("statementAccountCode");

        // Configure StatementAccountService.generateStatementAccount(...).
        final FeeCheckInfo feeCheckInfo2 = new FeeCheckInfo();
        feeCheckInfo2.setId(0L);
        feeCheckInfo2.setBizId("bizId");
        feeCheckInfo2.setFeeCode("feeCode");
        feeCheckInfo2.setCheckCode("checkCode");
        feeCheckInfo2.setBatchNo("batchNo");
        final List<FeeCheckInfo> feeCheckInfoSimpleList1 = Arrays.asList(feeCheckInfo2);
        when(mockStatementAccountService.generateStatementAccount(any(FeeStatementAccountInfo.class),
                eq(feeCheckInfoSimpleList1))).thenReturn(0);

        // Run the test
        calculateStatementAccountServiceUnderTest.dealData(context);

        // Verify the results
    }

    @Test
    void testDealData_FeeTypeInfoDAOReturnsNoItems() {
        // Setup
        final StatementAccountJobContext context = new StatementAccountJobContext();
        context.setJobType(JobType.BASE_INDICATORS_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.QUEUE_TARGET_IMPORT_JOB);
        context.setShardingTotal(0);
        context.setShardingItem(0);
        context.setIsExecuteByManual(false);
        context.setFrequency(FrequencyEnum.MANUAL);

//        when(mockFeeTypeInfoDAO.selectFeeCodeByFrequency(FrequencyEnum.MANUAL.getCode(), context.getShardingTotal(), context.getShardingItem()))
//                .thenReturn(Collections.emptyList());

        // Run the test
        calculateStatementAccountServiceUnderTest.dealData(context);

        // Verify the results
    }

    @Test
    void testDealData_CheckInfoDAOReturnsNoItems() {
        // Setup
        final StatementAccountJobContext context = new StatementAccountJobContext();
        context.setJobType(JobType.BASE_INDICATORS_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.QUEUE_TARGET_IMPORT_JOB);
        context.setShardingTotal(0);
        context.setShardingItem(0);
        context.setFrequency(FrequencyEnum.BY_DAY);

//        when(mockFeeTypeInfoDAO.selectFeeCodeByFrequency(context.getFrequency().getCode(), context.getShardingTotal(), context.getShardingItem()))
//                .thenReturn(Arrays.asList("value"));
        when(mockCheckInfoDAO.selectSimpleFeeCheckInfo("feeCode",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0)).thenReturn(Collections.emptyList());

        // Run the test
        calculateStatementAccountServiceUnderTest.dealData(context);

        // Verify the results
    }

    @Test
    void testPostExecute() {
        // Setup
        final StatementAccountJobContext context = new StatementAccountJobContext();
        context.setJobType(JobType.BASE_INDICATORS_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.QUEUE_TARGET_IMPORT_JOB);
        context.setBatchNo("batchNo");
        context.setShardingTotal(0);
        context.setShardingItem(0);
        context.setIsExecuteByManual(false);
        context.setFrequency(FrequencyEnum.MANUAL);

        // Run the test
        calculateStatementAccountServiceUnderTest.postExecute(context);

        // Verify the results
    }
}

package cn.caijiajia.collectioncore.service.aidecision;

import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseBo;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseInfo;
import cn.caijiajia.collectioncore.domain.config.aidecision.DpOssTableConfigFactory;
import cn.caijiajia.collectioncore.domain.context.aidecision.DpOssContext;
import cn.caijiajia.collectioncore.domain.enums.aidecision.InitStatus;
import cn.caijiajia.collectioncore.manager.aidecision.BrainOssManager;
import cn.caijiajia.collectioncore.repository.aidecision.BizCaseRepository;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * DpOssHandler 单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@ExtendWith(MockitoExtension.class)
class DpOssHandlerTest {

    @InjectMocks
    private DpOssHandler dpOssHandler;

    @Mock
    private BrainOssManager brainOssManager;

    @Mock
    private BizCaseRepository bizCaseRepository;

    private DpOssContext context;

    @BeforeEach
    void setUp() {
        context = new DpOssContext();
        context.setDs("20260519");
        context.setBatchNo("20260519001");
        context.setFlagTable(DpOssTableConfigFactory.buildPushResultTable());
        context.setDataTable(DpOssTableConfigFactory.buildCaseInfoTable());
        context.setShardingTotal(1);
        context.setShardingItem(0);

        ReflectionTestUtils.setField(dpOssHandler, "dpOssAccount", "bigdata");
        ReflectionTestUtils.setField(dpOssHandler, "dpOssBucketName", "lattebank-bigdata-dp-ads-app-collect");
        ReflectionTestUtils.setField(dpOssHandler, "dpOssPathPrefix", "dp_ads_app_collect.db");
    }

    // ==================== isDpTaskFinish ====================

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenContextIsNull() {
        assertFalse(dpOssHandler.isDpTaskFinish(null));
    }

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenFlagTableIsNull() {
        context.setFlagTable(null);
        assertFalse(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenDsIsBlank() {
        context.setDs(null);
        assertFalse(dpOssHandler.isDpTaskFinish(context));

        context.setDs("");
        assertFalse(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenNoFiles() {
        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        assertFalse(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenNoMatchingRecord() {
        OSSObjectSummary summary = createSummary("file1");
        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList("OTHER_BATCH,0,100,20260519"));

        assertFalse(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldReturnTrue_whenMatchingRecord() {
        OSSObjectSummary summary = createSummary("file1");
        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList("20260519001,1,500,20260519"));

        assertTrue(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenBatchStatusNot1() {
        OSSObjectSummary summary = createSummary("file1");
        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList("20260519001,0,500,20260519"));

        assertFalse(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenCompleteCountIsZero() {
        OSSObjectSummary summary = createSummary("file1");
        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList("20260519001,1,0,20260519"));

        assertFalse(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldSkipLinesWithFewerColumns() {
        OSSObjectSummary summary = createSummary("file1");
        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList("bad_line", "20260519001,1,100,20260519"));

        assertTrue(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenCompleteCountIsInvalid() {
        OSSObjectSummary summary = createSummary("file1");
        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList("20260519001,1,NOT_A_NUMBER,20260519"));

        assertFalse(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenCompleteCountIsNull() {
        OSSObjectSummary summary = createSummary("file1");
        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList("20260519001,1,\\N,20260519"));

        assertFalse(dpOssHandler.isDpTaskFinish(context));
    }

    // ==================== readCaseListFromOss ====================

    @Test
    void readCaseListFromOss_shouldReturnEmptyList_whenContextIsNull() {
        assertTrue(dpOssHandler.readCaseListFromOss(null).isEmpty());
    }

    @Test
    void readCaseListFromOss_shouldReturnEmptyList_whenDataTableIsNull() {
        context.setDataTable(null);
        assertTrue(dpOssHandler.readCaseListFromOss(context).isEmpty());
    }

    @Test
    void readCaseListFromOss_shouldReturnEmptyList_whenDsIsBlank() {
        context.setDs(null);
        assertTrue(dpOssHandler.readCaseListFromOss(context).isEmpty());
    }

    @Test
    void readCaseListFromOss_shouldReturnEmptyList_whenNoFiles() {
        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        assertTrue(dpOssHandler.readCaseListFromOss(context).isEmpty());
    }

    @Test
    void readCaseListFromOss_shouldParseCaseInfoLines() {
        OSSObjectSummary summary = createSummary("file1.csv");
        String line = buildCaseInfoCsvLine();

        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(line));

        List<BizCaseInfo> result = dpOssHandler.readCaseListFromOss(context);

        assertEquals(1, result.size());
        assertEquals("P20251228001382", result.get(0).getCustomerNo());
        assertEquals("20260519001", result.get(0).getBatchNo());
    }

    @Test
    void readCaseListFromOss_shouldSkipLinesWithFewerColumns() {
        OSSObjectSummary summary = createSummary("file1.csv");
        String validLine = buildCaseInfoCsvLine();

        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList("bad_line", validLine));

        List<BizCaseInfo> result = dpOssHandler.readCaseListFromOss(context);

        assertEquals(1, result.size());
    }

    @Test
    void readCaseListFromOss_shouldSkipBlankCustomerNo() {
        OSSObjectSummary summary = createSummary("file1.csv");
        String line = buildCaseInfoCsvLineWithEmptyCustomerNo();

        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(summary));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(line));

        List<BizCaseInfo> result = dpOssHandler.readCaseListFromOss(context);

        assertTrue(result.isEmpty());
    }

    @Test
    void readCaseListFromOss_shouldApplySharding() {
        context.setShardingTotal(2);
        context.setShardingItem(0);

        OSSObjectSummary s1 = createSummary("file1.csv");
        OSSObjectSummary s2 = createSummary("file2.csv");
        String line = buildCaseInfoCsvLine();

        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(s1, s2));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), eq("file1.csv")))
                .thenReturn(Arrays.asList(line));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), eq("file2.csv")))
                .thenReturn(Arrays.asList(line));

        List<BizCaseInfo> result = dpOssHandler.readCaseListFromOss(context);

        assertEquals(1, result.size());
    }

    // ==================== writeCasesToDb ====================

    @Test
    void writeCasesToDb_shouldReturnZero_whenListIsNull() {
        assertEquals(0, dpOssHandler.writeCasesToDb(null, context));
    }

    @Test
    void writeCasesToDb_shouldReturnZero_whenListIsEmpty() {
        assertEquals(0, dpOssHandler.writeCasesToDb(Collections.emptyList(), context));
    }

    @Test
    @SuppressWarnings("unchecked")
    void writeCasesToDb_shouldConvertAndWriteToDb() {
        BizCaseInfo caseInfo = buildBizCaseInfo();

        when(bizCaseRepository.batchInsertOrUpdate(anyList())).thenReturn(1);

        int result = dpOssHandler.writeCasesToDb(Arrays.asList(caseInfo), context);

        assertEquals(1, result);
        assertEquals(1, context.getCurrentShardingDataNum());
        assertEquals(1, context.getSuccessDataNum());
        assertEquals(0, context.getFailedDataNum());

        ArgumentCaptor<List<BizCaseBo>> captor = ArgumentCaptor.forClass(List.class);
        verify(bizCaseRepository).batchInsertOrUpdate(captor.capture());

        List<BizCaseBo> boList = captor.getValue();
        assertEquals(1, boList.size());
        assertEquals("P20251228001382", boList.get(0).getCaseId());
        assertEquals(InitStatus.PENDING_INIT.getCode(), boList.get(0).getInitStatus());
        assertEquals("DH", boList.get(0).getBizType());
        assertEquals("SYS", boList.get(0).getCreatedBy());
        assertEquals("SYS", boList.get(0).getUpdatedBy());
        assertNotNull(boList.get(0).getBizContextJson());
    }

    @Test
    void writeCasesToDb_shouldSkipNullCaseInfo() {
        List<BizCaseInfo> list = new ArrayList<>();
        list.add(null);

        int result = dpOssHandler.writeCasesToDb(list, context);

        assertEquals(0, result);
    }

    @Test
    void writeCasesToDb_shouldSkipCaseInfoWithBlankCustomerNo() {
        BizCaseInfo caseInfo = new BizCaseInfo();
        caseInfo.setCustomerNo("");

        int result = dpOssHandler.writeCasesToDb(Arrays.asList(caseInfo), context);

        assertEquals(0, result);
    }

    @Test
    void writeCasesToDb_shouldUpdateContextStatistics_onPartialFailure() {
        BizCaseInfo caseInfo1 = buildBizCaseInfo();
        BizCaseInfo caseInfo2 = buildBizCaseInfo();
        caseInfo2.setCustomerNo("P20251228001383");

        when(bizCaseRepository.batchInsertOrUpdate(anyList())).thenReturn(1);

        int result = dpOssHandler.writeCasesToDb(Arrays.asList(caseInfo1, caseInfo2), context);

        assertEquals(1, result);
        assertEquals(2, context.getCurrentShardingDataNum());
        assertEquals(1, context.getSuccessDataNum());
        assertEquals(1, context.getFailedDataNum());
    }

    @Test
    void writeCasesToDb_shouldWork_whenContextIsNull() {
        BizCaseInfo caseInfo = buildBizCaseInfo();
        when(bizCaseRepository.batchInsertOrUpdate(anyList())).thenReturn(1);

        int result = dpOssHandler.writeCasesToDb(Arrays.asList(caseInfo), null);

        assertEquals(1, result);
    }

    @Test
    void writeCasesToDb_shouldReturnZero_whenAllCaseInfosAreInvalid() {
        BizCaseInfo nullInfo = null;
        BizCaseInfo blankInfo = new BizCaseInfo();
        blankInfo.setCustomerNo("");

        int result = dpOssHandler.writeCasesToDb(Arrays.asList(nullInfo, blankInfo), context);

        assertEquals(0, result);
    }

    // ==================== readCaseListFromOss 多文件场景 ====================

    @Test
    void readCaseListFromOss_shouldReadMultipleFiles() {
        OSSObjectSummary s1 = createSummary("file1.csv");
        OSSObjectSummary s2 = createSummary("file2.csv");
        String line1 = buildCaseInfoCsvLine();
        String line2 = "20260519001,20260519,uid2,P20251228001383,李四,汉,专科,北京,"
                + "300000,100000,50000,80000,40000,20000,0.3,"
                + "60000,15,M3,20,20260201,20260515,5,1";

        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(s1, s2));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), eq("file1.csv")))
                .thenReturn(Arrays.asList(line1));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), eq("file2.csv")))
                .thenReturn(Arrays.asList(line2));

        List<BizCaseInfo> result = dpOssHandler.readCaseListFromOss(context);

        assertEquals(2, result.size());
    }

    @Test
    void readCaseListFromOss_shouldReturnEmptyList_whenOssReadsReturnEmpty() {
        OSSObjectSummary s1 = createSummary("file1.csv");

        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(s1));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        List<BizCaseInfo> result = dpOssHandler.readCaseListFromOss(context);

        assertTrue(result.isEmpty());
    }

    // ==================== isDpTaskFinish 多文件场景 ====================

    @Test
    void isDpTaskFinish_shouldSearchAcrossMultipleFiles() {
        OSSObjectSummary s1 = createSummary("file1");
        OSSObjectSummary s2 = createSummary("file2");

        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(s1, s2));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), eq("file1")))
                .thenReturn(Arrays.asList("OTHER_BATCH,0,100,20260519"));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), eq("file2")))
                .thenReturn(Arrays.asList("20260519001,1,200,20260519"));

        assertTrue(dpOssHandler.isDpTaskFinish(context));
    }

    @Test
    void isDpTaskFinish_shouldReturnFalse_whenOssReadsReturnEmpty() {
        OSSObjectSummary s1 = createSummary("file1");

        when(brainOssManager.tryListObjects(anyString(), anyString(), anyString()))
                .thenReturn(Arrays.asList(s1));
        when(brainOssManager.tryReadAllContent(anyString(), anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        assertFalse(dpOssHandler.isDpTaskFinish(context));
    }

    // ==================== 辅助方法 ====================

    private OSSObjectSummary createSummary(String key) {
        OSSObjectSummary summary = new OSSObjectSummary();
        summary.setKey(key);
        return summary;
    }

    /**
     * 构建 23 列案件数据 CSV 行
     */
    private String buildCaseInfoCsvLine() {
        return "20260519001,20260519,fee8db98,P20251228001382,张三,汉,本科,上海,"
                + "500000,200000,100000,150000,80000,50000,0.4,"
                + "120000,30,M7,45,20260101,20260510,10,3";
    }

    /**
     * 构建客户号为空的案件数据 CSV 行
     */
    private String buildCaseInfoCsvLineWithEmptyCustomerNo() {
        return "20260519001,20260519,fee8db98,\\N,张三,汉,本科,上海,"
                + "500000,200000,100000,150000,80000,50000,0.4,"
                + "120000,30,M7,45,20260101,20260510,10,3";
    }

    /**
     * 构建 BizCaseInfo 测试对象
     */
    private BizCaseInfo buildBizCaseInfo() {
        BizCaseInfo info = new BizCaseInfo();
        info.setBatchNo("20260519001");
        info.setRcdTim("20260519");
        info.setUid("fee8db98");
        info.setCustomerNo("P20251228001382");
        info.setCustomerName("张三");
        info.setCustomerNation("汉");
        info.setEducationDegree("本科");
        info.setCustomerCity("上海");
        info.setTotalLimit("500000");
        info.setTotalUnpaidAmount("200000");
        info.setTotalOverdueAmount("100000");
        info.setTotalUnpaidPrincipal("150000");
        info.setTotalOverduePrincipal("80000");
        info.setCurrentScheduleTotalAmount("50000");
        info.setLimitRate("0.4");
        info.setHistoryMaxOverdueAmount("120000");
        info.setHistoryMaxOverdueDays("30");
        info.setOverdueStatus("M7");
        info.setOverdueDays("45");
        info.setDueDate("20260101");
        info.setLastRepaymentTime("20260510");
        info.setCollectionAllCount("10");
        info.setCollectionM2Count("3");
        return info;
    }
}

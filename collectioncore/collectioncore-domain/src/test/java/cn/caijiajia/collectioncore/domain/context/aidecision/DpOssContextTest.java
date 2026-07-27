package cn.caijiajia.collectioncore.domain.context.aidecision;

import cn.caijiajia.collectioncore.domain.config.aidecision.DpOssConfig;
import cn.caijiajia.collectioncore.domain.config.aidecision.DpOssTableConfigFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DpOssContext 单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
class DpOssContextTest {

    private DpOssContext context;

    @BeforeEach
    void setUp() {
        context = new DpOssContext();
    }

    // ==================== 基础字段 ====================

    @Test
    void shouldSetAndGetDs() {
        context.setDs("20260519");
        assertEquals("20260519", context.getDs());
    }

    @Test
    void shouldSetAndGetBatchNo() {
        context.setBatchNo("20260519001");
        assertEquals("20260519001", context.getBatchNo());
    }

    @Test
    void shouldSetAndGetShardingTotal() {
        context.setShardingTotal(4);
        assertEquals(Integer.valueOf(4), context.getShardingTotal());
    }

    @Test
    void shouldSetAndGetShardingItem() {
        context.setShardingItem(0);
        assertEquals(Integer.valueOf(0), context.getShardingItem());
    }

    // ==================== 表配置 ====================

    @Test
    void shouldSetFlagTable() {
        DpOssConfig.DpTableConfig flagTable = DpOssTableConfigFactory.buildPushResultTable();
        context.setFlagTable(flagTable);

        assertNotNull(context.getFlagTable());
        assertEquals(DpOssTableConfigFactory.PUSH_RESULT_TABLE_NAME, context.getFlagTable().getTableName());
        assertEquals((long) DpOssTableConfigFactory.PUSH_RESULT_COLUMN_NUM, (long) context.getFlagTable().getColumnNum());
    }

    @Test
    void shouldSetDataTable() {
        DpOssConfig.DpTableConfig dataTable = DpOssTableConfigFactory.buildCaseInfoTable();
        context.setDataTable(dataTable);

        assertNotNull(context.getDataTable());
        assertEquals(DpOssTableConfigFactory.CASE_INFO_TABLE_NAME, context.getDataTable().getTableName());
        assertEquals((long) DpOssTableConfigFactory.CASE_INFO_COLUMN_NUM, (long) context.getDataTable().getColumnNum());
    }

    // ==================== 统计字段 ====================

    @Test
    void currentShardingDataNum_defaultShouldBeZero() {
        assertEquals(Integer.valueOf(0), context.getCurrentShardingDataNum());
    }

    @Test
    void successDataNum_defaultShouldBeZero() {
        assertEquals(Integer.valueOf(0), context.getSuccessDataNum());
    }

    @Test
    void failedDataNum_defaultShouldBeZero() {
        assertEquals(Integer.valueOf(0), context.getFailedDataNum());
    }

    @Test
    void shouldSetAndGetStatistics() {
        context.setCurrentShardingDataNum(100);
        context.setSuccessDataNum(98);
        context.setFailedDataNum(2);

        assertEquals(Integer.valueOf(100), context.getCurrentShardingDataNum());
        assertEquals(Integer.valueOf(98), context.getSuccessDataNum());
        assertEquals(Integer.valueOf(2), context.getFailedDataNum());
    }

    // ==================== 完整上下文构建 ====================

    @Test
    void shouldBuildFullContext() {
        context.setDs("20260519");
        context.setBatchNo("20260519001");
        context.setFlagTable(DpOssTableConfigFactory.buildPushResultTable());
        context.setDataTable(DpOssTableConfigFactory.buildCaseInfoTable());
        context.setShardingTotal(4);
        context.setShardingItem(0);
        context.setCurrentShardingDataNum(500);
        context.setSuccessDataNum(498);
        context.setFailedDataNum(2);

        assertEquals("20260519", context.getDs());
        assertEquals("20260519001", context.getBatchNo());
        assertNotNull(context.getFlagTable());
        assertNotNull(context.getDataTable());
        assertEquals(Integer.valueOf(4), context.getShardingTotal());
        assertEquals(Integer.valueOf(0), context.getShardingItem());
        assertEquals(Integer.valueOf(500), context.getCurrentShardingDataNum());
        assertEquals(Integer.valueOf(498), context.getSuccessDataNum());
        assertEquals(Integer.valueOf(2), context.getFailedDataNum());
    }
}

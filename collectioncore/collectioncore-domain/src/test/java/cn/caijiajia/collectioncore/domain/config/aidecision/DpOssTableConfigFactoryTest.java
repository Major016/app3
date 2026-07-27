package cn.caijiajia.collectioncore.domain.config.aidecision;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DpOssTableConfigFactory 单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
class DpOssTableConfigFactoryTest {

    // ==================== 常量 ====================

    @Test
    void caseInfoTableName_shouldMatchExpected() {
        assertEquals("ads_app_collect_ai_decision_case_info_df",
                DpOssTableConfigFactory.CASE_INFO_TABLE_NAME);
    }

    @Test
    void pushResultTableName_shouldMatchExpected() {
        assertEquals("ads_app_collect_ai_decision_push_result_df",
                DpOssTableConfigFactory.PUSH_RESULT_TABLE_NAME);
    }

    @Test
    void caseInfoColumnNum_shouldBe23() {
        assertEquals(23L, (long) DpOssTableConfigFactory.CASE_INFO_COLUMN_NUM);
    }

    @Test
    void pushResultColumnNum_shouldBe4() {
        assertEquals(4L, (long) DpOssTableConfigFactory.PUSH_RESULT_COLUMN_NUM);
    }

    // ==================== buildCaseInfoTable ====================

    @Test
    void buildCaseInfoTable_shouldReturnCorrectTableName() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildCaseInfoTable();

        assertEquals(DpOssTableConfigFactory.CASE_INFO_TABLE_NAME, tableConfig.getTableName());
    }

    @Test
    void buildCaseInfoTable_shouldReturnCorrectColumnNum() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildCaseInfoTable();

        assertEquals((long) DpOssTableConfigFactory.CASE_INFO_COLUMN_NUM, (long) tableConfig.getColumnNum());
    }

    @Test
    void buildCaseInfoTable_shouldHave23ColumnConfigs() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildCaseInfoTable();

        assertNotNull(tableConfig.getColumnConfigs());
        assertEquals(23L, (long) tableConfig.getColumnConfigs().size());
    }

    @Test
    void buildCaseInfoTable_columnIndexesShouldBeSequential() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildCaseInfoTable();
        List<DpOssConfig.DpTableColumnConfig> columns = tableConfig.getColumnConfigs();

        for (int i = 0; i < columns.size(); i++) {
            assertEquals((long) i, (long) columns.get(i).getIndex(),
                    "Column index mismatch at position " + i);
        }
    }

    @Test
    void buildCaseInfoTable_firstColumnShouldBeBatchNo() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildCaseInfoTable();
        DpOssConfig.DpTableColumnConfig firstCol = tableConfig.getColumnConfigs().get(0);

        assertEquals(0L, (long) firstCol.getIndex());
        assertEquals("batch_no", firstCol.getColumnName());
        assertEquals("batchNo", firstCol.getFieldName());
    }

    @Test
    void buildCaseInfoTable_thirdColumnShouldBeCustomerNo() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildCaseInfoTable();
        DpOssConfig.DpTableColumnConfig col = tableConfig.getColumnConfigs().get(3);

        assertEquals(3L, (long) col.getIndex());
        assertEquals("customer_no", col.getColumnName());
        assertEquals("customerNo", col.getFieldName());
    }

    @Test
    void buildCaseInfoTable_lastColumnShouldBeCollectionM2Count() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildCaseInfoTable();
        DpOssConfig.DpTableColumnConfig lastCol = tableConfig.getColumnConfigs().get(22);

        assertEquals(22L, (long) lastCol.getIndex());
        assertEquals("collection_m2_count", lastCol.getColumnName());
        assertEquals("collectionM2Count", lastCol.getFieldName());
    }

    @Test
    void buildCaseInfoTable_allFieldNamesShouldBeNonBlank() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildCaseInfoTable();

        for (DpOssConfig.DpTableColumnConfig col : tableConfig.getColumnConfigs()) {
            assertFalse(col.getFieldName().isEmpty(),
                    "fieldName is empty for column " + col.getColumnName());
            assertFalse(col.getColumnName().isEmpty(),
                    "columnName is empty at index " + col.getIndex());
        }
    }

    // ==================== buildPushResultTable ====================

    @Test
    void buildPushResultTable_shouldReturnCorrectTableName() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildPushResultTable();

        assertEquals(DpOssTableConfigFactory.PUSH_RESULT_TABLE_NAME, tableConfig.getTableName());
    }

    @Test
    void buildPushResultTable_shouldReturnCorrectColumnNum() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildPushResultTable();

        assertEquals((long) DpOssTableConfigFactory.PUSH_RESULT_COLUMN_NUM, (long) tableConfig.getColumnNum());
    }

    @Test
    void buildPushResultTable_shouldHave4ColumnConfigs() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildPushResultTable();

        assertNotNull(tableConfig.getColumnConfigs());
        assertEquals(4L, (long) tableConfig.getColumnConfigs().size());
    }

    @Test
    void buildPushResultTable_columnNamesShouldMatch() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildPushResultTable();
        List<DpOssConfig.DpTableColumnConfig> columns = tableConfig.getColumnConfigs();

        assertEquals("batch_no", columns.get(0).getColumnName());
        assertEquals("batch_status", columns.get(1).getColumnName());
        assertEquals("complete_count", columns.get(2).getColumnName());
        assertEquals("rcd_tim", columns.get(3).getColumnName());
    }

    @Test
    void buildPushResultTable_fieldNamesShouldMatch() {
        DpOssConfig.DpTableConfig tableConfig = DpOssTableConfigFactory.buildPushResultTable();
        List<DpOssConfig.DpTableColumnConfig> columns = tableConfig.getColumnConfigs();

        assertEquals("batchNo", columns.get(0).getFieldName());
        assertEquals("batchStatus", columns.get(1).getFieldName());
        assertEquals("completeCount", columns.get(2).getFieldName());
        assertEquals("rcdTim", columns.get(3).getFieldName());
    }
}

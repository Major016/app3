package cn.caijiajia.collectioncore.domain.config.aidecision;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DpOssConfig 单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
class DpOssConfigTest {

    // ==================== defaultConfig ====================

    @Test
    void defaultConfig_shouldReturnNonNullConfig() {
        DpOssConfig config = DpOssConfig.defaultConfig();

        assertNotNull(config);
        assertNotNull(config.getEmptyValue());
        assertEquals("ds", config.getPartitionKey());
    }

    @Test
    void defaultConfig_shouldHaveDefaultEmptyValue() {
        DpOssConfig config = DpOssConfig.defaultConfig();

        assertEquals(Collections.singletonList("\\N"), config.getEmptyValue());
    }

    // ==================== DpTableConfig ====================

    @Test
    void dpTableConfig_shouldSetAndGetFields() {
        DpOssConfig.DpTableConfig tableConfig = new DpOssConfig.DpTableConfig();
        tableConfig.setTableName("test_table");
        tableConfig.setColumnNum(4);
        tableConfig.setColumnConfigs(Collections.emptyList());

        assertEquals("test_table", tableConfig.getTableName());
        assertEquals(4L, (long) tableConfig.getColumnNum());
        assertNotNull(tableConfig.getColumnConfigs());
    }

    // ==================== DpTableColumnConfig ====================

    @Test
    void dpTableColumnConfig_shouldSetAndGetFields() {
        DpOssConfig.DpTableColumnConfig columnConfig = new DpOssConfig.DpTableColumnConfig();
        columnConfig.setIndex(0);
        columnConfig.setColumnName("batch_no");
        columnConfig.setFieldName("batchNo");
        columnConfig.setComment("批次号");
        columnConfig.setDefaultValue("0");
        columnConfig.setUpdateFlag(true);

        assertEquals(0L, (long) columnConfig.getIndex());
        assertEquals("batch_no", columnConfig.getColumnName());
        assertEquals("batchNo", columnConfig.getFieldName());
        assertEquals("批次号", columnConfig.getComment());
        assertEquals("0", columnConfig.getDefaultValue());
        assertTrue(columnConfig.getUpdateFlag());
    }

    @Test
    void dpTableColumnConfig_defaultUpdateFlagShouldBeFalse() {
        DpOssConfig.DpTableColumnConfig columnConfig = new DpOssConfig.DpTableColumnConfig();

        assertFalse(columnConfig.getUpdateFlag());
    }

    // ==================== setter/getter ====================

    @Test
    void config_shouldSetAndGetAllFields() {
        DpOssConfig config = new DpOssConfig();
        config.setAccount("bigdata");
        config.setBucketName("test-bucket");
        config.setPathPrefix("dp_ads_app_collect.db");
        config.setPartitionKey("ds");
        config.setEmptyValue(Arrays.asList("\\N", "NULL"));

        assertEquals("bigdata", config.getAccount());
        assertEquals("test-bucket", config.getBucketName());
        assertEquals("dp_ads_app_collect.db", config.getPathPrefix());
        assertEquals("ds", config.getPartitionKey());
        assertEquals(Arrays.asList("\\N", "NULL"), config.getEmptyValue());
    }

    @Test
    void config_shouldSetTableConfigs() {
        DpOssConfig config = new DpOssConfig();
        DpOssConfig.DpTableConfig caseTable = new DpOssConfig.DpTableConfig();
        caseTable.setTableName("case_table");
        DpOssConfig.DpTableConfig flagTable = new DpOssConfig.DpTableConfig();
        flagTable.setTableName("flag_table");

        config.setCaseInfoTable(caseTable);
        config.setPushResultTable(flagTable);

        assertEquals("case_table", config.getCaseInfoTable().getTableName());
        assertEquals("flag_table", config.getPushResultTable().getTableName());
    }
}

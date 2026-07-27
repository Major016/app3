package cn.fintecher.fplms.service.utils;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class BatchUtilTest {

    @Test
    public void testProcessBatch() {
        BatchUtil batchUtil = new BatchUtil();
        assertNotNull(batchUtil.getBatchNo());
    }

    @Test
    public void testGetBatchNoReturnsCorrectFormat() {
        // Arrange
        BatchUtil batchUtil = new BatchUtil();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");

        // Act
        String batchNo = batchUtil.getBatchNo();

        // Assert
        assertNotNull(batchNo);
        assertTrue(batchNo.startsWith(sdf.format(new Date())));
        assertTrue(batchNo.endsWith("001"));
    }
}

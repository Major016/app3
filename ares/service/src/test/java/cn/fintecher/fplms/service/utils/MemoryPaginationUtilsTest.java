package cn.fintecher.fplms.service.utils;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class MemoryPaginationUtilsTest {
    private List<String> records;

    @Before
    public void setUp() {
        records = Arrays.asList("Record1", "Record2", "Record3", "Record4", "Record5");
    }

    @Test
    public void testNextPageRecordsWhenRecordsIsNullThenReturnEmptyList() {
        // Arrange
        List<String> nullRecords = null;

        // Act
        List<String> result = MemoryPaginationUtils.nextPageRecords(nullRecords, 1, 1);

        // Assert
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testNextPageRecordsWhenRecordsIsEmptyThenReturnEmptyList() {
        // Arrange
        List<String> emptyRecords = Collections.emptyList();

        // Act
        List<String> result = MemoryPaginationUtils.nextPageRecords(emptyRecords, 1, 1);

        // Assert
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testNextPageRecordsWhenPageNumIsNegativeThenReturnEmptyList() {
        // Arrange
        int negativePageNum = -1;

        // Act
        List<String> result = MemoryPaginationUtils.nextPageRecords(records, negativePageNum, 1);

        // Assert
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testNextPageRecordsWhenPageSizeIsNegativeThenReturnEmptyList() {
        // Arrange
        int negativePageSize = -1;

        // Act
        List<String> result = MemoryPaginationUtils.nextPageRecords(records, 1, negativePageSize);

        // Assert
        assertEquals(Collections.emptyList(), result);
    }

    @Test
    public void testNextPageRecordsWhenInputsAreValidThenReturnPageRecords() {
        // Arrange
        int pageNum = 2;
        int pageSize = 2;

        // Act
        List<String> result = MemoryPaginationUtils.nextPageRecords(records, pageNum, pageSize);

        // Assert
        assertEquals(Arrays.asList("Record3", "Record4"), result);
    }
}
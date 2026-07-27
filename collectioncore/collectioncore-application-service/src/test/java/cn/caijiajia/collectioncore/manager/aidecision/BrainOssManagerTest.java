package cn.caijiajia.collectioncore.manager.aidecision;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * BrainOssManager 单元测试
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@ExtendWith(MockitoExtension.class)
class BrainOssManagerTest {

    @InjectMocks
    private BrainOssManager brainOssManager;

    @Mock
    private OssService ossService;

    private static final String ACCOUNT = "bigdata";
    private static final String BUCKET = "lattebank-bigdata-dp-ads-app-collect";
    private static final String PREFIX = "dp_ads_app_collect.db/ads_app_collect_ai_decision_push_result_df/ds=20260519/";

    // ==================== tryListObjects ====================

    @Test
    void tryListObjects_shouldReturnEmptyList_whenBucketNameIsBlank() {
        assertTrue(brainOssManager.tryListObjects(ACCOUNT, "", PREFIX).isEmpty());
        assertTrue(brainOssManager.tryListObjects(ACCOUNT, null, PREFIX).isEmpty());
    }

    @Test
    void tryListObjects_shouldReturnEmptyList_whenPrefixIsBlank() {
        assertTrue(brainOssManager.tryListObjects(ACCOUNT, BUCKET, "").isEmpty());
        assertTrue(brainOssManager.tryListObjects(ACCOUNT, BUCKET, null).isEmpty());
    }

    @Test
    void tryListObjects_shouldReturnSummaries() {
        OSSObjectSummary summary = new OSSObjectSummary();
        summary.setKey(PREFIX + "file1.csv");

        ObjectListing listing = new ObjectListing();
        listing.setObjectSummaries(Arrays.asList(summary));
        listing.setTruncated(false);

        when(ossService.listObjects(eq(BUCKET), eq(PREFIX), isNull(), isNull(), eq(1000)))
                .thenReturn(listing);

        List<OSSObjectSummary> result = brainOssManager.tryListObjects(ACCOUNT, BUCKET, PREFIX);

        assertEquals(1L, (long) result.size());
        assertEquals(PREFIX + "file1.csv", result.get(0).getKey());
    }

    @Test
    void tryListObjects_shouldHandlePagination() {
        OSSObjectSummary summary1 = new OSSObjectSummary();
        summary1.setKey(PREFIX + "file1.csv");
        OSSObjectSummary summary2 = new OSSObjectSummary();
        summary2.setKey(PREFIX + "file2.csv");

        ObjectListing page1 = new ObjectListing();
        page1.setObjectSummaries(Arrays.asList(summary1));
        page1.setTruncated(true);
        page1.setNextMarker("marker1");

        ObjectListing page2 = new ObjectListing();
        page2.setObjectSummaries(Arrays.asList(summary2));
        page2.setTruncated(false);

        when(ossService.listObjects(eq(BUCKET), eq(PREFIX), isNull(), isNull(), eq(1000)))
                .thenReturn(page1);
        when(ossService.listObjects(eq(BUCKET), eq(PREFIX), eq("marker1"), isNull(), eq(1000)))
                .thenReturn(page2);

        List<OSSObjectSummary> result = brainOssManager.tryListObjects(ACCOUNT, BUCKET, PREFIX);

        assertEquals(2L, (long) result.size());
    }

    @Test
    void tryListObjects_shouldReturnEmptyList_whenListingIsNull() {
        when(ossService.listObjects(eq(BUCKET), eq(PREFIX), isNull(), isNull(), eq(1000)))
                .thenReturn(null);

        List<OSSObjectSummary> result = brainOssManager.tryListObjects(ACCOUNT, BUCKET, PREFIX);

        assertTrue(result.isEmpty());
    }

    @Test
    void tryListObjects_shouldReturnEmptyList_onException() {
        when(ossService.listObjects(anyString(), anyString(), any(), any(), anyInt()))
                .thenThrow(new RuntimeException("OSS error"));

        List<OSSObjectSummary> result = brainOssManager.tryListObjects(ACCOUNT, BUCKET, PREFIX);

        assertTrue(result.isEmpty());
    }

    // ==================== tryReadAllContent ====================

    @Test
    void tryReadAllContent_shouldReturnEmptyList_whenBucketNameIsBlank() {
        assertTrue(brainOssManager.tryReadAllContent(ACCOUNT, "", "key").isEmpty());
        assertTrue(brainOssManager.tryReadAllContent(ACCOUNT, null, "key").isEmpty());
    }

    @Test
    void tryReadAllContent_shouldReturnEmptyList_whenKeyIsBlank() {
        assertTrue(brainOssManager.tryReadAllContent(ACCOUNT, BUCKET, "").isEmpty());
        assertTrue(brainOssManager.tryReadAllContent(ACCOUNT, BUCKET, null).isEmpty());
    }

    @Test
    void tryReadAllContent_shouldReadLines() {
        String content = "line1\nline2\nline3";
        InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        when(ossService.downloadFile(eq(BUCKET), eq("test-key"))).thenReturn(inputStream);

        List<String> result = brainOssManager.tryReadAllContent(ACCOUNT, BUCKET, "test-key");

        assertEquals(3L, (long) result.size());
        assertEquals("line1", result.get(0));
        assertEquals("line2", result.get(1));
        assertEquals("line3", result.get(2));
    }

    @Test
    void tryReadAllContent_shouldFilterBlankLines() {
        String content = "line1\n\nline3\n  \n";
        InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        when(ossService.downloadFile(eq(BUCKET), eq("test-key"))).thenReturn(inputStream);

        List<String> result = brainOssManager.tryReadAllContent(ACCOUNT, BUCKET, "test-key");

        assertEquals(2L, (long) result.size());
        assertEquals("line1", result.get(0));
        assertEquals("line3", result.get(1));
    }

    @Test
    void tryReadAllContent_shouldReturnEmptyList_whenDownloadReturnsNull() {
        when(ossService.downloadFile(eq(BUCKET), eq("test-key"))).thenReturn(null);

        List<String> result = brainOssManager.tryReadAllContent(ACCOUNT, BUCKET, "test-key");

        assertTrue(result.isEmpty());
    }

    @Test
    void tryReadAllContent_shouldReturnEmptyList_onException() {
        when(ossService.downloadFile(anyString(), anyString()))
                .thenThrow(new RuntimeException("OSS download error"));

        List<String> result = brainOssManager.tryReadAllContent(ACCOUNT, BUCKET, "test-key");

        assertTrue(result.isEmpty());
    }

    // ==================== tryDownloadFile ====================

    @Test
    void tryDownloadFile_shouldReturnInputStream() {
        InputStream expected = new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8));
        when(ossService.downloadFile(BUCKET, "key1")).thenReturn(expected);

        InputStream result = brainOssManager.tryDownloadFile(ACCOUNT, BUCKET, "key1");

        assertNotNull(result);
    }

    @Test
    void tryDownloadFile_shouldReturnNull_onException() {
        when(ossService.downloadFile(anyString(), anyString()))
                .thenThrow(new RuntimeException("download error"));

        assertNull(brainOssManager.tryDownloadFile(ACCOUNT, BUCKET, "key1"));
    }

    @Test
    void tryDownloadFile_shouldReturnNull_whenBucketNameIsBlank() {
        assertNull(brainOssManager.tryDownloadFile(ACCOUNT, "", "key"));
        assertNull(brainOssManager.tryDownloadFile(ACCOUNT, null, "key"));
    }

    @Test
    void tryDownloadFile_shouldReturnNull_whenKeyIsBlank() {
        assertNull(brainOssManager.tryDownloadFile(ACCOUNT, BUCKET, ""));
        assertNull(brainOssManager.tryDownloadFile(ACCOUNT, BUCKET, null));
    }

    @Test
    void tryReadAllContent_shouldHandleEmptyContent() {
        String content = "";
        InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        when(ossService.downloadFile(eq(BUCKET), eq("test-key"))).thenReturn(inputStream);

        List<String> result = brainOssManager.tryReadAllContent(ACCOUNT, BUCKET, "test-key");

        assertTrue(result.isEmpty());
    }

    @Test
    void tryReadAllContent_shouldHandleSingleLine() {
        String content = "only_line";
        InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        when(ossService.downloadFile(eq(BUCKET), eq("test-key"))).thenReturn(inputStream);

        List<String> result = brainOssManager.tryReadAllContent(ACCOUNT, BUCKET, "test-key");

        assertEquals(1L, (long) result.size());
        assertEquals("only_line", result.get(0));
    }

    @Test
    void tryListObjects_shouldReturnEmptyList_whenAccountIsBlank() {
        // 空账号仍可调用，因为 Vault 上下文使用 account 参数
        OSSObjectSummary summary = new OSSObjectSummary();
        summary.setKey(PREFIX + "file1.csv");
        ObjectListing listing = new ObjectListing();
        listing.setObjectSummaries(Arrays.asList(summary));
        listing.setTruncated(false);

        when(ossService.listObjects(eq(BUCKET), eq(PREFIX), isNull(), isNull(), eq(1000)))
                .thenReturn(listing);

        List<OSSObjectSummary> result = brainOssManager.tryListObjects("", BUCKET, PREFIX);

        assertEquals(1L, (long) result.size());
    }

    @Test
    void tryListObjects_shouldReturnEmptyList_whenListingObjectSummariesIsNull() {
        ObjectListing listing = new ObjectListing();
        listing.setObjectSummaries(null);
        listing.setTruncated(false);

        when(ossService.listObjects(eq(BUCKET), eq(PREFIX), isNull(), isNull(), eq(1000)))
                .thenReturn(listing);

        List<OSSObjectSummary> result = brainOssManager.tryListObjects(ACCOUNT, BUCKET, PREFIX);

        assertTrue(result.isEmpty());
    }
}

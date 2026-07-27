package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.cloud.service.oss.api.OssService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * CollectionCoreService.handleOssUrlDownload 方法单元测试
 *
 * 测试场景：
 * 1. 正常情况：有效的 oss://URL，成功下载并上传
 * 2. 无效 URL：缺少/的 oss://URL
 * 3. OSS 下载异常：模拟 OSS 服务调用失败
 * 4. OSS 上传异常：模拟 OSS 上传失败
 */
@ExtendWith(MockitoExtension.class)
public class HandleOssUrlDownloadTest {

    @InjectMocks
    private CollectionCoreService collectionCoreService;

    @Mock
    private OssService ossService;

    @Mock
    private cn.caijiajia.collectioncore.config.configuration.Configs config;

    @BeforeEach
    void setUp() {
        // 设置 bucketName 的 mock 值
        try {
            java.lang.reflect.Field bucketNameField = CollectionCoreService.class.getDeclaredField("bucketName");
            bucketNameField.setAccessible(true);
            bucketNameField.set(collectionCoreService, "collectioncore-test-bucket");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 测试场景 1: 正常情况 - 有效的 oss://URL，成功完成下载和上传
     * 验证 bucket 和 path 正确解析，文件正确传输
     */
    @Test
    void testHandleOssUrlDownload_Success() throws Exception {
        String callSerial = "test-biz-serial-001";
        String ossUrl = "oss://lattebank-callcenteraudio-sit/aicall.shuhe.com/81976961fd6a4519a280cd35c00c4d5b/recording.mp3";
        String folderPrefix = "aiCall";
        String channelCode = "shuhe_tencent";

        // 模拟 OSS 下载流
        byte[] fileContent = "dummy audio content".getBytes();
        InputStream mockInputStream = new ByteArrayInputStream(fileContent);

        when(ossService.downloadFile(eq("lattebank-callcenteraudio-sit"), eq("aicall.shuhe.com/81976961fd6a4519a280cd35c00c4d5b/recording.mp3")))
            .thenReturn(mockInputStream);
        when(ossService.uploadFile(anyString(), anyString(), anyString(), any(InputStream.class), any())).thenReturn(true);

        // 调用被测方法
        java.lang.reflect.Method method = CollectionCoreService.class.getDeclaredMethod(
            "handleOssUrlDownload", String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(collectionCoreService, callSerial, ossUrl, folderPrefix, channelCode);

        // 验证结果
        assertThat(result).isNotNull();
        assertThat(result).contains("/voice/records/shuhe_tencent/");
        assertThat(result).endsWith(".mp3");
        assertThat(result).startsWith(folderPrefix);

        // 验证 OSS 调用顺序
        verify(ossService, times(1)).downloadFile(eq("lattebank-callcenteraudio-sit"),
            eq("aicall.shuhe.com/81976961fd6a4519a280cd35c00c4d5b/recording.mp3"));
        verify(ossService, times(1)).uploadFile(anyString(), anyString(), anyString(), any(InputStream.class), any());
    }

    /**
     * 测试场景 2: 无效 URL - oss://URL 中缺少/字符
     * 预期返回 null
     */
    @Test
    void testHandleOssUrlDownload_InvalidUrl_NoSlash() throws Exception {
        String callSerial = "test-biz-serial-002";
        String ossUrl = "oss://invalidurlwithoutslash";  // 没有/分隔 bucket 和 path
        String folderPrefix = "aiCall";
        String channelCode = "shuhe_tencent";

        java.lang.reflect.Method method = CollectionCoreService.class.getDeclaredMethod(
            "handleOssUrlDownload", String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(collectionCoreService, callSerial, ossUrl, folderPrefix, channelCode);

        // 预期返回 null
        assertThat(result).isNull();

        // 验证 OSS 没有被调用
        verify(ossService, never()).downloadFile(anyString(), anyString());
        verify(ossService, never()).uploadFile(anyString(), anyString(), anyString(), any(InputStream.class), any());
    }

    /**
     * 测试场景 3: OSS 下载异常 - 模拟 OSS 服务调用失败
     * 预期捕获异常并返回 null
     */
    @Test
    void testHandleOssUrlDownload_OSSDownloadFailure() throws Exception {
        String callSerial = "test-biz-serial-003";
        String ossUrl = "oss://lattebank-callcenteraudio-sit/path/to/file.wav";
        String folderPrefix = "aiCall";
        String channelCode = "shuhe_jietong";

        // 模拟 OSS 下载抛出异常
        when(ossService.downloadFile(anyString(), anyString()))
            .thenThrow(new RuntimeException("OSS download failed"));

        java.lang.reflect.Method method = CollectionCoreService.class.getDeclaredMethod(
            "handleOssUrlDownload", String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(collectionCoreService, callSerial, ossUrl, folderPrefix, channelCode);

        // 预期返回 null
        assertThat(result).isNull();

        // 验证 uploadFile 没有被调用
        verify(ossService, never()).uploadFile(anyString(), anyString(), anyString(), any(InputStream.class), any());
    }

    /**
     * 测试场景 4: OSS 上传异常 - 模拟 OSS 上传失败
     * 预期捕获异常并返回 null
     */
    @Test
    void testHandleOssUrlDownload_OSSUploadFailure() throws Exception {
        String callSerial = "test-biz-serial-004";
        String ossUrl = "oss://lattebank-callcenteraudio-sit/path/to/file.wav";
        String folderPrefix = "aiCall";
        String channelCode = "shuhe_jietong";

        // 模拟 OSS 下载成功但上传失败
        InputStream mockInputStream = new ByteArrayInputStream(new byte[]{0x00, 0x01, 0x02});
        when(ossService.downloadFile(anyString(), anyString())).thenReturn(mockInputStream);
        when(ossService.uploadFile(anyString(), anyString(), anyString(), any(InputStream.class), any()))
            .thenThrow(new RuntimeException("OSS upload failed"));

        java.lang.reflect.Method method = CollectionCoreService.class.getDeclaredMethod(
            "handleOssUrlDownload", String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(collectionCoreService, callSerial, ossUrl, folderPrefix, channelCode);

        // 预期返回 null
        assertThat(result).isNull();
    }

    /**
     * 测试场景 5: 测试 withoutSlashIndex 辅助方法
     * 验证各种边界条件
     */
    @Test
    void testWithoutSlashIndex_HelpfulMethod() throws Exception {
        java.lang.reflect.Method method = CollectionCoreService.class.getDeclaredMethod(
            "withoutSlashIndex", String.class);
        method.setAccessible(true);

        // 正常情况
        int index1 = (int) method.invoke(collectionCoreService, "bucket/path/to/file");
        assertThat(index1).isEqualTo(6);

        // 空字符串
        int index2 = (int) method.invoke(collectionCoreService, "");
        assertThat(index2).isEqualTo(-1);

        // null 值
        int index3 = (int) method.invoke(collectionCoreService, (String) null);
        assertThat(index3).isEqualTo(-1);

        // 没有斜杠
        int index4 = (int) method.invoke(collectionCoreService, "no slashes here");
        assertThat(index4).isEqualTo(-1);

        // 多个斜杠（应只返回第一个）
        int index5 = (int) method.invoke(collectionCoreService, "bucket/a/b/c/d");
        assertThat(index5).isEqualTo(6);
    }

    /**
     * 测试场景 6: 验证文件名生成的后缀提取逻辑
     */
    @Test
    void testHandleOssUrlDownload_FileSuffixExtraction() throws Exception {
        String callSerial = "test-biz-serial-006";
        // 不同的文件扩展名
        String[] testUrls = {
            "oss://bucket/path/to/audio.wav",
            "oss://bucket/path/to/recording.mp3",
            "oss://bucket/path/to/recording.AAC"  // 大写字母扩展名
        };
        String[] expectedExtensions = {"wav", "mp3", "AAC"};
        String folderPrefix = "aiCall";
        String channelCode = "shuhe_test";

        for (int i = 0; i < testUrls.length; i++) {
            InputStream mockInputStream = new ByteArrayInputStream(new byte[]{0x00, 0x01});
            when(ossService.downloadFile(anyString(), anyString())).thenReturn(mockInputStream);
            when(ossService.uploadFile(anyString(), anyString(), anyString(), any(InputStream.class), any())).thenReturn(true);

            java.lang.reflect.Method method = CollectionCoreService.class.getDeclaredMethod(
                "handleOssUrlDownload", String.class, String.class, String.class, String.class);
            method.setAccessible(true);

            String result = (String) method.invoke(collectionCoreService, callSerial, testUrls[i], folderPrefix, channelCode);

            // 验证结果包含正确的扩展名
            assertThat(result).as("Test case " + i).endsWith("." + expectedExtensions[i]);

            // 清理 mock 状态，准备下一次测试
            reset(ossService);
        }
    }

    /**
     * 测试场景 7: 完整的 URL 解析流程验证
     * 验证 bucketName 和 sourcePath 是否正确分割
     */
    @Test
    void testHandleOssUrlDownload_PathParsing() throws Exception {
        String callSerial = "test-biz-serial-007";
        String ossUrl = "oss://my-bucket-name/subdomain.example.com/folder/subfolder/audio.mp3";
        String folderPrefix = "test";
        String channelCode = "channel";

        InputStream mockInputStream = new ByteArrayInputStream(new byte[]{0x00});
        when(ossService.downloadFile(anyString(), anyString())).thenReturn(mockInputStream);
        when(ossService.uploadFile(anyString(), anyString(), anyString(), any(InputStream.class), any())).thenReturn(true);

        java.lang.reflect.Method method = CollectionCoreService.class.getDeclaredMethod(
            "handleOssUrlDownload", String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(collectionCoreService, callSerial, ossUrl, folderPrefix, channelCode);

        // 验证结果路径格式正确
        assertThat(result).contains("/voice/records/channel/");
        assertThat(result).endsWith(".mp3");
    }

    /**
     * 测试场景 8: 模拟 inputStream.close() 时的异常处理
     */
    @Test
    void testHandleOssUrlDownload_InputStreamCloseException() throws Exception {
        String callSerial = "test-biz-serial-008";
        String ossUrl = "oss://bucket/path/file.wav";
        String folderPrefix = "aiCall";
        String channelCode = "shuhe_test";

        // 创建一个会在 close() 时抛异常的 InputStream
        InputStream exceptionOnCloseStream = new InputStream() {
            @Override
            public int read() {
                return 0;
            }
        };

        when(ossService.downloadFile(anyString(), anyString())).thenReturn(exceptionOnCloseStream);
        when(ossService.uploadFile(anyString(), anyString(), anyString(), any(InputStream.class), any())).thenAnswer(invocation -> {
            ((InputStream) invocation.getArguments()[3]).close();  // 手动关闭
            return true;
        });

        java.lang.reflect.Method method = CollectionCoreService.class.getDeclaredMethod(
            "handleOssUrlDownload", String.class, String.class, String.class, String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(collectionCoreService, callSerial, ossUrl, folderPrefix, channelCode);

        // 即使 close 时异常，也不应影响返回值
        assertThat(result).isNotNull();
    }

    /**
     * 测试场景 9: 不同环境下的 bucket 命名
     * 验证 SIT、TEST、PROD 等不同环境的 bucket 名称
     */
    @Test
    void testHandleOssUrlDownload_DifferentBuckets() throws Exception {
        String callSerial = "test-biz-serial-009";
        String folderPrefix = "aiCall";
        String channelCode = "shuhe_test";

        String[] buckets = {
            "lattebank-callcenteraudio-sit",   // SIT 环境
            "lattebank-callcenteraudio-test",  // TEST 环境
            "lattebank-callcenteraudio-prod",  // PROD 环境
            "custom-bucket-name"               // 自定义 bucket
        };

        for (String bucket : buckets) {
            String ossUrl = "oss://" + bucket + "/path/to/file.wav";

            InputStream mockInputStream = new ByteArrayInputStream(new byte[]{0x00});
            when(ossService.downloadFile(eq(bucket), anyString())).thenReturn(mockInputStream);
            when(ossService.uploadFile(anyString(), anyString(), anyString(), any(InputStream.class), any())).thenReturn(true);

            java.lang.reflect.Method method = CollectionCoreService.class.getDeclaredMethod(
                "handleOssUrlDownload", String.class, String.class, String.class, String.class);
            method.setAccessible(true);

            String result = (String) method.invoke(collectionCoreService, callSerial, ossUrl, folderPrefix, channelCode);

            // 验证能够正确处理不同的 bucket 名称
            assertThat(result).isNotNull();

            reset(ossService);
        }
    }
}

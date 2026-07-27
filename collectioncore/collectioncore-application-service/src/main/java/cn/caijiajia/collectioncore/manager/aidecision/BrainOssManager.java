package cn.caijiajia.collectioncore.manager.aidecision;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * OSS 管理器 — DataPhin 数据读取
 * <p>
 * 参考 themis OssManager 模式，封装 OssService + AliyunVaultContext 多账号切换。
 * 提供 listObjects / readAllContent 等方法，用于从 DataPhin OSS 外表读取案件数据。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Slf4j
@Component
public class BrainOssManager {

    @Autowired
    private OssService ossService;

    /**
     * 列出指定前缀下的所有 OSS 对象
     * <p>
     * 自动处理分页（marker），返回完整列表。
     * </p>
     *
     * @param account    Vault 多账号标识
     * @param bucketName 桶名
     * @param prefix     对象前缀
     * @return 对象摘要列表，失败返回空列表
     */
    public List<OSSObjectSummary> tryListObjects(String account, String bucketName, String prefix) {
        if (StringUtils.isBlank(bucketName) || StringUtils.isBlank(prefix)) {
            log.warn("tryListObjects: bucketName 或 prefix 为空");
            return Collections.emptyList();
        }

        try {
            AliyunVaultContext.setAccount(account);
            List<OSSObjectSummary> allSummaries = new ArrayList<>();
            String nextMarker = null;

            do {
                ObjectListing listing = ossService.listObjects(bucketName, prefix, nextMarker, null, 1000);
                if (listing != null) {
                    List<OSSObjectSummary> summaries = listing.getObjectSummaries();
                    if (summaries != null) {
                        allSummaries.addAll(summaries);
                    }
                    nextMarker = listing.getNextMarker();
                } else {
                    break;
                }
            } while (nextMarker != null);

            log.info("tryListObjects: account={}, bucket={}, prefix={}, count={}", account, bucketName, prefix, allSummaries.size());
            return allSummaries;
        } catch (Exception e) {
            log.error("tryListObjects 失败: account={}, bucket={}, prefix={}", account, bucketName, prefix, e);
            return Collections.emptyList();
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 读取 OSS 对象的全部文本内容（按行返回）
     * <p>
     * 适用于 DataPhin 导出的 TEXTFILE 格式文件，每行一条记录。
     * </p>
     *
     * @param account    Vault 多账号标识
     * @param bucketName 桶名
     * @param key        对象 key
     * @return 每行内容列表，失败返回空列表
     */
    public List<String> tryReadAllContent(String account, String bucketName, String key) {
        if (StringUtils.isBlank(bucketName) || StringUtils.isBlank(key)) {
            log.warn("tryReadAllContent: bucketName 或 key 为空");
            return Collections.emptyList();
        }

        try {
            AliyunVaultContext.setAccount(account);
            InputStream inputStream = ossService.downloadFile(bucketName, key);
            if (inputStream == null) {
                return Collections.emptyList();
            }

            List<String> lines = new ArrayList<>();
            try (InputStream is = inputStream;
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (StringUtils.isNotBlank(line)) {
                        lines.add(line);
                    }
                }
            }

            log.info("tryReadAllContent: account={}, bucket={}, key={}, lineCount={}", account, bucketName, key, lines.size());
            return lines;
        } catch (Exception e) {
            log.error("tryReadAllContent 失败: account={}, bucket={}, key={}", account, bucketName, key, e);
            return Collections.emptyList();
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 下载 OSS 对象，返回 InputStream
     *
     * @param account    Vault 多账号标识
     * @param bucketName 桶名
     * @param key        对象 key
     * @return InputStream，失败返回 null
     */
    public InputStream tryDownloadFile(String account, String bucketName, String key) {
        if (StringUtils.isBlank(bucketName) || StringUtils.isBlank(key)) {
            log.warn("tryDownloadFile: bucketName 或 key 为空");
            return null;
        }
        try {
            AliyunVaultContext.setAccount(account);
            return ossService.downloadFile(bucketName, key);
        } catch (Exception e) {
            log.error("tryDownloadFile 失败: account={}, bucket={}, key={}", account, bucketName, key, e);
            return null;
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }
}

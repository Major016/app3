package cn.caijiajia.themis.application.manager.file;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.cloud.service.oss.api.model.PartETag;
import cn.caijiajia.themis.application.utils.FileUtil;
import cn.caijiajia.themis.infrastructure.config.Configs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

/**
 * OssManager
 *
 * @author shijianpeng
 */
@Component
public class OssManager {
    private static final Logger logger = LoggerFactory.getLogger(OssManager.class);
    @Resource
    private OssService ossService;

    @Resource
    private Configs configs;

    /**
     * 读取文件内容
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param keyName    文件key
     * @return List<String>
     */
    public List<String> tryReadAllContent(String account, String bucketName, String keyName) {
        // 下载
        InputStream inputStream = this.tryDownloadFile(account, bucketName, keyName);
        if (inputStream == null) {
            return null;
        }
        try {
            // 读取
            return FileUtil.readFileInput(inputStream);
        } catch (Exception e) {
            logger.error("error", e);
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {
                logger.error("error", e);
            }
        }
        return null;
    }

    /**
     * tryListObjects
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param prefix     prefix
     * @return ObjectListing object listing
     */
    public ObjectListing tryListObjects(String account, String bucketName, String prefix) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 列表
            return this.listObjects(bucketName, prefix);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},prefix:{}", account, bucketName, prefix, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return null;
    }

    /**
     * tryDownloadFile
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param keyName    keyName
     * @return InputStream input stream
     */
    public InputStream tryDownloadFile(String account, String bucketName, String keyName) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 下载
            return this.downloadFile(bucketName, keyName);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},keyName:{}", account, bucketName, keyName, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return null;
    }

    /**
     * tryDownloadFile
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param folderName 文件名
     * @param keyName    keyName
     * @return InputStream input stream
     */
    public InputStream tryDownloadFile(String account, String bucketName, String folderName, String keyName) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 下载
            return this.downloadFile(bucketName, folderName, keyName);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},folderName:{},keyName:{}", account, bucketName, folderName, keyName, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return null;
    }

    /**
     * tryUploadFile
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param folderName 文件名
     * @param file       the file
     * @return boolean true 上传成功 false 上传失败
     */
    public boolean tryUploadFile(String account, String bucketName, String folderName, MultipartFile file) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 上传
            return this.uploadFile(bucketName, folderName, file.getOriginalFilename(), file.getInputStream(), file.getContentType());
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},folderName:{}", account, bucketName, folderName, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return false;
    }

    /**
     * tryUploadFile
     *
     * @param account     账户名
     * @param bucketName  桶名
     * @param folderName  文件名
     * @param keyName     keyName
     * @param inputStream inputStream
     * @param contentType contentType
     * @return boolean true 上传成功 false 上传失败
     */
    public boolean tryUploadFile(String account, String bucketName, String folderName, String keyName, InputStream inputStream, String contentType) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 上传
            return this.uploadFile(bucketName, folderName, keyName, inputStream, contentType);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},folderName:{},keyName:{}", account, bucketName, folderName, keyName, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return false;
    }

    /**
     * Try upload file boolean.
     *
     * @param account    the account
     * @param bucketName the bucket name
     * @param folderName the folder name
     * @param file       the file
     * @return the boolean
     */
    public boolean tryUploadFile(String account, String bucketName, String folderName, File file) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 上传
            return ossService.uploadFile(bucketName, folderName, file);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},folderName:{}", account, bucketName, folderName, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return false;
    }

    /**
     * tryInitiateMultipartUpload
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param key        key
     * @return String 上传Id
     */
    public String tryInitiateMultipartUpload(String account, String bucketName, String key) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 初始化分片上传
            return this.initiateMultipartUpload(bucketName, key);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},key:{}", account, bucketName, key, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return null;
    }

    /**
     * tryUploadPart
     *
     * @param account     账户名
     * @param bucketName  桶名
     * @param uploadId    上传Id
     * @param key         key
     * @param inputStream inputStream
     * @param partNumber  分片号
     * @param partSize    分片大小
     * @return PartETag 分片信息
     */
    public PartETag tryUploadPart(String account, String bucketName, String uploadId, String key, InputStream inputStream, int partNumber, long partSize) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 上传分片
            return this.uploadPart(uploadId, bucketName, key, inputStream, partNumber, partSize);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},uploadId:{},key:{},partNumber:{},partSize:{}", account, bucketName, uploadId, key, partNumber, partSize, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return null;
    }

    /**
     * tryCompleteMultipartUpload
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param uploadId   上传Id
     * @param key        key
     * @param partETags  partETags
     * @return boolean true 上传成功 false 上传失败
     */
    public boolean tryCompleteMultipartUpload(String account, String bucketName, String uploadId, String key, List<PartETag> partETags) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 完成分片上传
            return this.completeMultipartUpload(bucketName, key, uploadId, partETags);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},uploadId:{},key:{},uploadId:{},partETags:{}", account, bucketName, uploadId, key, uploadId, partETags, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
        return false;
    }

    /**
     * tryDeleteObjects
     *
     * @param account    账户名
     * @param bucketName 桶名
     * @param keyNames   keyName
     */
    public void tryDeleteObjects(String account, String bucketName, List<String> keyNames) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 删除
            this.deleteObjects(bucketName, keyNames);
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},keyNames:{}", account, bucketName, keyNames, e);
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 生成可下载的临时URL
     *
     * @param account    account
     * @param bucketName 桶名称
     * @param path       Oss地址
     * @param expiration 过期时间
     * @return String
     */
    public String generateUrl(String account, String bucketName, String path, Date expiration) {
        // 设置账户
        AliyunVaultContext.setAccount(account);
        try {
            // 实际最多有效期30分钟
            String downloadUrl = ossService.generateUrl(bucketName, path, expiration);
            // 对外访问，需要去除internal
            return downloadUrl.replace("-internal", "");
        } catch (Exception e) {
            logger.error("error,account:{},bucketName:{},path:{}", account, bucketName, path, e);
            return null;
        } finally {
            // 移除账户
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * listObjects
     *
     * @param bucketName 桶名
     * @param prefix     prefix
     * @return ObjectListing
     */
    private ObjectListing listObjects(String bucketName, String prefix) {
        logger.debug("bucketName:{},prefix:{}", bucketName, prefix);
        return ossService.listObjects(bucketName, prefix, null, null, configs.getThemisOssMaxKeys());
    }

    /**
     * uploadFile
     *
     * @param bucketName  桶名
     * @param folderName  文件名
     * @param keyName     keyName
     * @param inputStream inputStream
     * @param contentType contentType
     * @return boolean true 上传成功 false 上传失败
     */
    private boolean uploadFile(String bucketName, String folderName, String keyName, InputStream inputStream, String contentType) {
        logger.debug("uploadFile bucketName:{},folderName:{},keyName:{},contentType:{}", bucketName, folderName, keyName, contentType);
        return ossService.uploadFile(bucketName, folderName, keyName, inputStream, contentType);
    }

    /**
     * initiateMultipartUpload
     *
     * @param bucketName 桶名
     * @param key        key
     * @return String 上传Id
     */
    private String initiateMultipartUpload(String bucketName, String key) {
        // 初始化分片上传
        return ossService.initiateMultipartUpload(bucketName, key);
    }

    /**
     * uploadPart
     *
     * @param bucketName  桶名
     * @param uploadId    上传Id
     * @param key         key
     * @param inputStream inputStream
     * @param partNumber  分片号
     * @param partSize    分片大小
     * @return PartETag 分片信息
     */
    private PartETag uploadPart(String uploadId, String bucketName, String key, InputStream inputStream, int partNumber, long partSize) {
        // 上传分片
        return ossService.uploadPart(uploadId, bucketName, key, inputStream, partNumber, partSize);
    }

    /**
     * completeMultipartUpload
     *
     * @param bucketName 桶名
     * @param key        key
     * @param uploadId   上传Id
     * @param partETags  partETags
     * @return boolean true 上传成功 false 上传失败
     */
    private boolean completeMultipartUpload(String bucketName, String key, String uploadId, List<PartETag> partETags) {
        // 完成分片上传
        return ossService.completeMultipartUpload(bucketName, key, uploadId, partETags);
    }

    /**
     * downloadFile
     *
     * @param bucketName 桶名
     * @param folderName 文件名
     * @param keyName    keyName
     * @return InputStream
     */
    private InputStream downloadFile(String bucketName, String folderName, String keyName) {
        // 下载文件
        logger.debug("bucketName:{},folderName:{},keyName:{}", bucketName, folderName, keyName);
        return ossService.downloadFile(bucketName, folderName, keyName);
    }

    /**
     * downloadFile
     *
     * @param bucketName 桶名
     * @param keyName    key
     * @return InputStream
     */
    private InputStream downloadFile(String bucketName, String keyName) {
        // 下载文件
        logger.debug("bucketName:{},keyName:{}", bucketName, keyName);
        return ossService.downloadFile(bucketName, keyName);
    }

    /**
     * deleteObjects
     *
     * @param bucketName 桶名
     * @param keyNames   key
     */
    private void deleteObjects(String bucketName, List<String> keyNames) {
        // 删除
        logger.debug("bucketName:{},keyNames:{}", bucketName, keyNames);
        ossService.deleteObjects(bucketName, keyNames);
    }

}
